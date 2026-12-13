package com.example.timonin

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class SavedCredentials(
    val login: String,
    val password: String,
    val companyId: String
)

/** Логин, пароль и ID компании в зашифрованном хранилище (ключ в Android Keystore). */
class CredentialStore(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "yougile_credentials",
        MasterKey.Builder(context, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun load(): SavedCredentials? {
        val login = prefs.getString(KEY_LOGIN, null) ?: return null
        val password = prefs.getString(KEY_PASSWORD, null) ?: return null
        val companyId = prefs.getString(KEY_COMPANY, null) ?: return null
        return SavedCredentials(login, password, companyId)
    }

    fun save(credentials: SavedCredentials) {
        prefs.edit()
            .putString(KEY_LOGIN, credentials.login)
            .putString(KEY_PASSWORD, credentials.password)
            .putString(KEY_COMPANY, credentials.companyId)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_LOGIN = "login"
        const val KEY_PASSWORD = "password"
        const val KEY_COMPANY = "companyId"
    }
}
