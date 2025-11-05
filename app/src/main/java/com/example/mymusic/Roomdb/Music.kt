package com.example.mymusic.Roomdb

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class MusicEntity(
    @PrimaryKey(autoGenerate = false)
    val id : Long ,
    val albumId : Long ,
    val title : String ,
    val artist : String ,
    val duration : Long ,
    val uri : String
)
