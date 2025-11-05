package com.example.mymusic.Screens

import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.mymusic.Service.MusicService
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.PreferenceDatastore
import com.example.mymusic.utility.Utility
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    navController: NavController,
    viewmodel: FavoriteViewmodel,
    preference: PreferenceDatastore
) {
    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text(text = "MyMusic")
                } ,
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Default.KeyboardArrowLeft ,
                            contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Utility.themeColor , titleContentColor = Color.White , navigationIconContentColor = Color.White)
            )
        }
    ) { innerPadding ->
        val music = MusicData.currentPlaying.collectAsStateWithLifecycle().value
       val context = LocalContext.current
        val musicList = MusicData.musicFiles.collectAsStateWithLifecycle().value
        val favSongs_ = viewmodel.favorites.collectAsStateWithLifecycle().value
        val favSongs by remember {
            mutableStateOf(mutableListOf<Long>())
        }
        favSongs_.forEach {
            favSongs.add(it.songId)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) ,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            var sliderState by remember {
                mutableStateOf(MusicData.currentDuration.value.toFloat() / MusicData.currentPlaying.value?.duration!!)
            }
            LaunchedEffect(MusicData.isPlaying.collectAsStateWithLifecycle().value) {
                Log.d("tagPl" , MusicData.currentDuration.value.toString())
                while (MusicData.isPlaying.value) {
                    sliderState =
                        MusicData.currentDuration.value.toFloat() / MusicData.currentPlaying.value?.duration!!
                    delay(1000)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            AsyncImage(
                model = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"),
                   music?.albumId!!
                ) ,
                contentDescription = "Music Image" ,
                error = painterResource(R.drawable.music_note_24px),
                modifier = Modifier.size(270.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = music.title ,
                fontSize = 18.sp ,
                fontWeight = FontWeight.SemiBold ,
                maxLines = 1 ,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = music.artist ,
                maxLines = 1 ,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(20.dp))

            Slider(
                value = sliderState ,
                onValueChange = {
                    val seekto = (it * MusicData.currentPlaying.value?.duration!!).toLong()
                    MusicData.currentDuration.value = seekto
                    Intent(context , MusicService::class.java).also {
                        it.action = if (MusicData.isPlaying.value) Actions.PLAY.toString() else Actions.PAUSE.toString()
                        it.data = MusicData.currentPlaying.value!!.uri
                        context.startService(it)
                    }

                    sliderState = it
                } ,
                valueRange = 0f..1f ,
                enabled = true,
                modifier = Modifier.padding(horizontal = 10.dp)

            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp) ,
                horizontalArrangement = Arrangement.SpaceBetween

            ) {
               Text(
                   text = Utility.converttoMMSS(MusicData.currentDuration.collectAsStateWithLifecycle().value)  ,
                   fontSize = 14.sp
               )
                Text(
                    text = Utility.converttoMMSS(MusicData.currentPlaying.collectAsStateWithLifecycle().value?.duration!!) ,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(75.dp)
            .padding(horizontal = 12.dp) ,
            horizontalArrangement = Arrangement.SpaceBetween){
            IconButton(onClick = {
               navController.navigate(AddScreen(false))
            }) {
                Icon(imageVector = Icons.Default.PlaylistAdd ,
                    contentDescription = "playlist" ,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(72.dp))
            }
            IconButton(
                onClick = {
                    val index = MusicData.musicFiles.value.indexOf(MusicData.currentPlaying.value)
                    if (index > 0){
                        Intent(context , MusicService::class.java).also {
                            it.action = Actions.PREV.toString()
                            it.data = musicList[index -1].uri
                            context.startService(it)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious ,
                    contentDescription = "SkipPrev" ,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(48.dp)
                )
            }
            IconButton(
                onClick = {
                    Intent(context , MusicService::class.java).also {
                        it.action = if (MusicData.isPlaying.value) Actions.PAUSE.toString() else Actions.PLAY.toString()
                        it.data = MusicData.currentPlaying.value?.uri!!
                      context.startService(it)
                    }
                }
            ) {
                val isPlaying = MusicData.isPlaying.collectAsStateWithLifecycle().value
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow ,
                    contentDescription = "Play" ,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(48.dp)

                )
            }
            IconButton(
                onClick = {
                    val index = MusicData.musicFiles.value.indexOf(MusicData.currentPlaying.value)
                    val size = musicList.size
                    if (index < size-1) {.3220
                        Intent(context, MusicService::class.java).also {
                            it.action = Actions.NEXT.toString()
                            it.data = musicList[index + 1].uri
                            context.startService(it)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext ,
                    contentDescription = "SkipNext" ,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(48.dp)

                )
            }
            var favClicked by remember {
                mutableStateOf(false)
            }
            val curr = MusicData.currentPlaying.collectAsStateWithLifecycle().value?.id
            if (favSongs.contains(curr)){
                favClicked = true
            }
            IconButton(
                onClick = {
                    if (favClicked){
                        viewmodel.deleteFavorite(FavoriteSong(curr!!))
                        Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
                    }
                    else{
                        viewmodel.addFavorite(FavoriteSong(curr!!))
                        Toast.makeText(context, "Added to favorites", Toast.LENGTH_SHORT).show()

                    }
                   favClicked = !favClicked
                }
            ) {
                Icon(
                    imageVector = if (!favClicked) Icons.Default.FavoriteBorder else Icons.Default.Favorite ,
                    contentDescription = "favorite" ,
                    tint = Color.Red
                )
            }
        }

        }
    }
}