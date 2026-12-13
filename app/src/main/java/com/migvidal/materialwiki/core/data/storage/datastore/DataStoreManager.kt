package com.migvidal.materialwiki.core.data.storage.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreManager @Inject constructor(private val context: Context) {
    private val latestDateKey = stringPreferencesKey("latest_date")

    val latestSavedDate = context.dataStore.data.map { preferences ->
        val dateString = preferences[latestDateKey]
        dateString?.let { LocalDate.parse(it) }
    }

    suspend fun updateDate(date: LocalDate) {
        context.dataStore.edit {
            it[latestDateKey] = date.toString()
        }
    }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferences")
