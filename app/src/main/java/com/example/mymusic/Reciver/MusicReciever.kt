package com.example.mymusic.Reciver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mymusic.Actions.Actions
import com.example.mymusic.Service.MusicService
import com.example.mymusic.data.MusicData

class MusicReceiver(): BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val currentPlaying = MusicData.currentPlaying!!.value
        val musicList = MusicData.musicFiles.value
        when (intent?.action) {
            Actions.PAUSE.toString() -> {
                Intent(context, MusicService::class.java).also {
                    it.action = Actions.PAUSE.toString()
                    it.data = currentPlaying?.uri
                    context?.startService(it)
                }
            }

            Actions.PLAY.toString() -> {
                Intent(context, MusicService::class.java).also {
                    it.action = Actions.PLAY.toString()
                    it.data = currentPlaying?.uri
                    context?.startService(it)
                }
            }

            Actions.STOP.toString() -> {
                Intent(context, MusicService::class.java).also {
                    it.action = Actions.STOP.toString()
                    context?.startService(it)
                }
            }

            Actions.NEXT.toString() -> {
                val index = musicList.indexOf(currentPlaying)
                val size = musicList.size
                if (index < size-1) {
                    Intent(context, MusicService::class.java).also {
                        it.action = Actions.NEXT.toString()
                        it.data = musicList[index + 1].uri
                        context?.startService(it)
                    }
                }
            }
            Actions.PREV.toString() -> {
                val index = musicList.indexOf(currentPlaying)
                if (index > 0){
                    Intent(context , MusicService::class.java).also {
                        it.action = Actions.PREV.toString()
                        it.data = musicList[index -1].uri
                        context?.startService(it)
                    }
                }
            }
        }
    }
}