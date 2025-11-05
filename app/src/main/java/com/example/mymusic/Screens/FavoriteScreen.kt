package com.example.mymusic.Screens

import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.mymusic.Actions.Actions
import com.example.mymusic.R
import com.example.mymusic.Roomdb.FavoriteSong
import com.example.mymusic.Roomdb.MusicEntity
import com.example.mymusic.Service.MusicService
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.MusicData.musicFiles
import com.example.mymusic.widgets.SearchWidget

@Composable
fun FavoriteScreen(
    viewmodel: FavoriteViewmodel,
    navController: NavController,
    preference: WidgetViewModel
) {
    BackHandler {
        navController.navigate(HomeScreen){
            popUpTo(HomeScreen){
                inclusive = true
            }
        }
    }
    val context = LocalContext.current
   val favoritesList_ = viewmodel.favorites.collectAsStateWithLifecycle().value
    val songsId by remember {
        mutableStateOf(mutableListOf<Long>())
    }
    var searchValue = remember {
        mutableStateOf("")
    }
    favoritesList_.forEach {
        songsId.add(it.songId)
    }
    var favoritesList by remember(musicFiles , songsId) {
      mutableStateOf(musicFiles.value.filter {
          songsId.contains(it.id)
      })
    }
    var searchList by remember(favoritesList) {
        mutableStateOf(favoritesList)
    }
    if (favoritesList.isNotEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
        SearchWidget(value = searchValue , onIconClick = {
            searchList = favoritesList
            searchValue.value = ""
        }) { search ->
           searchList = favoritesList.filter {
               it.title.contains(search , ignoreCase = true)
            }

        }
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(searchList) { item ->
                Displayfav(music = item, onIconClick = {
                    viewmodel.deleteFavorite(FavoriteSong(it))
                    songsId.remove(it)
                    favoritesList = favoritesList.filter { curr ->
                        curr.id != it
                    }

                    Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
                }) {
                    MusicData.musicFiles.value = favoritesList
                    Intent(context, MusicService::class.java).also {
                        it.action = Actions.PLAY.toString()
                        it.data = item.uri
                        context.startService(it)
                    }
                }
            }

        } }
    }
    else {
        Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
            Text(text = "No Favorite Songs")
        }

    }
}

@Composable
fun Displayfav(music : Music, onIconClick : (Long) -> Unit, onItemClick : () -> Unit) {
    Row(modifier = Modifier
        .fillMaxSize()
        .clickable {
            onItemClick()
        }
        .padding(vertical = 4.dp, horizontal = 8.dp) ,
        verticalAlignment = Alignment.CenterVertically ,
        horizontalArrangement = Arrangement.SpaceBetween){
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"),
                    music.albumId
                ),
                contentDescription = "Audio",
                placeholder = painterResource(R.drawable.music_note_24px),
                error = painterResource(R.drawable.music_note_24px),
                modifier = Modifier.size(72.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(
                    text = music.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = music.artist,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

            }
        }
        IconButton(
            onClick = {
               onIconClick(music.id)
            } , modifier = Modifier.size(48.dp).padding(4.dp)
        ) {
            Icon(imageVector = Icons.Default.Favorite , contentDescription = "removefavorite" , tint = Color.Red)
        }

    }
    HorizontalDivider()
    }
