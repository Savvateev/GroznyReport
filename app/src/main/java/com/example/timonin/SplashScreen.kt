package com.example.timonin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Стартовый экран с логотипом; через [durationMs] вызывает [onFinished]. */
@Composable
fun SplashScreen(onFinished: () -> Unit, durationMs: Long = 2000L) {
    LaunchedEffect(Unit) {
        delay(durationMs)
        onFinished()
    }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = "Логотип",
            modifier = Modifier.fillMaxWidth(0.7f)
        )
        Text("Большие связи", fontSize = 22.sp, modifier = Modifier.padding(top = 16.dp))
    }
}
