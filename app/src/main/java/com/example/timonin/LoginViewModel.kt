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

const val DEFAULT_COMPANY_ID = "428acce2-4da0-474f-9226-220b0ff1d05e"

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val store = CredentialStore(app)
    private val saved: SavedCredentials? = store.load()

    /** Значения для полей при открытии экрана. */
    val initialLogin: String = saved?.login.orEmpty()
    val initialPassword: String = saved?.password.orEmpty()
    val initialCompanyId: String = saved?.companyId ?: DEFAULT_COMPANY_ID
    val initialRemember: Boolean = saved != null

    private val _status = MutableStateFlow(
        if (saved != null) "Сохранённые данные загружены. Нажмите «Получить API-ключ»"
        else "Введите логин и пароль Yougile"
    )
    val status: StateFlow<String> = _status.asStateFlow()

    private val _apiKey = MutableStateFlow<String?>(null)
    val apiKey: StateFlow<String?> = _apiKey.asStateFlow()

    private val _projects = MutableStateFlow<List<YougileProject>>(emptyList())
    val projects: StateFlow<List<YougileProject>> = _projects.asStateFlow()

    fun requestKey(login: String, password: String, companyId: String, remember: Boolean) {
        val cleanLogin = login.trim()
        val cleanCompany = companyId.trim()
        if (cleanLogin.isBlank() || password.isBlank() || cleanCompany.isBlank()) {
            _status.value = "Заполните логин, пароль и ID компании"
            return
        }
        viewModelScope.launch {
            _status.value = "Подключаюсь к Yougile..."
            _apiKey.value = null
            _projects.value = emptyList()
            try {
                val key: String = withContext<String>(Dispatchers.IO) {
                    requestYougileApiKey(cleanLogin, password, cleanCompany)
                }
                _apiKey.value = key

                withContext<Unit>(Dispatchers.IO) {
                    if (remember) {
                        store.save(SavedCredentials(cleanLogin, password, cleanCompany))
                    } else {
                        store.clear()
                    }
                }

                _status.value = "API-ключ получен. Загружаю проекты..."
                val list: List<YougileProject> = withContext<List<YougileProject>>(Dispatchers.IO) { fetchYougileProjects(key) }
                _projects.value = list

                val savedNote = if (remember) "логин и пароль сохранены" else "логин и пароль не сохранялись"
                _status.value = "Проектов: ${list.size}. API-ключ получен, $savedNote"
            } catch (e: Exception) {
                _status.value = "Ошибка: ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }
}
