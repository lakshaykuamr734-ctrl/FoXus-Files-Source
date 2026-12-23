package com.example.domain.voucher

import java.security.SecureRandom

/**
 * A single-use FoXus voucher that unlocks PRO without a payment.
 *
 * Codes intentionally look like store recharge codes (16 alphanumeric characters,
 * displayed in four groups) but carry a FoXus prefix:
 *
 *     FOXU-7K2M-9QXA-4TWN
 */
data class FoxusVoucher(
    val code: String,                 // normalized alphanumeric key, e.g. MYSTIC10 or FOXU7K2M9QXA4TWN
    val isRedeemed: Boolean = false,
    val isActive: Boolean = true,
    val planLabel: String = "FoXus PRO (1 Month)",
    val durationDays: Int = 30,
    val customDisplayCode: String = "",
    val createdAtMs: Long = 0L,
    val batchId: String = "",
    val redeemedBy: String = "",
    val redeemedByEmail: String = "",
    val redeemedByName: String = "",
    val redeemedAtMs: Long = 0L
) {
    val displayCode: String get() = customDisplayCode.ifBlank { FoxusVoucherFormat.display(code) }
}

/** Append-only proof that a voucher was redeemed; feeds the owner console live. */
data class FoxusVoucherRedemption(
    val code: String,
    val uid: String,
    val email: String,
    val displayName: String,
    val planLabel: String,
    val durationDays: Int = 30,
    val customDisplayCode: String = "",
    val redeemedAtMs: Long
) {
    val displayCode: String get() = customDisplayCode.ifBlank { FoxusVoucherFormat.display(code) }
}

object FoxusVoucherFormat {

    const val PREFIX = "FOXU"
    const val CODE_LENGTH = 16
    const val MIN_CUSTOM_LENGTH = 4
    const val MAX_CUSTOM_LENGTH = 32

    /** Ambiguous characters (I, O, 0, 1) are avoided in auto-generated random codes. */
    private const val BODY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private val random = SecureRandom()

    /** Uppercases and strips spaces/hyphens so any custom or auto voucher normalizes cleanly to its doc ID. */
    fun normalize(raw: String): String =
        raw.uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' }

    /** Preserves user hyphens if present, or strips invalid chars. */
    fun normalizeDisplay(raw: String): String =
        raw.trim().uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' || c == '-' }

    /**
     * Valid if normalized alphanumeric length is 4..32 chars (supports both
     * 16-char auto codes like FOXU-XXXX-XXXX-XXXX and arbitrary admin custom codes
     * like MYSTIC10 or LAKSH-DLSDD-2455).
     */
    fun isValidShape(compact: String): Boolean {
        val clean = normalize(compact)
        return clean.length in MIN_CUSTOM_LENGTH..MAX_CUSTOM_LENGTH &&
            clean.all { it in 'A'..'Z' || it in '0'..'9' }
    }

    /** Generates a fresh 16-char FOXU compact code; uniqueness is enforced by the repository. */
    fun generateCompact(): String {
        val builder = StringBuilder(PREFIX)
        repeat(CODE_LENGTH - PREFIX.length) {
            builder.append(BODY_ALPHABET[random.nextInt(BODY_ALPHABET.length)])
        }
        return builder.toString()
    }

    /** Formats standard FOXU 16-char codes as XXXX-XXXX-XXXX-XXXX; keeps custom codes intact. */
    fun display(compact: String): String {
        val clean = normalize(compact)
        if (clean.length == CODE_LENGTH && clean.startsWith(PREFIX)) {
            return clean.chunked(4).joinToString("-")
        }
        return normalizeDisplay(compact).ifBlank { clean }
    }

    /** Keeps uppercase letters, digits and hyphens cleanly while typing any voucher format. */
    fun formatAsTyped(raw: String): String =
        raw.uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' || c == '-' }.take(36)

    fun durationLabel(days: Int): String {
        val safeDays = days.coerceIn(1, 3650)
        return when {
            safeDays >= 365 && safeDays % 365 == 0 -> {
                val yrs = safeDays / 365
                if (yrs == 1) "FoXus PRO (1 Year)" else "FoXus PRO ($yrs Years)"
            }
            safeDays == 30 -> "FoXus PRO (1 Month)"
            safeDays == 15 -> "FoXus PRO (15 Days)"
            safeDays == 1 -> "FoXus PRO (1 Day)"
            else -> "FoXus PRO ($safeDays Days)"
        }
    }
}
