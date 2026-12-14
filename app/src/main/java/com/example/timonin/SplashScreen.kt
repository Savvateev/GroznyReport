package com.example.timonin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay

/** Стартовый экран: готовая заставка с логотипом; через [durationMs] вызывает [onFinished]. */
@Composable
fun SplashScreen(onFinished: () -> Unit, durationMs: Long = 2000L) {
    LaunchedEffect(Unit) {
        delay(durationMs)
        onFinished()
    }
    Image(
        painter = painterResource(R.drawable.splash_bg),
        contentDescription = "Заставка с логотипом",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}
