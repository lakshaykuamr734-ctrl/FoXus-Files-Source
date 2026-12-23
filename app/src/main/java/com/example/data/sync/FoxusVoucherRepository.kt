package com.example.data.sync

import android.util.Log
import com.example.domain.voucher.FoxusVoucher
import com.example.domain.voucher.FoxusVoucherFormat
import com.example.domain.voucher.FoxusVoucherRedemption
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/**
 * Server-backed FoXus voucher store.
 *
 * Vouchers are single-use, owner-generated codes that grant PRO without a payment.
 * Redemption runs in a Firestore transaction so a code can never be consumed twice,
 * then writes an append-only redemption record that the owner console listens to live.
 *
 * Firestore collections:
 *   foxus_vouchers/{FOXU...}             owner-generated code + redemption state
 *   foxus_voucher_redemptions/{FOXU...}  append-only proof of use (admin live feed)
 */
class FoxusVoucherRepository {

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    private class VoucherFailure(message: String) : Exception(message)

    // ---------------------------------------------------------------------
    // Read / observe
    // ---------------------------------------------------------------------

    suspend fun fetchVouchers(): Result<List<FoxusVoucher>> {
        val db = firestore ?: return Result.failure(IllegalStateException("Cloud vouchers unavailable."))
        return try {
            withTimeout(12_000L) {
                val snapshot = db.collection(VOUCHERS).get().await()
                Result.success(
                    snapshot.documents
                        .map { it.toVoucher() }
                        .sortedBy { it.createdAtMs }
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchVoucherRedemptions(limit: Long = 200L): Result<List<FoxusVoucherRedemption>> {
        val db = firestore ?: return Result.failure(IllegalStateException("Cloud vouchers unavailable."))
        return try {
            withTimeout(12_000L) {
                val snapshot = db.collection(REDEMPTIONS)
                    .orderBy("redeemedAtMs", Query.Direction.DESCENDING)
                    .limit(limit)
                    .get()
                    .await()
                Result.success(snapshot.documents.map { it.toRedemption() })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeVouchers(onUpdate: (List<FoxusVoucher>) -> Unit): ListenerRegistration? {
        val db = firestore ?: return null
        return db.collection(VOUCHERS).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            onUpdate(snapshot.documents.map { it.toVoucher() }.sortedBy { it.createdAtMs })
        }
    }

    fun observeVoucherRedemptions(onUpdate: (List<FoxusVoucherRedemption>) -> Unit): ListenerRegistration? {
        val db = firestore ?: return null
        return db.collection(REDEMPTIONS)
            .orderBy("redeemedAtMs", Query.Direction.DESCENDING)
            .limit(200L)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                onUpdate(snapshot.documents.map { it.toRedemption() })
            }
    }

    // ---------------------------------------------------------------------
    // Owner generation: 50 auto codes (25 x 1 Month, 25 x 15 Days)
    // ---------------------------------------------------------------------

    suspend fun generateVouchers(
        maxTotal: Int = 50,
        monthlyCount: Int = 25,
        fifteenDayCount: Int = 25
    ): Result<List<String>> {
        val db = firestore ?: return Result.failure(IllegalStateException("Cloud vouchers unavailable."))
        val existing = fetchVouchers().getOrElse { return Result.failure(it) }
        val autoExisting = existing.filter { !it.batchId.startsWith("CUSTOM-") }
        val quota = maxTotal.coerceAtMost(50).coerceAtLeast(1)
        val remaining = (quota - autoExisting.size).coerceAtLeast(0)
        if (remaining == 0) {
            return Result.failure(IllegalStateException("All $quota auto-generated FoXus vouchers have already been created."))
        }

        val taken = existing.mapTo(HashSet()) { it.code }
        val fresh = ArrayList<String>(remaining)
        var attempts = 0
        val attemptLimit = remaining * 40
        while (fresh.size < remaining && attempts < attemptLimit) {
            val candidate = FoxusVoucherFormat.generateCompact()
            if (taken.add(candidate)) fresh.add(candidate)
            attempts++
        }
        if (fresh.size < remaining) {
            return Result.failure(IllegalStateException("Could not generate enough unique voucher codes. Try again."))
        }

        val existingMonthly = autoExisting.count { it.durationDays >= 28 }
        val neededMonthly = (monthlyCount - existingMonthly).coerceIn(0, remaining)
        val now = System.currentTimeMillis()
        val batchId = "FOXUS-$now"
        return try {
            withTimeout(20_000L) {
                val batch = db.batch()
                fresh.forEachIndexed { index, compact ->
                    val days = if (index < neededMonthly) 30 else 15
                    val label = FoxusVoucherFormat.durationLabel(days)
                    batch.set(
                        db.collection(VOUCHERS).document(compact),
                        mapOf<String, Any>(
                            "code" to compact,
                            "displayCode" to FoxusVoucherFormat.display(compact),
                            "planLabel" to label,
                            "durationDays" to days,
                            "isRedeemed" to false,
                            "isActive" to true,
                            "batchId" to batchId,
                            "createdAtMs" to now
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(fresh)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------------------------------------------------------------
    // Custom single voucher code generation (any alphanumeric format + custom validity days)
    // ---------------------------------------------------------------------

    suspend fun generateCustomVoucher(
        rawCode: String,
        durationDays: Int = 30,
        planLabel: String? = null
    ): Result<String> {
        val db = firestore ?: return Result.failure(IllegalStateException("Cloud vouchers unavailable."))
        val compact = FoxusVoucherFormat.normalize(rawCode)
        if (!FoxusVoucherFormat.isValidShape(compact)) {
            return Result.failure(IllegalArgumentException("Enter 4 to 32 letters/numbers for the voucher code (hyphens allowed)."))
        }

        val existingSnap = try {
            withTimeout(10_000L) { db.collection(VOUCHERS).document(compact).get().await() }
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (existingSnap.exists()) {
            return Result.failure(IllegalArgumentException("This voucher code already exists."))
        }

        val safeDays = durationDays.coerceIn(1, 3650)
        val safeLabel = planLabel?.takeIf { it.isNotBlank() } ?: FoxusVoucherFormat.durationLabel(safeDays)
        val formattedDisplay = FoxusVoucherFormat.normalizeDisplay(rawCode).ifBlank {
            FoxusVoucherFormat.display(compact)
        }
        val now = System.currentTimeMillis()
        return try {
            db.collection(VOUCHERS).document(compact).set(
                mapOf<String, Any>(
                    "code" to compact,
                    "displayCode" to formattedDisplay,
                    "planLabel" to safeLabel,
                    "durationDays" to safeDays,
                    "isRedeemed" to false,
                    "isActive" to true,
                    "batchId" to "CUSTOM-$now",
                    "createdAtMs" to now
                )
            ).await()
            Result.success(formattedDisplay)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------------------------------------------------------------
    // Redemption (atomic single-use deactivation + timed validity)
    // ---------------------------------------------------------------------

    suspend fun redeem(
        rawCode: String,
        uid: String,
        email: String?,
        displayName: String?
    ): Result<FoxusVoucherRedemption> {
        val db = firestore ?: return Result.failure(IllegalStateException("Cloud vouchers unavailable."))
        if (uid.isBlank()) return Result.failure(IllegalArgumentException("Sign in to redeem a voucher."))

        val compact = FoxusVoucherFormat.normalize(rawCode)
        if (!FoxusVoucherFormat.isValidShape(compact)) {
            return Result.failure(IllegalArgumentException("Enter a valid FoXus voucher code (at least 4 letters/numbers)."))
        }

        val safeEmail = email.orEmpty().trim()
        val safeName = displayName.orEmpty().trim().ifBlank { "FoXus User" }

        return try {
            val redeemedInfo = withTimeout(15_000L) {
                db.runTransaction { transaction ->
                    val voucherRef = db.collection(VOUCHERS).document(compact)
                    val snapshot = transaction.get(voucherRef)
                    if (!snapshot.exists()) {
                        throw VoucherFailure("This FoXus voucher code is not valid.")
                    }
                    if (snapshot.getBoolean("isActive") == false || snapshot.getBoolean("isRedeemed") == true) {
                        throw VoucherFailure("This voucher has already been used and is deactivated.")
                    }

                    val durationDays = ((snapshot.getLong("durationDays")?.toInt()) ?: 30).coerceIn(1, 3650)
                    val plan = snapshot.getString("planLabel")?.ifBlank { FoxusVoucherFormat.durationLabel(durationDays) }
                        ?: FoxusVoucherFormat.durationLabel(durationDays)
                    val displayCode = snapshot.getString("displayCode")?.ifBlank { FoxusVoucherFormat.display(compact) }
                        ?: FoxusVoucherFormat.display(compact)
                    val now = System.currentTimeMillis()

                    transaction.update(
                        voucherRef,
                        mapOf<String, Any>(
                            "isRedeemed" to true,
                            "isActive" to false,
                            "redeemedBy" to uid,
                            "redeemedByEmail" to safeEmail,
                            "redeemedByName" to safeName,
                            "redeemedAtMs" to now
                        )
                    )
                    transaction.set(
                        db.collection(REDEMPTIONS).document(compact),
                        mapOf<String, Any>(
                            "code" to compact,
                            "displayCode" to displayCode,
                            "uid" to uid,
                            "email" to safeEmail,
                            "displayName" to safeName,
                            "planLabel" to plan,
                            "durationDays" to durationDays,
                            "redeemedAtMs" to now
                        )
                    )
                    Triple(plan, durationDays, displayCode to now)
                }.await()
            }

            val (planLabel, durationDays, pair) = redeemedInfo
            val (displayCode, redeemedAtMs) = pair
            val expiresAtMs = redeemedAtMs + durationDays.toLong() * 24L * 60L * 60L * 1000L
            val redemption = FoxusVoucherRedemption(
                code = compact,
                uid = uid,
                email = safeEmail,
                displayName = safeName,
                planLabel = planLabel,
                durationDays = durationDays,
                customDisplayCode = displayCode,
                redeemedAtMs = redeemedAtMs
            )

            // Best-effort cross-device entitlement mirror with timed expiry.
            syncEntitlement(
                uid = uid,
                email = safeEmail,
                displayName = safeName,
                compactCode = compact,
                planLabel = planLabel,
                durationDays = durationDays,
                expiresAtMs = expiresAtMs
            ).onFailure { err ->
                Log.w(TAG, "Voucher redeemed but PRO mirror was rejected: ${err.localizedMessage}")
            }

            Result.success(redemption)
        } catch (e: VoucherFailure) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mirrors timed PRO into the user's own `entitlements` and `users` documents.
     */
    private suspend fun syncEntitlement(
        uid: String,
        email: String,
        displayName: String,
        compactCode: String,
        planLabel: String,
        durationDays: Int,
        expiresAtMs: Long
    ): Result<Unit> {
        val db = firestore ?: return Result.failure(IllegalStateException("Cloud unavailable."))
        return try {
            withTimeout(12_000L) {
                val now = System.currentTimeMillis()
                val batch = db.batch()

                batch.set(
                    db.collection("entitlements").document(uid),
                    mapOf<String, Any>(
                        "uid" to uid,
                        "email" to email,
                        "proUnlocked" to true,
                        "revoked" to false,
                        "source" to "FOXUS_VOUCHER",
                        "planLabel" to planLabel,
                        "durationDays" to durationDays,
                        "expiresAtMs" to expiresAtMs,
                        "voucherCode" to compactCode,
                        "updatedAtMs" to now
                    ),
                    SetOptions.merge()
                )

                batch.set(
                    db.collection("users").document(uid),
                    mapOf<String, Any>(
                        "proUnlocked" to true,
                        "proRevokedByAdmin" to false,
                        "proPlanLabel" to planLabel,
                        "proDurationDays" to durationDays,
                        "proExpiresAtMs" to expiresAtMs,
                        "proUpdatedAt" to now,
                        "voucherCode" to compactCode,
                        "updatedAt" to now
                    ),
                    SetOptions.merge()
                )

                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------------------------------------------------------------
    // Mapping
    // ---------------------------------------------------------------------

    private fun DocumentSnapshot.toVoucher(): FoxusVoucher {
        val compact = id.ifBlank { getString("code").orEmpty() }
        val durationDays = (getLong("durationDays")?.toInt() ?: 30).coerceIn(1, 3650)
        return FoxusVoucher(
            code = compact,
            isRedeemed = getBoolean("isRedeemed") ?: false,
            isActive = getBoolean("isActive") ?: true,
            planLabel = getString("planLabel")?.ifBlank { FoxusVoucherFormat.durationLabel(durationDays) }
                ?: FoxusVoucherFormat.durationLabel(durationDays),
            durationDays = durationDays,
            customDisplayCode = getString("displayCode").orEmpty(),
            createdAtMs = getLong("createdAtMs") ?: 0L,
            batchId = getString("batchId").orEmpty(),
            redeemedBy = getString("redeemedBy").orEmpty(),
            redeemedByEmail = getString("redeemedByEmail").orEmpty(),
            redeemedByName = getString("redeemedByName").orEmpty(),
            redeemedAtMs = getLong("redeemedAtMs") ?: 0L
        )
    }

    private fun DocumentSnapshot.toRedemption(): FoxusVoucherRedemption {
        val durationDays = (getLong("durationDays")?.toInt() ?: 30).coerceIn(1, 3650)
        return FoxusVoucherRedemption(
            code = getString("code") ?: id,
            uid = getString("uid").orEmpty(),
            email = getString("email").orEmpty(),
            displayName = getString("displayName").orEmpty().ifBlank { "FoXus User" },
            planLabel = getString("planLabel") ?: FoxusVoucherFormat.durationLabel(durationDays),
            durationDays = durationDays,
            customDisplayCode = getString("displayCode").orEmpty(),
            redeemedAtMs = getLong("redeemedAtMs") ?: 0L
        )
    }

    companion object {
        private const val TAG = "FoxusVoucherRepository"
        const val VOUCHERS = "foxus_vouchers"
        const val REDEMPTIONS = "foxus_voucher_redemptions"
    }
}
