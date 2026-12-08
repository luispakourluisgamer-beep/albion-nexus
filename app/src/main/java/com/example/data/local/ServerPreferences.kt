package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AlbionServer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "albion_nexus_prefs")

class ServerPreferences(private val context: Context) {
  private object Keys {
    val SELECTED_SERVER = stringPreferencesKey("selected_server")
    val IS_PREMIUM = booleanPreferencesKey("is_premium")
    val HIDE_STALE = booleanPreferencesKey("hide_stale_opportunities")
  }

  val selectedServer: Flow<AlbionServer> = context.dataStore.data.map { prefs ->
    AlbionServer.fromId(prefs[Keys.SELECTED_SERVER])
  }

  val isPremium: Flow<Boolean> = context.dataStore.data.map { prefs ->
    prefs[Keys.IS_PREMIUM] ?: true
  }

  val hideStaleOpportunities: Flow<Boolean> = context.dataStore.data.map { prefs ->
    prefs[Keys.HIDE_STALE] ?: true
  }

  suspend fun setServer(server: AlbionServer) {
    context.dataStore.edit { prefs ->
      prefs[Keys.SELECTED_SERVER] = server.id
    }
  }

  suspend fun setPremium(isPremium: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.IS_PREMIUM] = isPremium
    }
  }

  suspend fun setHideStaleOpportunities(hideStale: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.HIDE_STALE] = hideStale
    }
  }
}
