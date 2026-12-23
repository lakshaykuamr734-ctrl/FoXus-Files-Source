package com.example.ai

import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

private const val PLAY_STORE_INSTALLER = "com.android.vending"

private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"

private fun debugStorePrefNames(context: Context): List<String> {
    val encodedAppId = runCatching {
        val appId = FirebaseApp.getInstance().options.applicationId
        android.util.Base64.encodeToString(appId.toByteArray(), android.util.Base64.NO_WRAP or android.util.Base64.URL_SAFE)
    }.getOrNull()
    return listOfNotNull(
        encodedAppId?.let { "com.google.firebase.appcheck.debug.store.$it" },
        "com.google.firebase.appcheck.debug.store"
    )
}

fun getDebugAppCheckToken(context: Context): String? {
    for (prefName in debugStorePrefNames(context)) {
        val token = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
            .getString(DEBUG_SECRET_KEY, null)
            ?.trim()
        if (!token.isNullOrBlank()) return token
    }
    return null
}

fun saveDebugAppCheckToken(context: Context, rawToken: String): Boolean {
    val clean = rawToken.trim()
    if (clean.length < 16) return false
    var savedAny = false
    for (prefName in debugStorePrefNames(context)) {
        context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit()
            .putString(DEBUG_SECRET_KEY, clean)
            .apply()
        savedAny = true
    }
    return savedAny
}

/**
 * Returns true only when this APK was installed via Google Play Store.
 * Sideloaded / debug-signed APKs will fail Play Integrity attestation and must not attach
 * PlayIntegrityAppCheckProviderFactory, otherwise Firebase AI rejects calls even when App Check
 * enforcement is set to Unenforced in Firebase Console.
 */
fun isPlayStoreInstall(context: Context): Boolean = runCatching {
    val pm = context.packageManager
    val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        pm.getInstallSourceInfo(context.packageName).installingPackageName
    } else {
        @Suppress("DEPRECATION")
        pm.getInstallerPackageName(context.packageName)
    }
    installer == PLAY_STORE_INSTALLER
}.getOrDefault(false)

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        val appCheck = FirebaseAppCheck.getInstance()
        val hasDebugToken = !getDebugAppCheckToken(context).isNullOrBlank()
        when {
            BuildConfig.DEBUG || hasDebugToken -> {
                appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            }
            isPlayStoreInstall(context) -> {
                appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
            }
            // Sideloaded release build: leave App Check provider uninstalled so Unenforced
            // Firebase AI / REST calls succeed instead of attaching a failing Play Integrity token.
        }
    } catch (_: Exception) {
    }
}
