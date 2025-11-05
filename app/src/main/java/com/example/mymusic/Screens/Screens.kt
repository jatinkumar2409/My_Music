package com.example.mymusic.Screens

import kotlinx.serialization.Serializable


    @Serializable
    object SongsScreen

    @Serializable
    object PlayerScreen

    @Serializable
    object HomeScreen

    @Serializable
    object ArtistScreen

    @Serializable
    object FavoriteScreen

    @Serializable
    object PlaylistsScreen

    @Serializable
    object AboutScreen

    @Serializable
    object AlbumScree

     @Serializable
     data class AddScreen(val isSongs : Boolean ,var playlistName : String = "")