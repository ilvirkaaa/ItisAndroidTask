package com.example.firstapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SongDao {
    @Insert
    suspend fun insertSong(song: SongEntity)

    @Query("SELECT * FROM songs WHERE userId = :userId ORDER BY title ASC")
    suspend fun getSongsByTitle(userId: Long): List<SongEntity>

    @Query("SELECT * FROM songs WHERE userId = :userId ORDER BY artist ASC")
    suspend fun getSongsByArtist(userId: Long): List<SongEntity>

    @Query("SELECT * FROM songs WHERE userId = :userId ORDER BY genre ASC")
    suspend fun getSongsByGenre(userId: Long): List<SongEntity>

    @Query("SELECT * FROM songs WHERE userId = 0 ORDER BY title ASC")
    suspend fun getGeneralSongs(): List<SongEntity>


}