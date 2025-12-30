package com.example.firstapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firstapp.R
import com.example.firstapp.ui.navigation.NavRoutes
import com.example.firstapp.viewmodel.SharedViewModel
import kotlinx.coroutines.launch

@Composable
fun DeletedAccountScreen(navController: NavController, viewModel: SharedViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.deleted_account_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.deleted_account_message))

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            coroutineScope.launch {
                viewModel.restoreAccount()
                navController.navigate(NavRoutes.CONTENT_LIST) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }) {
            Text(stringResource(R.string.restore_button))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    viewModel.permanentDelete()
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text(stringResource(R.string.delete_permanently_button))
        }
    }
}