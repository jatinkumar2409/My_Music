package com.example.mymusic.Roomdb

import androidx.room.Database
import androidx.room.RoomDatabase

@Database( entities = [FavoriteSong::class , PlaylistsSong::class , Playlist::class , MusicEntity::class] , version = 5 , exportSchema = false)
abstract class myDatabase : RoomDatabase() {
    abstract fun getDao() : FavDao
}