package com.example.firstapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val lightColorScheme = lightColorScheme()
private val darkColorScheme = darkColorScheme()


@Composable
fun NotificationsAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) darkColorScheme else lightColorScheme
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
