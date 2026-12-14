package com.example.timonin

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Цвета заставки и логотипа: тёмно-синий фон и оранжевые ветви дерева. */
val BrandNavy = Color(0xFF13294B)
val BrandNavyDeep = Color(0xFF0A1830)
val BrandOrange = Color(0xFFEAA248)
val BrandOrangeDark = Color(0xFFC9782A)

private val BrandColors: ColorScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4F2),
    onPrimaryContainer = BrandNavyDeep,
    secondary = BrandOrange,
    onSecondary = BrandNavyDeep,
    secondaryContainer = Color(0xFFFBE7CF),
    onSecondaryContainer = BrandNavyDeep,
    tertiary = BrandOrangeDark,
    onTertiary = Color.White,
    background = Color.White,
    surface = Color.White,
    onSurface = BrandNavyDeep,
    outline = BrandOrange,
    error = Color(0xFFB3261E)
)

/** Тема приложения: основные кнопки тёмно-синие, контуры и акценты оранжевые. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BrandColors, content = content)
}
