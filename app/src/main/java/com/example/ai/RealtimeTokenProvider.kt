package com.example.ai

import com.example.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit

data class RealtimeSessionCredential(
    val clientSecret: String,
    val expiresAtEpochSec: Long,
    val model: String = DEFAULT_REALTIME_MODEL,
    val voice: String = DEFAULT_REALTIME_VOICE
) {
    fun isExpired(nowEpochSec: Long = System.currentTimeMillis() / 1000L): Boolean =
        clientSecret.isBlank() || (expiresAtEpochSec > 0L && nowEpochSec >= (expiresAtEpochSec - 15L))
}

sealed interface RealtimeTokenResult {
    data class Success(val credential: RealtimeSessionCredential) : RealtimeTokenResult
    data class NotConfigured(val reason: String) : RealtimeTokenResult
    data class AuthRequired(val reason: String) : RealtimeTokenResult
    data class Failure(val reason: String, val isRetryable: Boolean = true) : RealtimeTokenResult
}

internal const val DEFAULT_REALTIME_MODEL = "gpt-realtime-2.1"
internal const val DEFAULT_REALTIME_VOICE = "marin"

/**
 * Fetches short-lived ephemeral OpenAI Realtime credentials (`ek_...`) strictly over HTTPS
 * via the FoXus backend, authenticated with the signed-in user's Firebase Auth ID token.
 * Permanent OpenAI API keys are NEVER bundled in the Android APK.
 */
class RealtimeTokenProvider(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchEphemeralCredential(
        overrideEndpointUrl: String? = null
    ): RealtimeTokenResult {
        val remoteConfig = fetchRemoteVoiceConfig()
        val resolvedUrl = resolveEndpointUrl(
            overrideUrl = overrideEndpointUrl,
            firestoreUrl = remoteConfig?.tokenEndpointUrl
        )
        if (resolvedUrl.isNullOrBlank()) {
            return RealtimeTokenResult.NotConfigured(
                "Realtime voice server URL is not configured yet. Deploy backend/openai-realtime-token with OPENAI_API_KEY and set app_config/realtime_voice.tokenEndpointUrl in Firestore."
            )
        }
        if (!isValidHttpsEndpoint(resolvedUrl)) {
            return RealtimeTokenResult.NotConfigured(
                "Realtime voice token endpoint must use HTTPS ($resolvedUrl)."
            )
        }

        val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            ?: return RealtimeTokenResult.AuthRequired(
                "Sign in with Google or your FoXus account in Settings to start live Realtime Voice."
            )

        val idToken = try {
            withTimeout(8_000L) {
                currentUser.getIdToken(false).await()?.token.orEmpty()
            }
        } catch (e: Exception) {
            return RealtimeTokenResult.AuthRequired(
                "Could not verify FoXus login session (${e.localizedMessage ?: "re-sign in required"})."
            )
        }
        if (idToken.isBlank()) {
            return RealtimeTokenResult.AuthRequired("Sign-in token missing. Please re-authenticate in Settings.")
        }

        val model = remoteConfig?.model?.takeIf { it.isNotBlank() } ?: DEFAULT_REALTIME_MODEL
        val voice = remoteConfig?.voice?.takeIf { it.isNotBlank() } ?: DEFAULT_REALTIME_VOICE

        return withContext(Dispatchers.IO) {
            try {
                val payload = buildJsonObject {
                    put("model", model)
                    put("voice", voice)
                }.toString()

                val request = Request.Builder()
                    .url(resolvedUrl)
                    .header("Authorization", "Bearer $idToken")
                    .header("Content-Type", "application/json")
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val serverErr = extractServerError(rawBody) ?: "HTTP ${response.code}"
                        return@withContext when (response.code) {
                            401, 403 -> RealtimeTokenResult.AuthRequired(
                                "Realtime voice authorization rejected ($serverErr)."
                            )
                            404 -> RealtimeTokenResult.NotConfigured(
                                "Realtime voice endpoint returned 404. Verify app_config/realtime_voice.tokenEndpointUrl."
                            )
                            else -> RealtimeTokenResult.Failure(
                                reason = "Voice server error ($serverErr).",
                                isRetryable = response.code >= 500 || response.code == 429
                            )
                        }
                    }

                    val cred = parseCredentialResponse(rawBody, defaultModel = model, defaultVoice = voice)
                        ?: return@withContext RealtimeTokenResult.Failure(
                            reason = "Invalid session credential returned by server.",
                            isRetryable = true
                        )
                    RealtimeTokenResult.Success(cred)
                }
            } catch (_: IOException) {
                RealtimeTokenResult.Failure(
                    reason = "Network unavailable while reaching voice server. Check internet connection.",
                    isRetryable = true
                )
            } catch (e: Exception) {
                RealtimeTokenResult.Failure(
                    reason = e.localizedMessage ?: "Unable to obtain Realtime voice session.",
                    isRetryable = true
                )
            }
        }
    }

    private data class RemoteVoiceConfig(
        val tokenEndpointUrl: String = "",
        val model: String = DEFAULT_REALTIME_MODEL,
        val voice: String = DEFAULT_REALTIME_VOICE
    )

    private suspend fun fetchRemoteVoiceConfig(): RemoteVoiceConfig? = runCatching {
        withTimeout(2_000L) {
            val doc = FirebaseFirestore.getInstance()
                .collection("app_config")
                .document("realtime_voice")
                .get()
                .await()
            val d = doc.data ?: return@withTimeout null
            RemoteVoiceConfig(
                tokenEndpointUrl = (d["tokenEndpointUrl"] as? String).orEmpty().trim(),
                model = (d["model"] as? String).orEmpty().trim().ifBlank { DEFAULT_REALTIME_MODEL },
                voice = (d["voice"] as? String).orEmpty().trim().ifBlank { DEFAULT_REALTIME_VOICE }
            )
        }
    }.getOrNull()

    companion object {
        fun resolveEndpointUrl(overrideUrl: String?, firestoreUrl: String?): String? {
            return listOf(
                overrideUrl.orEmpty().trim(),
                BuildConfig.OPENAI_REALTIME_TOKEN_URL.trim(),
                firestoreUrl.orEmpty().trim()
            ).firstOrNull { it.isNotBlank() }
        }

        fun isValidHttpsEndpoint(rawUrl: String): Boolean {
            return try {
                val parsed = URL(rawUrl.trim())
                parsed.protocol.equals("https", ignoreCase = true) && parsed.host.isNotBlank()
            } catch (_: Exception) {
                false
            }
        }

        internal fun parseCredentialResponse(
            rawJson: String,
            defaultModel: String = DEFAULT_REALTIME_MODEL,
            defaultVoice: String = DEFAULT_REALTIME_VOICE
        ): RealtimeSessionCredential? = runCatching {
            val obj = Json.parseToJsonElement(rawJson).jsonObject
            val secretElem = obj["client_secret"]
            val secretObj = secretElem as? JsonObject
            val secret = secretObj?.get("value")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                ?: (secretElem as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
                ?: obj["value"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                ?: return@runCatching null

            val expiresAt = secretObj?.get("expires_at")?.jsonPrimitive?.longOrNull?.takeIf { it > 0L }
                ?: obj["expires_at"]?.jsonPrimitive?.longOrNull
                ?: 0L
            val model = obj["model"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: defaultModel
            val voice = obj["voice"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: defaultVoice
            RealtimeSessionCredential(
                clientSecret = secret,
                expiresAtEpochSec = expiresAt,
                model = model,
                voice = voice
            )
        }.getOrNull()

        private fun extractServerError(body: String): String? = runCatching {
            val obj = Json.parseToJsonElement(body).jsonObject
            val errElem = obj["error"]
            (errElem as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
                ?: (errElem as? JsonObject)?.get("message")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}
