package com.example.timonin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel : ViewModel() {

    private val _status = MutableStateFlow("Введите логин и пароль Yougile")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _apiKey = MutableStateFlow<String?>(null)
    val apiKey: StateFlow<String?> = _apiKey.asStateFlow()

    fun requestKey(login: String, password: String, companyId: String) {
        if (login.isBlank() || password.isBlank() || companyId.isBlank()) {
            _status.value = "Заполните логин, пароль и ID компании"
            return
        }
        viewModelScope.launch {
            _status.value = "Подключаюсь к Yougile..."
            _apiKey.value = null
            try {
                val key = withContext(Dispatchers.IO) {
                    requestYougileApiKey(login.trim(), password, companyId.trim())
                }
                _apiKey.value = key
                _status.value = "API-ключ получен"
            } catch (e: Exception) {
                _status.value = "Ошибка: ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }
}
