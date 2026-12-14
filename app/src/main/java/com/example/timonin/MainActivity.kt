package com.example.timonin

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.current = CredentialStore(applicationContext).load()
        setContent {
            MaterialTheme {
                Surface {
                    // Сначала заставка, затем экран настроек (если данных не хватает) или главный экран.
                    var showSplash by rememberSaveable { mutableStateOf(true) }
                    var onSettings by rememberSaveable {
                        mutableStateOf(!AppSettings.isComplete(AppSettings.current))
                    }
                    if (showSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else if (onSettings) {
                        SettingsScreen(onClose = { onSettings = false })
                    } else {
                        ReportScreen(onOpenSettings = { onSettings = true })
                    }
                }
            }
        }
    }
}

private val EXCEL_MIME_TYPES = arrayOf(
    "application/vnd.ms-excel",
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    "application/octet-stream"
)

@Composable
fun ReportScreen(onOpenSettings: () -> Unit, vm: ReportViewModel = viewModel()) {
    val records by vm.records.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::importFile)
    }

    val table = monthlyTable(records)

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Отчёт по месяцам", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Настройки")
            }
            IconButton(onClick = { activity?.finishAffinity() }) {
                Icon(Icons.Filled.ExitToApp, contentDescription = "Выйти из приложения")
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { picker.launch(EXCEL_MIME_TYPES) }) { Text("Выбрать файл данных") }
            Button(onClick = { vm.sendReport() }) { Text("Отправить отчёт в Yougile") }
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth().background(Color.LightGray).padding(4.dp)) {
            REPORT_HEADERS.forEach {
                Text(it, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        LazyColumn(Modifier.weight(1f)) {
            items(table) { cells ->
                val isTotal = cells.firstOrNull() == "Итого"
                Row(Modifier.fillMaxWidth().padding(4.dp)) {
                    cells.forEach {
                        Text(
                            it,
                            Modifier.weight(1f),
                            fontSize = 12.sp,
                            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Text(status, fontSize = 13.sp)
    }
}
