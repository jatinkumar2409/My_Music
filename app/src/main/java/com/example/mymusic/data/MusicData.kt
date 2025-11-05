package com.example.mymusic.data

import android.content.Context
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import com.example.mymusic.Music
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel


object MusicData {
    var musicFiles = MutableStateFlow<List<Music>>(emptyList()) // mutable list
    val musicList = MutableStateFlow<List<Music>>(emptyList()) //Constant list
    var player: Player? = null
    var currentPlaying = MutableStateFlow<Music?>(null)
    var isPlaying = MutableStateFlow(false)
    var currentDuration = MutableStateFlow(0L)

    var setting = MutableStateFlow(0)


    fun musicDuration() {
        CoroutineScope(Dispatchers.Main).launch {
            while (isPlaying.value) {
                delay(1000)
                currentDuration.value = player?.currentPosition!!
                if (currentDuration.value == currentPlaying.value?.duration){
                    player?.seekTo(0L)
                    currentDuration.value = 0L
                }
            }
        }
    }

    fun addMusic(list: List<Music>) {
        musicList.value = list
        musicFiles.value = list
    }
}

