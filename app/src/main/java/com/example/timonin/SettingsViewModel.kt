package com.example.timonin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val store = CredentialStore(app)
    private val current = AppSettings.current

    val initialLogin: String = current?.login.orEmpty()
    val initialPassword: String = current?.password.orEmpty()
    val initialCompanyId: String = current?.companyId?.takeIf { it.isNotBlank() } ?: DEFAULT_COMPANY_ID
    val initialProjectTitle: String = current?.projectTitle?.takeIf { it.isNotBlank() } ?: DEFAULT_PROJECT_TITLE
    val initialTaskCode: String = current?.taskCode.orEmpty()
    val initialKeepSaved: Boolean = store.load() != null

    private val _status = MutableStateFlow("Заполните все поля и нажмите «Сохранить»")
    val status: StateFlow<String> = _status.asStateFlow()

    private fun collect(
        login: String, password: String, companyId: String, projectTitle: String, taskCode: String
    ): SavedCredentials? {
        val s = SavedCredentials(login.trim(), password, companyId.trim(), projectTitle.trim(), taskCode.trim())
        return if (AppSettings.isComplete(s)) s else null
    }

    /** Проверяет вход, проект и задачу по введённым данным, ничего не сохраняя. */
    fun check(login: String, password: String, companyId: String, projectTitle: String, taskCode: String) {
        val s = collect(login, password, companyId, projectTitle, taskCode)
            ?: run { _status.value = "Заполните все поля"; return }
        viewModelScope.launch {
            _status.value = "Проверяю подключение..."
            try {
                val target = withContext(Dispatchers.IO) {
                    val key = requestYougileApiKey(s.login, s.password, s.companyId)
                    resolveYougileTarget(key, s.projectTitle, s.taskCode)
                }
                _status.value = "Проект ID: ${target.projectId}. Задача ID: ${target.taskId}"
            } catch (e: Exception) {
                _status.value = "Ошибка: ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }

    /** Сохраняет настройки в памяти и, если выбрано, в зашифрованном хранилище. */
    fun save(
        login: String, password: String, companyId: String, projectTitle: String, taskCode: String,
        keepSaved: Boolean, onSaved: () -> Unit
    ) {
        val s = collect(login, password, companyId, projectTitle, taskCode)
            ?: run { _status.value = "Заполните все поля"; return }
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (keepSaved) store.save(s) else store.clear()
                }
                AppSettings.current = s
                onSaved()
            } catch (e: Exception) {
                _status.value = "Ошибка сохранения: ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }
}
