package com.example.mymusic

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.mymusic.data.MusicData
import com.example.mymusic.data.PreferenceDatastore
import com.example.mymusic.utility.Utility
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(Utility.channelId , "MediaNotification" , NotificationManager.IMPORTANCE_LOW)
           notificationManager.createNotificationChannel(channel)
        }
        startKoin {
            androidContext(this@App)
            modules(dbmodule)
        }
    }
}