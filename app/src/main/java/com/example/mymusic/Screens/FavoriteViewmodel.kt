package com.example.mymusic.Screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mymusic.Roomdb.FavoriteSong
import com.example.mymusic.Roomdb.MyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class FavoriteViewmodel(
    private val repository: MyRepository
) : ViewModel() {
    val favorites = MutableStateFlow<List<FavoriteSong>>(emptyList())
    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.loadFavorites().collect {
                favorites.value = it
            }
        }
    }
    fun addFavorite(favoriteSong: FavoriteSong){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addFavorite(favoriteSong)
        }
    }
    fun deleteFavorite(favoriteSong: FavoriteSong){
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFavorite(favoriteSong)
        }
    }
}