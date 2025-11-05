package com.example.mymusic.Screens

import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mymusic.Roomdb.MusicEntity
import com.example.mymusic.Roomdb.MyRepository
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.PreferenceDatastore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last

import kotlinx.coroutines.launch

class WidgetViewModel(private val pref : PreferenceDatastore , private val repository: MyRepository) : ViewModel() {
    var _setting = MutableStateFlow(0)
    var setting = _setting.asStateFlow()
    var _song = MutableStateFlow<Music?>(null)
    var song = _song.asStateFlow()
    var _duration = MutableStateFlow(0L)
    var duration = _duration.asStateFlow()
    var list = emptyList<MusicEntity?>()
init {
    viewModelScope.launch {
        val saved = pref.getData()
        _setting.value = saved.setting ?: 0
        MusicData.setting.value = saved.setting ?: 0
        _duration.value = saved.duration
        getMusic()
        Log.d("tag1233" ,_song.value.toString())
        MusicData.currentDuration.value = _duration.value
    }
}

    fun onSettingClicked(){
        val new = (setting.value + 1) % 3
        viewModelScope.launch {
            pref.saveSetting(new)
            _setting.value = new
        }
    }
    fun getMusic(){
        viewModelScope.launch(Dispatchers.IO) {
             repository.getMusic().collectLatest {
                 Log.d("tagg1", it.map { it?.title ?: "  " }.toString())
                 if (it.isNotEmpty()) {
                    list = it
                     _song.value = it.last()?.toMusic()
                     MusicData.currentPlaying.value = it.last()?.toMusic()
                 }
             }
        }

    }
}
fun MusicEntity.toMusic() : Music{
    return Music(id = id , title = title , uri = uri.toUri() , albumId = albumId , artist = artist , duration = duration)
}