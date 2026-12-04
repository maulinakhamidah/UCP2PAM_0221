package com.example.ucp2pam_0221.repositori

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val token: String? = null,
    val userId: String? = null,
    val username: String? = null,
    val email: String? = null
) {
    val isLoggedIn: Boolean get() = !token.isNullOrBlank()
}

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(readSession())
    val session: StateFlow<UserSession> = _session.asStateFlow()

    private fun readSession(): UserSession {
        return UserSession(
            token = prefs.getString(KEY_TOKEN, null),
            userId = prefs.getString(KEY_USER_ID, null),
            username = prefs.getString(KEY_USERNAME, null),
            email = prefs.getString(KEY_EMAIL, null)
        )
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun saveSession(token: String, userId: String, username: String, email: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .apply()
        _session.value = UserSession(token, userId, username, email)
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_EMAIL)
            .apply()
        _session.value = UserSession()
    }

    fun getBaseUrl(): String {
        val saved = prefs.getString(KEY_BASE_URL, null)
        return normalizeBaseUrl(saved ?: defaultBaseUrl())
    }

    fun setBaseUrl(url: String) {
        prefs.edit()
            .putString(KEY_BASE_URL, normalizeBaseUrl(url))
            .apply()
    }

    fun resetBaseUrl() {
        prefs.edit().remove(KEY_BASE_URL).apply()
    }

    fun defaultBaseUrl(): String {
        return if (isEmulator()) {
            "http://10.0.2.2:3000/api/v1/"
        } else {
            // Works with `adb reverse tcp:3000 tcp:3000` on physical devices, or can be changed in Server Settings
            "http://127.0.0.1:3000/api/v1/"
        }
    }

    private fun normalizeBaseUrl(raw: String): String {
        var trimmed = raw.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "http://$trimmed"
        }
        if (!trimmed.endsWith("/")) {
            trimmed += "/"
        }
        if (!trimmed.endsWith("api/v1/")) {
            trimmed = trimmed.trimEnd('/') + "/api/v1/"
        }
        return trimmed
    }

    private fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk" == Build.PRODUCT
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu"))
    }

    companion object {
        private const val PREFS_NAME = "ternakku_session"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_BASE_URL = "api_base_url"
    }
}
