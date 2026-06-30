package com.example.neteasemusic.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.neteasemusic.model.Song

@Dao
interface SongDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<Song>)

    @Query("SELECT * FROM songs ORDER BY id ASC")
    suspend fun getAllSongs(): List<Song>

    @Query("DELETE FROM songs")
    suspend fun deleteAll()
}