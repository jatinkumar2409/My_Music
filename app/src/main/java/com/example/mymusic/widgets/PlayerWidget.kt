package com.example.mymusic.widgets

import android.content.ContentUris
import android.net.Uri
import android.util.Log

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOn
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.mymusic.R
import com.example.mymusic.Screens.PlayerScreen
import com.example.mymusic.Screens.WidgetViewModel
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.PreferenceDatastore
import com.example.mymusic.utility.Utility
import kotlinx.coroutines.launch


@Composable
fun BottomPlayer(
    progressState : MutableState<Float>,
    music: Music = Music(1223 , 12121 , "My music" , "Jatin Kumar" , 20000 , Uri.parse("")),
    navController: NavController,
    prefViewModel: WidgetViewModel,
    onPlayClicked : () -> Unit = {},
    onPrevClicked : () -> Unit = {},
    onNextClicked : () -> Unit = {}
                 ) {

   val setting by prefViewModel.setting.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val isPlaying = MusicData.isPlaying.collectAsStateWithLifecycle().value
    val insets = WindowInsets.navigationBars.asPaddingValues()


    Column(modifier = Modifier.fillMaxWidth().height(64.dp + insets.calculateBottomPadding()).clickable{
        navController.navigate(PlayerScreen)
    }
        .padding(bottom = insets.calculateBottomPadding())) {
        LinearProgressIndicator(
            modifier = Modifier.height(2.dp).fillMaxWidth().background(Utility.themeColor),
            progress = {
                progressState.value
            } ,
            color = Utility.themeColor
        )
        Row(
            modifier = Modifier.fillMaxSize() ,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"),
                    music.albumId
                ),
                modifier = Modifier.size(72.dp)
                    .padding(horizontal = 12.dp),
                error = painterResource(R.drawable.music_note_24px),
                contentDescription = "Song image"
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(0.2f)
            ){
                Text(
                    text = music.title,
                    fontWeight = FontWeight.SemiBold ,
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

            Spacer(modifier = Modifier.width(12.dp))
            IconButton(
                onClick = {
                    onPrevClicked()
                },
                modifier = Modifier.padding(horizontal = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "playprev"
                )
            }
            IconButton(
                onClick = {
                    onPlayClicked()
                },
                modifier = Modifier.padding(horizontal = 3.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "play"
                )
            }
            IconButton(
                onClick = {
                    onNextClicked()
                },
                modifier = Modifier.padding(horizontal = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "playnext"
                )
            }
            IconButton(onClick = {
                val new = (setting+1) % 3
                scope.launch {
                    prefViewModel.onSettingClicked()
                    MusicData.setting.value = new
                }
            }) {
                Icon(imageVector = when(setting) {
                    0 -> {
                        Icons.Default.RepeatOne
                    }

                    1 -> {
                        Icons.Default.Repeat
                    }

                    2 -> {
                        Icons.Default.Shuffle
                    }

                    else -> {
                        Icons.Default.RepeatOne
                    } }, contentDescription = "Setting")
            }
        }

    }
}