package com.example.timonin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Экран настроек: данные Yougile, проект и код задачи. */
@Composable
fun SettingsScreen(onClose: () -> Unit, vm: SettingsViewModel = viewModel()) {
    var login by remember { mutableStateOf(vm.initialLogin) }
    var password by remember { mutableStateOf(vm.initialPassword) }
    var companyId by remember { mutableStateOf(vm.initialCompanyId) }
    var projectTitle by remember { mutableStateOf(vm.initialProjectTitle) }
    var taskCode by remember { mutableStateOf(vm.initialTaskCode) }
    var keepSaved by remember { mutableStateOf(vm.initialKeepSaved) }
    var passwordVisible by remember { mutableStateOf(false) }
    val status by vm.status.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Настройки", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = companyId, onValueChange = { companyId = it },
            label = { Text("ID компании") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = login, onValueChange = { login = it },
            label = { Text("Логин") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Пароль") }, singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (passwordVisible) "Скрыть пароль" else "Показать пароль"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = projectTitle, onValueChange = { projectTitle = it },
            label = { Text("Название проекта") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = taskCode, onValueChange = { taskCode = it },
            label = { Text("Код задачи") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = keepSaved, onCheckedChange = { keepSaved = it })
            Text("Запомнить все поля", fontSize = 14.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                vm.save(login, password, companyId, projectTitle, taskCode, keepSaved, onClose)
            }) { Text("Сохранить") }
            OutlinedButton(onClick = {
                vm.check(login, password, companyId, projectTitle, taskCode)
            }) { Text("Проверить") }
            OutlinedButton(onClick = onClose) { Text("Назад") }
        }
        Text(status, fontSize = 13.sp)
    }
}
