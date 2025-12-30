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
import com.example.firstapp.viewmodel.SharedViewModel
import com.example.firstapp.viewmodel.SongViewModel
import kotlinx.coroutines.launch

@Composable
fun AddSongScreen(
    navController: NavController,
    sharedViewModel: SharedViewModel,
    songViewModel: SongViewModel
) {
    val context = LocalContext.current
    val user by sharedViewModel.currentUser.collectAsState()
    val userId = user?.id ?: return  // или обработай ошибку

    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.song_title_hint)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = artist,
            onValueChange = { artist = it },
            label = { Text(stringResource(R.string.artist_hint)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = genre,
            onValueChange = { genre = it },
            label = { Text(stringResource(R.string.genre_hint)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (title.isBlank() || artist.isBlank() || genre.isBlank()) {
                error = context.getString(R.string.error_empty_fields)
                return@Button
            }

            coroutineScope.launch {
                songViewModel.addSong(
                    userId = userId,
                    title = title.trim(),
                    artist = artist.trim(),
                    genre = genre.trim()
                )
                navController.popBackStack()
            }
        }) {
            Text(stringResource(R.string.save_song_button))
        }

        if (error.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}