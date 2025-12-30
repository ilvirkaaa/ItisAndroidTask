package com.example.firstapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firstapp.R
import com.example.firstapp.ui.navigation.NavRoutes
import com.example.firstapp.viewmodel.SharedViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController, viewModel: SharedViewModel) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(R.string.username_hint)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password_hint)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Button(onClick = {
                if (username.isBlank() || password.isBlank()) {
                    error = context.getString(R.string.error_empty_fields)
                    return@Button
                }

                isLoading = true
                coroutineScope.launch {
                    val user = viewModel.login(username.trim(), password.trim())
                    isLoading = false
                    if (user != null) {
                        if (user.deletedAt != null) {
                            viewModel.setCurrentUser(user)
                            navController.navigate(NavRoutes.DELETED_ACCOUNT)
                        } else {
                            navController.navigate(NavRoutes.CONTENT_LIST)
                        }
                    } else {
                        error = context.getString(R.string.error_invalid_credentials)
                    }
                }
            }) {
                Text(stringResource(R.string.login_button))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = { navController.navigate(NavRoutes.REGISTER) }) {
            Text(stringResource(R.string.go_to_register))
        }

        if (error.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }
    }
}