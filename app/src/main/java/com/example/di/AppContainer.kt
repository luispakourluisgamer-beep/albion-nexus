package com.example.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AlbionDatabase
import com.example.data.local.ServerPreferences
import com.example.data.remote.AlbionNetworkClient
import com.example.data.repository.AlbionRepository
import com.example.ui.state.CalculatorsViewModel
import com.example.ui.state.CatalogFavoritesViewModel
import com.example.ui.state.MarketViewModel
import com.example.ui.state.OpportunitiesViewModel

class AppContainer(context: Context) {
  private val appContext = context.applicationContext
  private val database by lazy { AlbionDatabase.getInstance(appContext) }
  private val preferences by lazy { ServerPreferences(appContext) }
  private val networkClient by lazy { AlbionNetworkClient() }

  val repository: AlbionRepository by lazy {
    AlbionRepository(
      networkClient = networkClient,
      favoriteDao = database.favoriteDao(),
      marketCacheDao = database.marketCacheDao(),
      preferences = preferences,
    )
  }

  val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return when {
        modelClass.isAssignableFrom(MarketViewModel::class.java) ->
          MarketViewModel(repository) as T
        modelClass.isAssignableFrom(OpportunitiesViewModel::class.java) ->
          OpportunitiesViewModel(repository) as T
        modelClass.isAssignableFrom(CalculatorsViewModel::class.java) ->
          CalculatorsViewModel(repository) as T
        modelClass.isAssignableFrom(CatalogFavoritesViewModel::class.java) ->
          CatalogFavoritesViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
      }
    }
  }
}
