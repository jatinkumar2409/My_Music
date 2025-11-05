package com.example.mymusic.Screens

import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlaylistRemove
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.mymusic.Actions.Actions
import com.example.mymusic.R
import com.example.mymusic.Roomdb.MusicEntity
import com.example.mymusic.Roomdb.Playlist
import com.example.mymusic.Roomdb.PlaylistsSong
import com.example.mymusic.Service.MusicService
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.widgets.PLaylistWidget

@Composable
fun PlaylistsScreen(
    viewModel: PlaylistsViewModel,
    navController: NavController,
    preference: WidgetViewModel
) {
    val showDialog = rememberSaveable {
        mutableStateOf(false)
    }
    val playlistName = remember {
        mutableStateOf("")
    }
     var count by rememberSaveable {
         mutableStateOf(mutableListOf<Int>())
     }

 val playlists = viewModel.playlists.collectAsStateWithLifecycle().value
    val playlistsSongs = viewModel.playlistsSongs.collectAsStateWithLifecycle().value
    var showSongs by rememberSaveable{
        mutableStateOf(false)
    }
    val context = LocalContext.current
    var current by rememberSaveable {
        mutableStateOf<String>("")
    }
        playlists.forEach { item ->
            count.add(playlistsSongs.filter {
                it.playlistName == item.playlistName
            }.size)
    }
    BackHandler(true){
        if (showSongs) showSongs =!showSongs else navController.navigate(HomeScreen)
    }
    Scaffold(floatingActionButton ={
        if (!showSongs){
            FloatingActionButton(onClick = {
                showDialog.value = true
            }){
                Icon(imageVector = Icons.Default.Add, contentDescription = "add new playlist")
            }
        }
    }) { innerPadding ->
        if (!showSongs){
            if (showDialog.value){
                PLaylistWidget(showDialog , playlistName , {
                    viewModel.addPlaylist(Playlist(playlistName = playlistName.value))
                    showDialog.value = false
                }) {
                    navController.navigate(AddScreen(true , playlistName.value))
                }
            }
           if (playlists.isNotEmpty()){
               Log.d("tag" , count.toString())
               LazyColumn {
                   items(playlists) { item ->
      ShowPlaylist(playlist = item , count = count[playlists.indexOf(item)] ,onIconClick = {
          viewModel.deletePlaylist(Playlist(id = it.id , playlistName = it.playlistName))
        val list =  playlistsSongs.filter { a ->
              a.playlistName == it.playlistName
          }
          list.forEach {
              viewModel.deletePlaylistSong(PlaylistsSong(it.id , songId = it.songId , playlistName = it.playlistName))
          }
          Toast.makeText(context, "Playlist Deleted", Toast.LENGTH_SHORT).show()
      }) {
            current = it
           showSongs = true
      }
                   }
               }
           }
            else{
               Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center) {
                   Text(text = "Your playlists will show here")
               }
           }
        }
        else{

            val curr by remember(playlistsSongs) {
             mutableStateOf(playlistsSongs.filter {
                 it.playlistName == current
             })
            }
            val currentSongs_ by remember {
                mutableStateOf(mutableListOf<Long>())
            }
            curr.forEach {
                currentSongs_.add(it.songId)
            }
            var currentSongs by remember {
                mutableStateOf(MusicData.musicFiles.value.filter {
                   currentSongs_.contains(it.id)
                })
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(currentSongs) { item ->
                    Display(music = item , onIconClick = { e ->
                        val song = playlistsSongs.find {
                            it.songId == e
                        }
                        currentSongs = currentSongs.filter {
                            it.id != song?.songId
                        }
                        viewModel.deletePlaylistSong(song!!)
                    }) {
                        MusicData.musicFiles.value = currentSongs

                        Intent(context , MusicService::class.java).also {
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

@Composable
fun ShowPlaylist(playlist: Playlist = Playlist(1 , "My playlist"), count: Int = 0, onIconClick : (Playlist) -> Unit, onItemClick : (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .clickable {
                onItemClick(playlist.playlistName)
            } ,
        verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.library_music_24px),
                contentDescription = "playlist",
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.fillMaxWidth(0.8f)) {
                Text(
                    text = playlist.playlistName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(onClick = {
             onIconClick(playlist)
        }) {
            Icon(imageVector = Icons.Default.Remove , contentDescription = "More options" ,
                modifier = Modifier.padding(2.dp))
        }
    }

}

@Composable
fun Display(music : Music, onIconClick : (Long) -> Unit, onItemClick : () -> Unit) {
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
            } , modifier = Modifier
                .size(48.dp)
                .padding(4.dp)
        ) {
            Icon(imageVector = Icons.Default.PlaylistRemove , contentDescription = "removefavorite")
        }

    }
    HorizontalDivider()
}