package com.example.mymusic.Roomdb

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FavoriteSong(
@PrimaryKey(autoGenerate = false)
    val songId : Long
)
