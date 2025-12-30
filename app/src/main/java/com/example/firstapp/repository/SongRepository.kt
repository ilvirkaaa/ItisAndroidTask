package com.example.firstapp.repository

import android.content.Context
import com.example.firstapp.data.local.AppDatabase
import com.example.firstapp.data.local.SeedData
import com.example.firstapp.data.local.SongEntity

class SongRepository(context: Context) {
    private val songDao = AppDatabase.getDatabase(context).songDao()

    suspend fun addSong(userId: Long, title: String, artist: String, genre: String) {
        songDao.insertSong(SongEntity(userId = userId, title = title, artist = artist, genre = genre))
    }

    suspend fun getSongs(userId: Long, sortBy: String): List<SongEntity> {
        return when (sortBy) {
            "title" -> songDao.getSongsByTitle(userId)
            "artist" -> songDao.getSongsByArtist(userId)
            "genre" -> songDao.getSongsByGenre(userId)
            else -> songDao.getSongsByTitle(userId)
        }
    }

    suspend fun getAllVisibleSongs(userId: Long, sortBy: String): List<SongEntity> {
        val generalSongs = songDao.getGeneralSongs()
        val userSongs = getSongs(userId, sortBy)

        return (generalSongs + userSongs).sortedWith(
            when (sortBy.lowercase()) {
                "artist" -> compareBy { it.artist.lowercase() }
                "genre"  -> compareBy { it.genre.lowercase() }
                else     -> compareBy { it.title.lowercase() }
            }
        )
    }

    suspend fun seedGeneralSongsIfEmpty() {
        if (songDao.getGeneralSongs().isEmpty()) {
            SeedData.initialSongs.forEach { songDao.insertSong(it) }
        }
    }
}