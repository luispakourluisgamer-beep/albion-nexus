package com.example.data.remote

import com.example.domain.model.AlbionServer
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class AlbionNetworkClient {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(18, TimeUnit.SECONDS)
    .writeTimeout(12, TimeUnit.SECONDS)
    .addInterceptor { chain ->
      val request = chain.request().newBuilder()
        .header("Accept", "application/json")
        .header("User-Agent", "AlbionNexusAndroid/1.0")
        .build()
      chain.proceed(request)
    }
    .addInterceptor(
      HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
      }
    )
    .build()

  private val apiCache = ConcurrentHashMap<AlbionServer, AlbionDataApi>()

  fun apiFor(server: AlbionServer): AlbionDataApi =
    apiCache.getOrPut(server) {
      Retrofit.Builder()
        .baseUrl(server.baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AlbionDataApi::class.java)
    }
}
