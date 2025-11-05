package com.example.mymusic.Roomdb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.stateIn

class MyRepository(val dao: FavDao) {
    suspend fun loadFavorites(): Flow<List<FavoriteSong>>{
        return dao.loadFavorites()
    }
    suspend fun addFavorite(favoriteSong: FavoriteSong){
        dao.addFavorite(favoriteSong)
    }
    suspend fun deleteFavorite(favoriteSong: FavoriteSong){
        dao.deleteFavorite(favoriteSong)
    }
    suspend fun getPlaylistsSongs() : Flow<List<PlaylistsSong>>{
        return dao.getAllPlaylistsSongs()
    }
    suspend fun addSongtoPlaylist(song: PlaylistsSong){
        dao.addSongtoPlaylist(song)
    }
    suspend fun deleteSongFromPlaylist(song: PlaylistsSong){
        dao.deleteSongFromPlaylist(song)
    }
    suspend fun addPlaylist(playlist: Playlist){
        dao.addPlaylist(playlist)
    }
    suspend fun deletePlaylist(playlist: Playlist){
        dao.deletePlaylist(playlist)
    }
    fun getPlaylists() : Flow<List<Playlist>>{
        return dao.getAllPlaylists()
    }
    suspend fun addMusic(musicEntity: MusicEntity){
        dao.saveMusic(musicEntity)
    }
    suspend fun deleteMusic(musicEntity: MusicEntity){
        dao.deleteMusic(musicEntity)
    }
    fun getMusic() : Flow<List<MusicEntity?>>{
        return dao.getMusic()
    }
}