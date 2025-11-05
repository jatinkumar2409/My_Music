package com.example.mymusic.Screens

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.mymusic.Actions.Actions
import com.example.mymusic.Service.MusicService
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.widgets.SearchWidget
import androidx.compose.runtime.remember
import com.example.mymusic.Roomdb.MusicEntity

@Composable
fun SongsScreen(musicList: List<Music>, context: Context, preference: WidgetViewModel) {
 var searchValue = remember{
     mutableStateOf("")
 }
        if (musicList.isNotEmpty()) {
            var searchList = remember {
                mutableStateOf(musicList)
            }
            Column(modifier = Modifier.fillMaxSize()){
            SearchWidget(searchValue ,{
                searchValue.value = ""
                searchList.value = musicList
            }){ text ->
                    searchList.value = musicList.filter {
                        it.title.contains(text , ignoreCase = true)
                    }
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(searchList.value) { item ->
                    DisplaySongs(item) {
                        MusicData.currentPlaying.value = item
                        MusicData.currentDuration.value = 0L
                        MusicData.isPlaying.value = true
//                        MusicData.currentPlaying.value?.let {
//                            preference.saveMusic(MusicEntity(id = it.id , title = it.title , artist = it.artist , albumId = it.albumId , uri = it.uri.toString() , duration = it.duration))
//                        }
                        Intent(context, MusicService::class.java).also {
                            it.action = Actions.PLAY.toString()
                            it.data = item.uri
                            context.startService(it)
                        }
                    }
                }
            } }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "No songs found", color = Color.DarkGray)
            }
        }
    }
