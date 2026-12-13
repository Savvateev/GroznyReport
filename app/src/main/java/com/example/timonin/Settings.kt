package com.example.timonin

const val DEFAULT_COMPANY_ID = "428acce2-4da0-474f-9226-220b0ff1d05e"
const val DEFAULT_PROJECT_TITLE = "Администрирование и IT"

/** Текущие настройки приложения в памяти. Загружаются при запуске из CredentialStore. */
object AppSettings {
    @Volatile
    var current: SavedCredentials? = null

    /** Все поля заполнены, можно работать с Yougile. */
    fun isComplete(s: SavedCredentials?): Boolean =
        s != null && listOf(s.login, s.password, s.companyId, s.projectTitle, s.taskCode).all { it.isNotBlank() }
}
