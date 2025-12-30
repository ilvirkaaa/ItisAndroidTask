package com.example.firstapp.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun ErrorMessage(message: String) {
    Text(message, color = Color.Red)
}