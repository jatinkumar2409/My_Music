package com.example.mymusic.utility

import androidx.compose.ui.graphics.Color


object Utility {
    val channelId = "MediaNotification"
    val themeColor = Color(0xFF258dfb)
    fun converttoMMSS(milisec : Long) : String{
        // 40000
        val sec_ = milisec / 1000
        val min = sec_ / 60
        val sec = sec_ % 60
        val time = if (min < 10) "0$min" else "$min"
        val timeSec = if (sec < 10) "0$sec" else "$sec"
        return "$time:$timeSec"
    }
}
data class Screens(val screenName : Any , val screenTitle: String , val index : Int)
data class Artists(val name : String , val albumId : Long , val songsCount : Int = 0)
data class SongData(val name : String , val duration : Long , val songId : Long)

