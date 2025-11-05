package com.example.mymusic.Roomdb

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FavDao {
    @Upsert
    suspend fun addFavorite(favorite: FavoriteSong)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteSong)

    @Query("Select * from FavoriteSong")
    fun loadFavorites() : Flow<List<FavoriteSong>>

    @Upsert
    suspend fun addSongtoPlaylist(song: PlaylistsSong)

    @Delete
    suspend fun deleteSongFromPlaylist(song: PlaylistsSong)

    @Query("Select * from PlaylistsSong")
    fun getAllPlaylistsSongs() : Flow<List<PlaylistsSong>>

    @Upsert
    suspend fun addPlaylist(playlist: Playlist)

    @Delete
    suspend fun deletePlaylist(playlist: Playlist)

    @Query("Select * from playlist")
    fun getAllPlaylists() : Flow<List<Playlist>>

    @Upsert
    suspend fun saveMusic(musicEntity: MusicEntity)

    @Delete
    suspend fun deleteMusic(musicEntity: MusicEntity)

    @Query("Select * from musicentity")
    fun getMusic() : Flow<List<MusicEntity>>
}