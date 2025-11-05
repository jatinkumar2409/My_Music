package com.example.mymusic


import androidx.room.Room
import com.example.mymusic.Roomdb.MyRepository
import com.example.mymusic.Roomdb.myDatabase
import com.example.mymusic.Screens.FavoriteViewmodel
import com.example.mymusic.Screens.PlaylistsViewModel
import com.example.mymusic.Screens.WidgetViewModel
import com.example.mymusic.data.PreferenceDatastore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dbmodule = module {
    single {
        Room.databaseBuilder(get() , myDatabase::class.java , "mydb")
            .fallbackToDestructiveMigration()
            .build()
    }
    single {
        get<myDatabase>().getDao()
    }
    single {
        MyRepository(get())
    }
  viewModel {
      FavoriteViewmodel(get())
  }
    viewModel {
        PlaylistsViewModel(get())
    }
    single {
        PreferenceDatastore(get())
    }
    viewModel {
        WidgetViewModel(get<PreferenceDatastore>() , get<MyRepository>())
    }
}
