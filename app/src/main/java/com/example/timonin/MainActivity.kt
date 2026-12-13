package com.example.timonin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    Column(Modifier.fillMaxSize()) {
                        LoginScreen()
                        Box(Modifier.weight(1f)) { ReportScreen() }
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
fun ReportScreen(vm: ReportViewModel = viewModel()) {
    val records by vm.records.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::importFile)
    }

    val table = monthlyTable(records)

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { picker.launch(EXCEL_MIME_TYPES) }) { Text("Добавить файл") }
            Button(onClick = { vm.sendReport() }) { Text("Отправить отчёт") }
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
