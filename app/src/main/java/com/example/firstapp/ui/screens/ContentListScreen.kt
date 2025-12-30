package com.example.firstapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firstapp.R
import com.example.firstapp.data.local.SongEntity
import com.example.firstapp.ui.components.SortBottomSheet
import com.example.firstapp.ui.navigation.NavRoutes
import com.example.firstapp.viewmodel.SharedViewModel
import com.example.firstapp.viewmodel.SongViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentListScreen(
    navController: NavController,
    sharedViewModel: SharedViewModel,
    songViewModel: SongViewModel
) {
    val user by sharedViewModel.currentUser.collectAsState()
    val userId = user?.id ?: return@ContentListScreen

    val songs by songViewModel.songs.collectAsState()
    val sortBy by songViewModel.sortBy.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(sortBy) {
        songViewModel.loadSongs(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.content_list_title)) },
                actions = {
                    IconButton(onClick = { navController.navigate(NavRoutes.PROFILE) }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = stringResource(R.string.profile_title)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(NavRoutes.ADD_SONG) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_song_button)
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            Button(onClick = { showBottomSheet = true }) {
                Text(stringResource(R.string.sort_bottom_sheet_title))
            }

            LazyColumn {
                items(songs) { song ->
                    SongItem(song)
                }
            }
        }
    }

    if (showBottomSheet) {
        SortBottomSheet(
            onDismiss = { showBottomSheet = false },
            onSortSelected = { selectedSort ->
                songViewModel.setSortBy(selectedSort)
                showBottomSheet = false
            }
        )
    }
}

@Composable
fun SongItem(song: SongEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Title: ${song.title}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = "Artist: ${song.artist}")
            Text(text = "Genre: ${song.genre}")
        }
    }
}