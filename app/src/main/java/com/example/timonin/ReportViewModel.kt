package com.example.timonin

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ReportViewModel(app: Application) : AndroidViewModel(app) {

    private val historyFile = File(app.filesDir, HISTORY_FILE_NAME)
    private val history = loadHistory(historyFile)

    private val _records = MutableStateFlow(history.values.toList())
    val records: StateFlow<List<MonthRecord>> = _records.asStateFlow()

    private val _status = MutableStateFlow("Выберите файл данных (.xls или .xlsx)")
    val status: StateFlow<String> = _status.asStateFlow()

    fun importFile(uri: Uri) {
        viewModelScope.launch {
            _status.value = "Читаю файл..."
            try {
                val rec = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver
                        .openInputStream(uri)
                        ?.use { readMonthFromStream(it) }
                        ?: error("Не удалось открыть файл")
                }
                history[rec.month] = rec
                withContext(Dispatchers.IO) { saveHistory(historyFile, history.values) }
                _records.value = history.values.toList()
                _status.value = "Добавлен месяц ${RU_MONTHS[rec.month.monthValue - 1]} ${rec.month.year}"
            } catch (e: Exception) {
                _status.value = "Ошибка: ${e.message}"
            }
        }
    }

    /** Отправляет в чат задачи сообщение «переслано из GroznyReport», затем сам файл отчёта. */
    fun sendReport() {
        val s = AppSettings.current
        if (s == null || !AppSettings.isComplete(s)) {
            _status.value = "Сначала заполните настройки"
            return
        }
        if (history.isEmpty()) {
            _status.value = "Сначала выберите файл данных"
            return
        }
        viewModelScope.launch {
            try {
                _status.value = "Формирую отчёт..."
                val bytes = withContext(Dispatchers.IO) {
                    buildReportDocx("Отчёт по месяцам", REPORT_HEADERS, monthlyTable(history.values))
                }

                _status.value = "Подключаюсь к Yougile..."
                val (key, target) = withContext(Dispatchers.IO) {
                    val k = requestYougileApiKey(s.login, s.password, s.companyId)
                    k to resolveYougileTarget(k, s.projectTitle, s.taskCode)
                }

                _status.value = "Отправляю сообщение..."
                withContext(Dispatchers.IO) {
                    postYougileMessage(key, target.taskId, "переслано из GroznyReport")
                }

                _status.value = "Загружаю файл..."
                val url = withContext(Dispatchers.IO) { uploadYougileFile(key, REPORT_FILE_NAME, bytes) }

                _status.value = "Отправляю файл в чат..."
                withContext(Dispatchers.IO) { postYougileMessage(key, target.taskId, url) }

                _status.value = "Отчёт отправлен в задачу ${target.taskCode} (проект «${target.projectTitle}»)"
            } catch (e: Exception) {
                _status.value = "Ошибка отправки: ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }
}
