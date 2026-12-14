package com.example.timonin

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class SavedCredentials(
    val login: String,
    val password: String,
    val companyId: String,
    val projectTitle: String,
    val taskCode: String
)

/** Все поля входа в зашифрованном хранилище (ключ в Android Keystore). */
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
        return SavedCredentials(
            login = login,
            password = password,
            companyId = companyId,
            projectTitle = prefs.getString(KEY_PROJECT, null).orEmpty(),
            taskCode = prefs.getString(KEY_TASK, null).orEmpty()
        )
    }

    fun save(c: SavedCredentials) {
        prefs.edit()
            .putString(KEY_LOGIN, c.login)
            .putString(KEY_PASSWORD, c.password)
            .putString(KEY_COMPANY, c.companyId)
            .putString(KEY_PROJECT, c.projectTitle)
            .putString(KEY_TASK, c.taskCode)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_LOGIN = "login"
        const val KEY_PASSWORD = "password"
        const val KEY_COMPANY = "companyId"
        const val KEY_PROJECT = "projectTitle"
        const val KEY_TASK = "taskCode"
    }
}
