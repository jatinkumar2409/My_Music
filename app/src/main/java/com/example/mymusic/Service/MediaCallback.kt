package com.example.mymusic.Service

import android.content.Context
import android.content.Intent
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.media3.common.Player
import com.example.mymusic.Actions.Actions
import com.example.mymusic.data.MusicData
import kotlin.jvm.java
class MediaCallback(val player : Player , mediaSession : MediaSessionCompat , context: Context ) {
    val mediaCallback = object : MediaSessionCompat.Callback() {
        override fun onSeekTo(pos: Long) {
            super.onSeekTo(pos)
            player.seekTo(pos)
            MusicData.currentDuration.value = player.currentPosition

                    Intent(context , MusicService::class.java).also {
                        it.action = if (MusicData.isPlaying.value) Actions.PLAY.toString() else Actions.PAUSE.toString()
                        it.data = MusicData.currentPlaying.value?.uri
                        context.startService(it)
                    }
                }
        

        override fun onPlay() {
            super.onPlay()
            player.play()
            player.seekTo(MusicData.currentDuration.value)
            Intent(context , MusicService::class.java).also {
                it.action = Actions.PLAY.toString()
                it.data = MusicData.currentPlaying?.value?.uri
                context.startService(it)

            }
        }

        override fun onPause() {
            super.onPause()
            player.pause()
            player.seekTo(MusicData.currentDuration.value)
            Intent(context , MusicService::class.java).also {
                it.action = Actions.PAUSE.toString()
                it.data = MusicData.currentPlaying.value?.uri
                context.startService(it)

            }
        }

    }
}