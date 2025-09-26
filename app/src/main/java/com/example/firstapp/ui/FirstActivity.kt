package com.example.firstapp.ui

import com.example.firstapp.ui.theme.Android_HomeworkTheme
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val EXTRA_TEXT = "EXTRA_TEXT"

class FirstActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Android_HomeworkTheme {
                FirstScreen(
                    onNavigationToSecond = { text ->
                        navigateTo(SecondActivity::class.java, text)
                    },
                    onNavigationToThird = { text ->
                        navigateTo(ThirdActivity::class.java, text)
                    }
                )
            }
        }
    }

    @Composable
    private fun FirstScreen(
        onNavigationToSecond: (String) -> Unit,
        onNavigationToThird: (String) -> Unit
    ) {
        val padding = 16.dp
        val spacing = 16.dp
        var textState by remember { mutableStateOf(TextFieldValue("")) }

        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = textState,
                    onValueChange = { newValue -> textState = newValue },
                    label = { Text("Введите текст", fontSize = 14.sp) },
                    placeholder = { Text("Например: Привет") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(spacing))

                Button(
                    onClick = { onNavigationToSecond(textState.text) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("На второй экран", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(spacing))

                Button(
                    onClick = { onNavigationToThird(textState.text) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("На третий экран", fontSize = 16.sp)
                }
            }
        }
    }

    private fun navigateTo(activityClass: Class<*>, text: String) {
        val intent = Intent(this, activityClass)
        if (text.isNotBlank()) {
            intent.putExtra(EXTRA_TEXT, text)
        }
        startActivity(intent)
    }
}