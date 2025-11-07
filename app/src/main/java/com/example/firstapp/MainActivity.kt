package com.example.firstapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.firstapp.ui.screen.NotificationEditScreen
import com.example.firstapp.ui.screen.NotificationSettingsScreen
import com.example.firstapp.ui.screen.UserMessagesScreen
import com.example.firstapp.ui.theme.NotificationsAppTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Разрешение получено
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED -> {
                    // Разрешение уже есть
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkNotificationPermission()

        setContent {
            NotificationsAppTheme {
                MainScreen()
            }
        }
    }
}

sealed class Screen(val route: String, val titleResId: Int) {
    object NotificationSettings : Screen(AppConstants.ROUTE_NOTIFICATION_SETTINGS, R.string.notification_settings_title)
    object NotificationEdit : Screen(AppConstants.ROUTE_NOTIFICATION_EDIT, R.string.notification_edit_title)
    object UserMessages : Screen(AppConstants.ROUTE_USER_MESSAGES, R.string.user_messages_title)
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        Screen.NotificationSettings,
        Screen.NotificationEdit,
        Screen.UserMessages
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = currentBackStackEntry?.destination

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Text(stringResource(screen.titleResId).take(3))
                        },
                        label = { Text(stringResource(screen.titleResId)) },
                        selected = currentDestination?.route == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.NotificationSettings.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.NotificationSettings.route) {
                NotificationSettingsScreen(navController)
            }
            composable(Screen.NotificationEdit.route) {
                NotificationEditScreen()
            }
            composable(Screen.UserMessages.route) {
                UserMessagesScreen()
            }
        }
    }
}