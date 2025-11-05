package com.example.mymusic

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.mymusic.Screens.AddScreen
import com.example.mymusic.Screens.AddScreenComp
import com.example.mymusic.Screens.ArtistScreen
import com.example.mymusic.Screens.FavoriteScreen
import com.example.mymusic.Screens.FavoriteViewmodel
import com.example.mymusic.Screens.HomeScreen
import com.example.mymusic.Screens.PlayerScreen
import com.example.mymusic.Screens.PlaylistsViewModel
import com.example.mymusic.Screens.SongsScreen
import com.example.mymusic.Screens.WidgetViewModel
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.PreferenceDatastore
import com.example.mymusic.ui.theme.MyMusicTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
  val context = LocalContext.current
            val favoriteViewmodel by viewModel<FavoriteViewmodel>()
            val playlistViewmodel by viewModel<PlaylistsViewModel>()
             val preViewModel by viewModel<WidgetViewModel>()
            MyMusicTheme {
                val preference by lazy {
                    PreferenceDatastore(this)
                }
                var granted by rememberSaveable {
                    mutableStateOf<Boolean?>(null)
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = {
                       granted = it
                    }
                )
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    val navController = rememberNavController()
                    NavHost(navController = navController , startDestination = HomeScreen){
                        composable<SongsScreen> {
                    val musicList = MusicData.musicList.collectAsStateWithLifecycle().value
                            SongsScreen(musicList, context, preViewModel)
                        }
                        composable<HomeScreen>{
                        permissionLauncher.launch(
                           if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                               Manifest.permission.READ_MEDIA_AUDIO
                           }
                           else {
                               Manifest.permission.READ_EXTERNAL_STORAGE
                           }
                       )
                            HomeScreen(granted , navController , favoriteViewmodel , playlistViewmodel , preViewModel)
                        }
                        composable<PlayerScreen>{
                            PlayerScreen(navController , favoriteViewmodel , preference)
                        }
                        composable<ArtistScreen> {
                            val musicList = MusicData.musicList.collectAsStateWithLifecycle().value
                            ArtistScreen(musicList , navController , preViewModel)
                        }
                        composable<FavoriteScreen>{
                            FavoriteScreen(favoriteViewmodel ,navController , preViewModel)
                        }
                        composable<AddScreen> {
                            val args = it.toRoute<AddScreen>()
                            AddScreenComp(args.isSongs , playlistViewmodel , navController , args.playlistName )
                        }
                    }
                }
            }
        }
    }
}

