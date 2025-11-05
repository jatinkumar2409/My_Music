package com.example.mymusic.Screens

import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.mymusic.Actions.Actions
import com.example.mymusic.R
import com.example.mymusic.Roomdb.MusicEntity
import com.example.mymusic.Service.MusicService
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.utility.Artists
import com.example.mymusic.widgets.SearchWidget

@Composable
fun ArtistScreen(
    musicList: List<Music>,
    navController: NavController,
    preference: WidgetViewModel
) {

    val musicList_ = mutableListOf<String>()
    musicList.forEach {
        musicList_.add(it.artist)
    }
    var showSongs by rememberSaveable {
        mutableStateOf(false)
    }
    var songs by remember {
        mutableStateOf<List<Music>>(emptyList())
    }
    val context = LocalContext.current
    val artistNames = musicList_.distinct()
    val artistList = mutableListOf<Artists>()

    artistNames.forEach { name ->

      val albumId = musicList.find {
            it.artist == name
        }?.albumId
        val songsCount = musicList.filter {
            it.artist == name
        }.size
        artistList.add(Artists(name , albumId!! , songsCount))
    }
    BackHandler(enabled = true) {
        if (showSongs) showSongs = false else navController.navigate(HomeScreen){
            popUpTo(HomeScreen){
                inclusive = true
            }
        }

    }
    Box(modifier = Modifier.fillMaxSize()) {

        if (!showSongs) {
            val searchValue = remember {
                mutableStateOf("")
            }
            val searchList = remember {
                mutableStateOf(artistList)
            }
            Column(modifier = Modifier.fillMaxSize()) {
                SearchWidget(searchValue , {
                    searchList.value = artistList
                    searchValue.value = ""
                }) { text ->
                    searchList.value = artistList.filter {
                        it.name.contains(text , ignoreCase = true)
                    } as MutableList<Artists>
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchList.value) { item ->
                        Artist(item) { name ->
                            showSongs = true
                            songs = musicList.filter {
                                it.artist == name
                            }
                        }
                    }
                }
            }
        }
        if (showSongs) {
            val searchValue = remember {
                mutableStateOf("")
            }
             var songsId = rememberSaveable {
                 mutableStateOf(mutableListOf<Long>())
             }
            songs.forEach {
               songsId.value.add(it.id)
            }

             val songsList = remember {
                 mutableStateOf(MusicData.musicFiles.value.filter {
                     songsId.value.contains(it.id)
                 })
             }
            Column(modifier = Modifier.fillMaxSize()) {
                SearchWidget(searchValue , {
                     songsList.value = songs
                    searchValue.value = ""
                }) { text ->
                     songsList.value = songs.filter {
                         it.title.contains(text , ignoreCase = true)
                     }
                }
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(songsList.value) { item ->
                        DisplaySongs(item) {
                            MusicData.currentPlaying.value = item
                            MusicData.currentDuration.value = 0L
                            MusicData.isPlaying.value = true
                            Intent(context, MusicService::class.java).also {
                                it.action = Actions.PLAY.toString()
                                it.data = item.uri
                                context.startService(it)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Artist(artists: Artists, onItemClick : (String) -> Unit){
    Row(modifier = Modifier
        .fillMaxSize()
        .clickable {
            onItemClick(artists.name)
        }
        .padding(vertical = 4.dp, horizontal = 8.dp) ,
        verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart") ,artists.albumId) ,
            contentDescription = "Artist Image" ,
            placeholder = painterResource(R.drawable.music_note_24px) ,
            error = painterResource(R.drawable.music_note_24px) ,
            modifier = Modifier.size(72.dp) ,
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = artists.name ,
                fontWeight = FontWeight.SemiBold ,
                maxLines = 1 ,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${artists.songsCount} " + if (artists.songsCount == 1) "song" else "songs",
                fontSize = 14.sp ,
                maxLines = 1 ,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}