package com.example.mymusic.Screens

import android.R
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.mymusic.Roomdb.Playlist
import com.example.mymusic.Roomdb.PlaylistsSong
import com.example.mymusic.data.MusicData
import com.example.mymusic.utility.Utility
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreenComp(isSong : Boolean = false , viewModel: PlaylistsViewModel , navController: NavController , playlistName : String) {
    var selected by rememberSaveable {
        mutableStateOf(0)
    }
     var selectedSongs by remember {
         mutableStateOf(mutableListOf<Long>())
     }
    val songInPlaylists by remember {
        mutableStateOf(mutableListOf<String>())
    }
    var checked_ by rememberSaveable {
        mutableStateOf(0)
    }
    var preChecked by remember {
        mutableStateOf(0)
    }


    val scope = rememberCoroutineScope()
   val context = LocalContext.current
//    Log.d("tag", viewModel.playlists.value.toString())
    Scaffold(topBar = {
        TopAppBar(title = {
            Text(text = if (isSong) "$selected selected" else "$checked_ selected")
        } , navigationIcon = {
            Icon(imageVector = Icons.AutoMirrored.Default.KeyboardArrowLeft , contentDescription = "Back" , modifier = Modifier.clickable{
                navController.popBackStack()
            })
        } , actions = {
            Text(text = "Save" , modifier = Modifier.clickable{
                if (isSong) {
                    if (selected>0) {
                        viewModel.addPlaylist(Playlist(playlistName = playlistName))
                        Log.d("tagsel", "$selectedSongs")
                        selectedSongs.forEach {
                            viewModel.addPlaylistSong(
                                PlaylistsSong(
                                    songId = it,
                                    playlistName = playlistName
                                )
                            )
                        }
                        navController.navigate(HomeScreen){
                            popUpTo(HomeScreen){
                                inclusive = true
                            }
                        }
                        Toast.makeText(context, "Playlist created", Toast.LENGTH_SHORT).show()
                    }
                    else {
                        Toast.makeText(context, "Can't save", Toast.LENGTH_SHORT).show()
                    }
                }
                else {
                    if (checked_ > 0 && checked_> preChecked) {
                        songInPlaylists.forEach {
                            viewModel.addPlaylistSong(
                                PlaylistsSong(
                                    songId = MusicData.currentPlaying.value?.id!!,
                                    playlistName = it
                                )
                            )
                        }
                        navController.navigate(HomeScreen){
                            popUpTo(HomeScreen){
                                inclusive = true
                            }
                        }
                        Toast.makeText(context, "Changes saved", Toast.LENGTH_SHORT).show()

                    }
                    else {
                        Toast.makeText(context, "Can't save", Toast.LENGTH_SHORT).show()
                    }
                }

            } , color = Color.White)
        }
            ,colors = TopAppBarDefaults.topAppBarColors(containerColor = Utility.themeColor , titleContentColor = Color.White , navigationIconContentColor = Color.White))
    }) { innerPadding ->
        if (isSong) {
            val songsList = MusicData.musicFiles.collectAsStateWithLifecycle().value
            LazyColumn(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)) {
              items(songsList) {item ->
                  Row(modifier = Modifier.fillMaxWidth()) {
                      var check by rememberSaveable {
                          mutableStateOf(false)
                      }
                      Checkbox(checked = check, onCheckedChange = { it ->
                          check = !check
                          if (it) {
                             selected += 1
                              selectedSongs.add(item.id)
                              Log.d("tagcheck", "$selectedSongs")
                          }
                          else {
                              selected -= 1
                              selectedSongs.remove(item.id)
                              Log.d("tagcheck", "$selectedSongs")

                          }
                      })
                      Spacer(modifier = Modifier.width(12.dp))
                      Column {
                          Text(
                              text = item.title,
                              fontWeight = FontWeight.SemiBold,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                          )
                          Text(
                              text = item.artist,
                              fontSize = 14.sp,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                          )
                      }
                  }
              }
            }
        }
        else{
            val playlists = viewModel.playlists.collectAsStateWithLifecycle().value
            val playlistsSongs = viewModel.playlistsSongs.collectAsStateWithLifecycle().value
            val currentPlaying = MusicData.currentPlaying.collectAsStateWithLifecycle().value
            val check by remember {
                mutableStateOf(mutableListOf<Boolean>())
            }

            LaunchedEffect(Unit) {
                playlistsSongs.forEach {  it ->
                    if (it.songId == currentPlaying?.id) {
                        songInPlaylists.add(it.playlistName)
                        checked_ += 1
                        preChecked += 1
                    }
                }

            }

             LazyColumn(modifier = Modifier.padding(innerPadding)) {
                 itemsIndexed(playlists) {index , item ->
                     var cp = playlistsSongs.filter {
                         it.songId == currentPlaying?.id
                     }
                var check_ by remember {
                    mutableStateOf(if (cp.map { it.playlistName }.contains(item.playlistName)) true else false)
                }
                     Row(verticalAlignment = Alignment.CenterVertically){
                         Checkbox(checked = check_, onCheckedChange = {
                             if (it) {
                                 checked_ += 1
                                 songInPlaylists.add(item.playlistName)

                             } else {
                                 checked_ -= 1
                                 songInPlaylists.remove(item.playlistName)
                             }
                             check_ = !check_
                         })
                         Text(
                             text = item.playlistName,
                             fontSize = 18.sp
                         )
                     }
                 }
             }
        }
    }
}