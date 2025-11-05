package com.example.mymusic.Roomdb

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity
data class PlaylistsSong(
    @PrimaryKey(autoGenerate =true)
    val id : Int = 0,
    val songId : Long,
    val playlistName : String
)

@Entity
data class Playlist(
    @PrimaryKey(autoGenerate = true)
    val id : Int = 0 ,
    val playlistName : String
)