package com.example.timonin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Экран входа в Yougile: логин и пароль, чекбокс «Запомнить», по кнопке запрашивается API-ключ. */
@Composable
fun LoginScreen(vm: LoginViewModel = viewModel()) {
    var login by remember { mutableStateOf(vm.initialLogin) }
    var password by remember { mutableStateOf(vm.initialPassword) }
    var companyId by remember { mutableStateOf(vm.initialCompanyId) }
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
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = remember, onCheckedChange = { remember = it })
            Text("Запомнить логин и пароль", fontSize = 14.sp)
        }
        Button(onClick = { vm.requestKey(login, password, companyId, remember) }) {
            Text("Получить API-ключ")
        }
        Spacer(Modifier.height(4.dp))
        Text(status, fontSize = 13.sp)
    }
}
