package com.example.mymusic.Service

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentUris
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.mymusic.Actions.Actions

import com.example.mymusic.R
import com.example.mymusic.Reciver.MusicReceiver
import com.example.mymusic.Roomdb.MusicEntity
import com.example.mymusic.Roomdb.MyRepository
import com.example.mymusic.Roomdb.RoomRepo
import com.example.mymusic.Music
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.PreferenceDatastore
import com.example.mymusic.utility.Utility
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import org.koin.core.component.KoinComponent

class MusicService: Service() , KoinComponent {
    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

  lateinit var player: Player
  lateinit var musicData: List<Music>
  lateinit var callback: MediaCallback
  lateinit var mediaSession : MediaSessionCompat
  lateinit var scope : CoroutineScope
  lateinit var preference : PreferenceDatastore
    val repository by inject<MyRepository>()
    val roomRepo = RoomRepo(repository)

    override fun onCreate() {
        super.onCreate()
        musicData = MusicData.musicFiles.value
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        player = ExoPlayer.Builder(this).setAudioAttributes(audioAttributes , true ).build()
        player.prepare()

        mediaSession = MediaSessionCompat(this , "mymedia")
        callback = MediaCallback(player ,mediaSession ,applicationContext)
        mediaSession.setCallback(callback.mediaCallback)
        mediaSession.isActive = true
        MusicData.player = player
        scope = CoroutineScope(Dispatchers.Default)
        preference = PreferenceDatastore(applicationContext)
        var justseek = false
     player.addListener(object : Player.Listener{
         override fun onPlaybackStateChanged(playbackState: Int) {
             if (playbackState == Player.STATE_ENDED){
               when(MusicData.setting.value){
                   0 -> {
                       player.seekTo(0)
                       scope.launch {
                           preference.saveDuration(0)
                       }
                       MusicData.currentDuration.value = 0L
                       Intent(applicationContext, MusicService::class.java).also {
                           it.data = MusicData.currentPlaying.value?.uri
                           it.action = if (MusicData.isPlaying.value) Actions.PLAY.toString() else Actions.PAUSE.toString()
                           startService(it)
                       }
                   }
                   1 -> {
                       val index = MusicData.musicFiles.value.indexOf(MusicData.currentPlaying.value)
                       if (index < MusicData.musicFiles.value.size -1){
                           player.seekTo(0)
                           MusicData.currentDuration.value = 0L
                           MusicData.currentPlaying.value = MusicData.musicFiles.value[index + 1]
                           scope.launch {
                               preference.saveDuration(0)
//
                           }
                           Intent(applicationContext, MusicService::class.java).also {
                               it.data = MusicData.currentPlaying.value?.uri
                               it.action = if (MusicData.isPlaying.value) Actions.PLAY.toString() else Actions.PAUSE.toString()
                               startService(it)
                           }
                       }
                   }
                   2 -> {
                       val list = MusicData.musicFiles.value
                      val new = list.random()
                       MusicData.currentPlaying.value = new
                       MusicData.currentDuration.value = 0L
                       player.seekTo(0)
                       scope.launch {
                           preference.saveDuration(0)
                       }
                       Intent(applicationContext, MusicService::class.java).also {
                           it.data = MusicData.currentPlaying.value?.uri
                           it.action = if (MusicData.isPlaying.value) Actions.PLAY.toString() else Actions.PAUSE.toString()
                           startService(it)
                       }

                   }
               }
             }
         }
     }
     )

    }

    @SuppressLint("SuspiciousIndentation")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
            when (intent?.action) {
                Actions.PLAY.toString() -> {
                    scope.launch {
                        MusicData.isPlaying.value = true
                        MusicData.musicDuration()
                        val cp = musicData.find {
                            it.uri == intent.data
                        }
                        MusicData.currentPlaying.value = cp

                          preference.saveDuration(MusicData.currentDuration.value)
//                          preference.saveSetting(MusicData.setting.value)
                        withContext(Dispatchers.Main){
                            player.setMediaItem(MediaItem.fromUri(intent.data!!))
                            player.play()
                            player.seekTo(MusicData.currentDuration.value)
                        }
                        startNotification(
                            title = cp?.title ?: "Unknown",
                            artist = cp?.artist ?: "Unknown Artist",
                            duration = cp?.duration ?: 0L,
                            currentDuration = MusicData.currentDuration.value,
                            albumId = cp?.albumId ?: 0,
                            isPlaying = true
                        )
                    }
                }

                Actions.PAUSE.toString() -> {

                    MusicData.isPlaying.value = false
                    val cp = musicData.find {
                        it.uri == intent?.data!!
                    }
                    player.seekTo(MusicData.currentDuration.value)
                    player.pause()
                    startNotification(
                        title = cp?.title ?: "Unknown",
                        artist = cp?.artist ?: "Unknown Artist",
                        duration = cp?.duration ?: 0L,
                        currentDuration = MusicData.currentDuration.value,
                        albumId = cp?.albumId ?: 0L,
                        isPlaying = false
                    )
                }
                Actions.STOP.toString() -> {
                    scope.launch(Dispatchers.IO){
                        MusicData.currentPlaying.value?.apply {
                            roomRepo.addMusic(MusicEntity(id , albumId , title , artist ,duration, uri.toString()))
                        }
                        withContext(Dispatchers.Default) {
                            stopForeground(STOP_FOREGROUND_REMOVE)
                            stopSelf()
                        }
                    }
                }

                Actions.NEXT.toString() -> {
                    scope.launch {
                        val cp = musicData.find {
                            it.uri == intent.data
                        }
                        MusicData.currentPlaying.value = cp
                        MusicData.currentDuration.value = 0L
                        preference.saveDuration(MusicData.currentDuration.value)
                        withContext(Dispatchers.Main){
                            player.setMediaItem(MediaItem.fromUri(intent.data!!))
                            player.play()
                        }

                        MusicData.isPlaying.value = true
                        startNotification(
                            title = cp?.title ?: "Unknown",
                            artist = cp?.artist ?: "Unknown Artist",
                            duration = cp?.duration ?: 0L,
                            currentDuration = MusicData.currentDuration.value,
                            albumId = cp?.albumId ?: 0L,
                            isPlaying = true
                        )
                    }
                }
                Actions.PREV.toString() -> {
                    scope.launch {
                        if (MusicData.currentDuration.value > 5000) {
                            val mp = MusicData.currentPlaying.value
                            MusicData.currentDuration.value = 0L
                            preference.saveDuration(MusicData.currentDuration.value)
                            withContext(Dispatchers.Main) {
                                player.play()
                                player.seekTo(MusicData.currentDuration.value)
                            }
                            startNotification(
                                title = mp?.title ?: "Unknown title",
                                artist = mp?.artist ?: "Unknown Artist",
                                duration = mp?.duration ?: 0L,
                                currentDuration = MusicData.currentDuration.value,
                                albumId = mp?.albumId ?: 0L,
                                isPlaying = true
                            )

                        } else {
                            val cp = musicData.find {
                                it.uri == intent.data
                            }
                            MusicData.currentPlaying.value = cp
                            MusicData.currentDuration.value = 0L
                            withContext(Dispatchers.Main){
                                player.setMediaItem(MediaItem.fromUri(intent.data!!))
                                player.play()
                            }
                            MusicData.isPlaying.value = true
                            startNotification(
                                title = cp?.title ?: "Unknown",
                                artist = cp?.artist ?: "Unknown Artist",
                                duration = cp?.duration ?: 0L,
                                currentDuration = MusicData.currentDuration.value,
                                albumId = cp?.albumId ?: 0L,
                                isPlaying = true
                            )
                        }
                    }
                }
            }

        return START_STICKY
        }


    override fun onDestroy() {
        super.onDestroy()
        player.release()

    }
        fun startNotification( title : String ,  artist : String , duration : Long , currentDuration : Long , albumId : Long , isPlaying : Boolean){

     val notificationManager = applicationContext.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            val playbackState = PlaybackStateCompat.Builder().setActions(
                PlaybackStateCompat.ACTION_PLAY or
                        PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_SEEK_TO or
                        PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                        PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
            ).setState(  if (isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED ,
                currentDuration , if (MusicData.isPlaying.value) 1.0f else 0.0f)
                .build()

            mediaSession.setPlaybackState(playbackState)
            fun getBitmap() : Bitmap? {
                var a : Bitmap? = null
              try {
                    contentResolver.openInputStream(
                        ContentUris.withAppendedId(
                            Uri.parse("content://media/external/audio/albumart"),
                            albumId
                        )
                    )?.use {
                      a =   BitmapFactory.decodeStream(it)
                    }
                } catch (e: Exception) {
                }
                return a
            }


            val metaData = MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, artist)
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION , duration)
                .putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART , getBitmap())
                .build()
            mediaSession.setMetadata(metaData)
            val pauseIntent = PendingIntent.getBroadcast(applicationContext , 10 , Intent(this , MusicReceiver::class.java).apply {
                action = Actions.PAUSE.toString()
            } ,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            val playIntent = PendingIntent.getBroadcast(applicationContext , 11 , Intent(this , MusicReceiver::class.java).apply {
                action = Actions.PLAY.toString()
            } ,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            val prevIntent = PendingIntent.getBroadcast(applicationContext , 12 , Intent(this , MusicReceiver::class.java).apply {
                action = Actions.PREV.toString()
            } ,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            val nextIntent = PendingIntent.getBroadcast(applicationContext  , 13 , Intent(this , MusicReceiver::class.java).apply {
                action = Actions.NEXT.toString()
            } ,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)

            val stopIntent = PendingIntent.getBroadcast(applicationContext ,14 , Intent(this ,
                MusicReceiver::class.java).apply {
                    action = Actions.STOP.toString()
            } ,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            val notification = NotificationCompat.Builder(applicationContext , Utility.channelId)
                .setSmallIcon(R.drawable.music_note_24px)
                .setContentTitle(title)
                .setContentText(artist)
                .addAction(if (isPlaying) R.drawable.skip_previous_24px else R.drawable.close_24px , "prev" , if (isPlaying) prevIntent else stopIntent)
                .addAction(if (isPlaying) R.drawable.pause_24px else R.drawable.play_arrow_24px , "playorpause" , if (isPlaying) pauseIntent else playIntent)
                .addAction(R.drawable.skip_next_24px , "prev" , nextIntent)
                .setStyle(androidx.media.app.NotificationCompat.MediaStyle().setMediaSession(mediaSession.sessionToken) .setShowActionsInCompactView(0,1,2))
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
//
                startForeground(2 , notification)

        }
    }






