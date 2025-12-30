package com.example.firstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.firstapp.ui.navigation.NavRoutes
import com.example.firstapp.ui.screens.AddSongScreen
import com.example.firstapp.ui.screens.ContentListScreen
import com.example.firstapp.ui.screens.DeletedAccountScreen
import com.example.firstapp.ui.screens.LoginScreen
import com.example.firstapp.ui.screens.ProfileScreen
import com.example.firstapp.ui.screens.RegisterScreen
import com.example.firstapp.viewmodel.SharedViewModel
import com.example.firstapp.viewmodel.SongViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val navController = rememberNavController()

            val sharedViewModel: SharedViewModel = SharedViewModel(application)
            val songViewModel: SongViewModel = SongViewModel(application)

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.LOGIN
                ) {
                    composable(NavRoutes.LOGIN) {
                        LoginScreen(navController, sharedViewModel)
                    }
                    composable(NavRoutes.REGISTER) {
                        RegisterScreen(navController, sharedViewModel)
                    }
                    composable(NavRoutes.CONTENT_LIST) {
                        ContentListScreen(navController, sharedViewModel, songViewModel)
                    }
                    composable(NavRoutes.ADD_SONG) {
                        AddSongScreen(navController, sharedViewModel, songViewModel)
                    }
                    composable(NavRoutes.PROFILE) {
                        ProfileScreen(navController, sharedViewModel)
                    }
                    composable(NavRoutes.DELETED_ACCOUNT) {
                        DeletedAccountScreen(navController, sharedViewModel)
                    }
                }
            }
        }
    }
}