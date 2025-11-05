package com.example.mymusic.data

import android.content.Context
import android.util.Log
import androidx.compose.material3.DatePicker
import androidx.compose.runtime.clearCompositionErrors
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey

import androidx.datastore.preferences.preferencesDataStore
import com.example.mymusic.Music
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
private val Context.datastore by preferencesDataStore("my data")
class PreferenceDatastore(val context : Context) {
   suspend fun saveDuration(id : Long){
        context.datastore.edit {
            it[longPreferencesKey("duration")] = id
        }
    }
    suspend fun saveSetting(setting : Int){
        Log.d("tag" , "save setting called and value saved ${getData().setting}")
        context.datastore.edit {
            it[intPreferencesKey("setting")] = setting
        }
    }
   suspend fun getData() : Data{
       val pref = context.datastore.data.first()

        return  Data(
                duration = pref[longPreferencesKey("duration")] ?: 0,
                setting = pref[intPreferencesKey("setting")] ?: 0
            )
        }

    }

data class Data( val duration : Long = 0L , val setting: Int?)