package com.example.mymusic.Roomdb

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RoomRepo(private val repository: MyRepository) {

    val scope = CoroutineScope(Dispatchers.Default)
    var list = emptyList<MusicEntity?>()
    init {
        scope.launch(Dispatchers.IO) {
       repository.getMusic().collectLatest {
           list = it
       }
        }
    }
    fun addMusic(musicEntity: MusicEntity){
     scope.launch(Dispatchers.IO) {
                 if (list.isNotEmpty()) {
                     list.forEach {
                         it?.let {
                             Log.d("tagg23" , "roomrepo called")
                             repository.deleteMusic(it)
                         }
                     }
                 }
                 repository.addMusic(musicEntity)
     }
    }

}