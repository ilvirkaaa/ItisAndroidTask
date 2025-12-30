package com.example.firstapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.firstapp.data.local.SongEntity
import com.example.firstapp.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SongViewModel(application: Application) : AndroidViewModel(application) {
    private val songRepository = SongRepository(application)
    private val _songs = MutableStateFlow<List<SongEntity>>(emptyList())
    val songs: StateFlow<List<SongEntity>> = _songs.asStateFlow()
    private val _sortBy = MutableStateFlow("title")
    val sortBy: StateFlow<String> = _sortBy.asStateFlow()

    suspend fun loadSongs(userId: Long) {
        songRepository.seedGeneralSongsIfEmpty()

        _songs.value = songRepository.getAllVisibleSongs(userId, _sortBy.value)
    }

    suspend fun addSong(userId: Long, title: String, artist: String, genre: String) {
        songRepository.addSong(userId, title, artist, genre)
        loadSongs(userId)
    }

    fun setSortBy(sort: String) {
        _sortBy.value = sort
    }
}