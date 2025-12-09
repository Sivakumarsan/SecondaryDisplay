package com.example.secondarydisplay

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object SecureAdminPreferences {

    private fun getEncryptedPrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context.applicationContext,
            "secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getAdminPassword(context: Context): String {
        val prefs = getEncryptedPrefs(context)
        return prefs.getString("admin_password", "admin") ?: "admin" // Default password is "admin"
    }

    fun setAdminPassword(context: Context, newPassword: String) {
        val prefs = getEncryptedPrefs(context)
        prefs.edit().putString("admin_password", newPassword).apply()
    }
    // ✅ Get Authentication Password
    fun getAuthPassword(context: Context): String {
        val prefs = getEncryptedPrefs(context)
        return prefs.getString("auth_password", "qwert") ?: "qwert" // Default Auth Password
    }

    // ✅ Set Authentication Password
    fun setAuthPassword(context: Context, newPassword: String) {
        val prefs = getEncryptedPrefs(context)
        prefs.edit().putString("auth_password", newPassword).apply()
    }
}