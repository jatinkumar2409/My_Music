package com.example.mymusic

import android.net.Uri

data class Music(
    val id : Long ,
    val albumId : Long ,
    val title : String ,
    val artist : String ,
    val duration : Long ,
    val uri : Uri
)