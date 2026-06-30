package com.example.neteasemusic.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,      // 必须存在
    val artist: String,     // 必须存在
    val album: String,
    val duration: String,
    val coverUrl: String,
    val audioUrl: String
)