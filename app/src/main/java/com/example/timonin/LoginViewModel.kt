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
const val DEFAULT_PROJECT_TITLE = "Администрирование и IT"

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val store = CredentialStore(app)
    private val saved: SavedCredentials? = store.load()

    val initialLogin: String = saved?.login.orEmpty()
    val initialPassword: String = saved?.password.orEmpty()
    val initialCompanyId: String = saved?.companyId ?: DEFAULT_COMPANY_ID
    val initialProjectTitle: String = saved?.projectTitle?.takeIf { it.isNotBlank() } ?: DEFAULT_PROJECT_TITLE
    val initialTaskCode: String = saved?.taskCode.orEmpty()
    val initialRemember: Boolean = saved != null

    private val _status = MutableStateFlow(
        if (saved != null) "Сохранённые данные загружены. Нажмите «Получить API-ключ»"
        else "Введите данные Yougile"
    )
    val status: StateFlow<String> = _status.asStateFlow()

    fun requestKey(
        login: String,
        password: String,
        companyId: String,
        projectTitle: String,
        taskCode: String,
        remember: Boolean
    ) {
        val cleanLogin = login.trim()
        val cleanCompany = companyId.trim()
        val cleanProject = projectTitle.trim()
        val cleanTask = taskCode.trim()
        if (cleanLogin.isBlank() || password.isBlank() || cleanCompany.isBlank() ||
            cleanProject.isBlank() || cleanTask.isBlank()
        ) {
            _status.value = "Заполните логин, пароль, ID компании, название проекта и код задачи"
            return
        }
        viewModelScope.launch {
            _status.value = "Подключаюсь к Yougile..."
            try {
                val key: String = withContext<String>(Dispatchers.IO) {
                    requestYougileApiKey(cleanLogin, password, cleanCompany)
                }

                withContext<Unit>(Dispatchers.IO) {
                    if (remember) {
                        store.save(SavedCredentials(cleanLogin, password, cleanCompany, cleanProject, cleanTask))
                    } else {
                        store.clear()
                    }
                }

                _status.value = "API-ключ получен. Ищу проект «$cleanProject»..."
                val projects: List<YougileProject> = withContext<List<YougileProject>>(Dispatchers.IO) {
                    fetchYougileProjects(key)
                }
                val project = projects.firstOrNull { it.title.trim().equals(cleanProject, ignoreCase = true) }
                    ?: error("проект «$cleanProject» не найден среди ${projects.size}")

                _status.value = "Проект ID: ${project.id}. Ищу задачу «$cleanTask»..."
                val task: YougileTask = withContext<YougileTask?>(Dispatchers.IO) {
                    findTaskByCode(key, cleanTask, project.id)
                } ?: error(
                    "задача «$cleanTask» не найдена. Поля первой задачи: " +
                        withContext<String>(Dispatchers.IO) { describeTaskSample(key) }
                )

                val savedNote = if (remember) "данные сохранены" else "данные не сохранялись"
                _status.value = "Проект ID: ${project.id}. Задача ID: ${task.id}. $savedNote"
            } catch (e: Exception) {
                _status.value = "Ошибка: ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }
}
