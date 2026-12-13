package com.example.timonin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Экран входа в Yougile: данные входа, проект и код задачи, результат в строке состояния. */
@Composable
fun LoginScreen(vm: LoginViewModel = viewModel()) {
    var login by remember { mutableStateOf(vm.initialLogin) }
    var password by remember { mutableStateOf(vm.initialPassword) }
    var companyId by remember { mutableStateOf(vm.initialCompanyId) }
    var projectTitle by remember { mutableStateOf(vm.initialProjectTitle) }
    var taskCode by remember { mutableStateOf(vm.initialTaskCode) }
    var remember by remember { mutableStateOf(vm.initialRemember) }
    val status by vm.status.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = companyId,
            onValueChange = { companyId = it },
            label = { Text("ID компании") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            label = { Text("Логин") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = projectTitle,
            onValueChange = { projectTitle = it },
            label = { Text("Название проекта") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = taskCode,
            onValueChange = { taskCode = it },
            label = { Text("Код задачи") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = remember, onCheckedChange = { remember = it })
            Text("Запомнить все поля", fontSize = 14.sp)
        }
        Button(onClick = {
            vm.requestKey(login, password, companyId, projectTitle, taskCode, remember)
        }) {
            Text("Получить API-ключ")
        }
        Text(status, fontSize = 13.sp)
    }
}
