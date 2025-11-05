package com.example.mymusic.Screens

import android.app.Activity
import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.mymusic.Actions.Actions

import com.example.mymusic.R
import com.example.mymusic.Roomdb.MusicEntity
import com.example.mymusic.Service.MusicService
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.MusicData.currentPlaying
import com.example.mymusic.utility.Screens
import com.example.mymusic.utility.Utility
import com.example.mymusic.widgets.BottomPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Activity.HomeScreen(
    granted: Boolean?,
    navController: NavHostController ,
    favoriteViewmodel: FavoriteViewmodel ,
    playlistsViewModel: PlaylistsViewModel ,
    preference : WidgetViewModel
) {
  val context = LocalContext.current
    val _musicList = mutableListOf<Music>()
    val projection = arrayOf(
        MediaStore.Audio.Media._ID ,
        MediaStore.Audio.Media.TITLE ,
        MediaStore.Audio.Media.ALBUM_ID ,
        MediaStore.Audio.Media.DURATION ,
        MediaStore.Audio.Media.ARTIST
    )
  if (granted == false){
     ErrorScreen()
  }
    else if (granted== true){
        LaunchedEffect(Unit) {
            withContext(Dispatchers.IO) {
                contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection, null, null,
                    "${MediaStore.Audio.Media.TITLE} ASC"
                )?.use { cursor ->
                    val columnId = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                    val columnTitle = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                    val columnDuration = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                    val columnArtist = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                    val columnAlbumId = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(columnId)
                        val title = cursor.getString(columnTitle)
                        val duration = cursor.getLong(columnDuration)
                        val artist = cursor.getString(columnArtist)
                        val albumId = cursor.getLong(columnAlbumId)
                        _musicList.add(Music(id, albumId, title, artist, duration , ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI , id
                        )))
                    }
                }
                MusicData.addMusic(_musicList)
            }
        }
      }

      val musicList = MusicData.musicList.collectAsStateWithLifecycle().value
     val musicFiles = MusicData.musicFiles.collectAsStateWithLifecycle().value

    Scaffold(
         topBar = { TopAppBar(title = {
             Text(
                 text = "MyMusic"
             )
         } ,
             colors = TopAppBarDefaults.topAppBarColors(
                 containerColor = Utility.themeColor ,
                 titleContentColor = Color.White
             )) } ,
        bottomBar = {

            if (currentPlaying.collectAsStateWithLifecycle().value !=null) {
                val progressState = rememberSaveable {
                    mutableStateOf(0.0f)
                }

                LaunchedEffect(MusicData.isPlaying.collectAsStateWithLifecycle().value) {
                    while(MusicData.isPlaying.value) {
                        delay(1000)
                        progressState.value = MusicData.currentDuration.value.toFloat() / currentPlaying.value?.duration!!
                    }
                }
                BottomPlayer(music = currentPlaying.collectAsStateWithLifecycle().value!! ,
                    navController = navController,
                    prefViewModel = preference ,
                    onPlayClicked = {
                        if (MusicData.isPlaying.value){
                            Intent(context , MusicService::class.java).also {
                                it.action = Actions.PAUSE.toString()
                                it.data = currentPlaying.value!!.uri
                                startService(it)
                            }
                        }
                        else{
                            Intent(context , MusicService::class.java).also {
                                it.action = Actions.PLAY.toString()
                                it.data = currentPlaying.value!!.uri
                                startService(it)
                            }
                        }
                    }  ,
                    onPrevClicked = {
                        val index = MusicData.musicFiles.value.indexOf(currentPlaying.value)
                        if (index > 0){
                            Intent(context , MusicService::class.java).also {
                                it.action = Actions.PREV.toString()
                                it.data = musicFiles[index -1].uri
                                startService(it)
                            }
                        }
                    },

                    onNextClicked = {
                        val index = MusicData.musicFiles.value.indexOf(currentPlaying.value)
                        val size = musicFiles.size
                        if (index < size-1) {
                            Intent(context, MusicService::class.java).also {
                                it.action = Actions.NEXT.toString()
                                it.data = musicFiles[index + 1].uri
                                startService(it)
                            }
                        }
                    },
                   progressState = progressState
                )
            }
        }

    ) { innerPadding ->
        val scope = rememberCoroutineScope()
        val tabs = listOf(
            Screens(SongsScreen, "Songs", 0),
            Screens(ArtistScreen, "Artists", 0),
            Screens(PlaylistsScreen, "Playlists", 0),
            Screens(FavoriteScreen, "Favorites", 0),
            Screens(AboutScreen, "About", 0)
        )
        var selectedTabIndex by rememberSaveable {
            mutableStateOf(0)
        }
        val pagerState = rememberPagerState(pageCount = { tabs.size })

        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = pagerState.currentPage) {
                tabs.forEachIndexed { index, item ->
                    Tab(
                        pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                               pagerState.animateScrollToPage(index)
                            }

                        }
                    ) {
                        Text( text = item.screenTitle ,
                            modifier = Modifier.padding(1.dp))
                    }
                }
            }
            HorizontalPager(state = pagerState , modifier = Modifier.fillMaxSize()) { page ->
                when (page) {
                    0 -> SongsScreen(musicList, context , preference)
                    1 -> ArtistScreen(musicList, navController, preference)
                    2 -> PlaylistsScreen(playlistsViewModel , navController , preference)
                    3 -> FavoriteScreen(favoriteViewmodel, navController, preference)
                    4 -> AboutScreen()
                }
            }
        }
    }
  }



fun Activity.onGrant(){
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS , Uri.fromParts("package" , packageName , null)).also{
        startActivity(it)
        finish()
    }

}
@Preview
@Composable
fun Activity.ErrorScreen(){
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.MusicOff,
                contentDescription = "Music off",
                modifier = Modifier.size(120.dp)
            )
            Text(
                text = "Can't load audio files because you haven't granted the permission",
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                onGrant()
            }) {
                Text(text = "Grant")

            }
        }
    }
}

@Composable
fun DisplaySongs(music : Music , onItemClick : () -> Unit) {
            Row(modifier = Modifier
                .fillMaxSize()
                .clickable {
                    onItemClick()
                }
                .padding(vertical = 4.dp, horizontal = 8.dp) ,
                verticalAlignment = Alignment.CenterVertically){
                AsyncImage(
                    model = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart") ,music.albumId ) ,
                    contentDescription = "Audio" ,
                    placeholder = painterResource(R.drawable.music_note_24px) ,
                    error = painterResource(R.drawable.music_note_24px) ,
                    modifier = Modifier.size(72.dp) ,
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = music.title,
                         fontWeight = FontWeight.SemiBold ,
                        maxLines = 1 ,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(text = music.artist ,
                        fontSize = 14.sp ,
                        maxLines = 1 ,
                        overflow = TextOverflow.Ellipsis)

                }

            }
    HorizontalDivider()
        }




