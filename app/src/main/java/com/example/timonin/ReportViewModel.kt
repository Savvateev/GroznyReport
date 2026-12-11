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

    private val _status = MutableStateFlow("Нажмите «Добавить файл» и выберите ведомость .xls или .xlsx")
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
                _status.value = "Добавлен месяц ${RU_MONTHS[rec.month.monthValue - 1]} ${rec.month.year}. " +
                    "Для отчёта нажмите «Отправить отчёт»"
            } catch (e: Exception) {
                _status.value = "Ошибка: ${e.message}"
            }
        }
    }

    fun sendReport() {
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    buildReportDocx("Отчёт по месяцам", REPORT_HEADERS, monthlyTable(history.values))
                }
                withContext(Dispatchers.IO) {
                    saveToDownloads(getApplication(), REPORT_FILE_NAME, bytes)
                }
                _status.value = "Отчёт сохранён в «Загрузки»: $REPORT_FILE_NAME"
            } catch (e: Exception) {
                _status.value = "Ошибка сохранения: ${e.message}"
            }
        }
    }
}
