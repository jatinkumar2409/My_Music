package com.example.mymusic.Screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymusic.Roomdb.MyRepository
import com.example.mymusic.Roomdb.Playlist
import com.example.mymusic.Roomdb.PlaylistsSong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val repository: MyRepository
) : ViewModel(){
    val playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlistsSongs = MutableStateFlow<List<PlaylistsSong>>(emptyList())
    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getPlaylists().collect {
                playlists.value = it
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getPlaylistsSongs().collect {
                playlistsSongs.value = it
            }
        }
    }
    fun addPlaylistSong(playlistsSong: PlaylistsSong){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSongtoPlaylist(playlistsSong)
        }

    }
    fun addPlaylist(playlist: Playlist){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addPlaylist(playlist)
        }
    }
    fun deletePlaylist(playlist: Playlist){
        viewModelScope.launch(Dispatchers.IO) {
           repository.deletePlaylist(playlist)
        }
    }
    fun deletePlaylistSong(playlistsSong: PlaylistsSong){
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSongFromPlaylist(playlistsSong)
        }
    }
}