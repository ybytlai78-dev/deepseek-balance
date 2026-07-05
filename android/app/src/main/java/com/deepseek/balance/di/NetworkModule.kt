package com.deepseek.balance.di



import com.deepseek.balance.data.api.DeepSeekApi

import com.squareup.moshi.Moshi

import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

import dagger.Module

import dagger.Provides

import dagger.hilt.InstallIn

import dagger.hilt.components.SingletonComponent

import kotlinx.serialization.json.Json

import okhttp3.OkHttpClient

import okhttp3.logging.HttpLoggingInterceptor

import retrofit2.Retrofit

import retrofit2.converter.moshi.MoshiConverterFactory

import java.util.concurrent.TimeUnit

import javax.inject.Named

import javax.inject.Singleton



/**

 * 网络与 API 依赖注入模块

 */

@Module

@InstallIn(SingletonComponent::class)

object NetworkModule {

  private const val BASE_URL = "https://api.deepseek.com/"



  /**

   * 提供 Moshi 实例

   */

  @Provides

  @Singleton

  fun provideMoshi(): Moshi = Moshi.Builder()

    .add(KotlinJsonAdapterFactory())

    .build()



  /**

   * 提供 kotlinx.serialization Json

   */

  @Provides

  @Singleton

  fun provideJson(): Json = Json {

    ignoreUnknownKeys = true

    encodeDefaults = true

    isLenient = true

  }



  /**

   * 提供 OkHttpClient（余额查询）

   */

  @Provides

  @Singleton

  fun provideOkHttpClient(): OkHttpClient {

    val logging = HttpLoggingInterceptor().apply {

      level = HttpLoggingInterceptor.Level.BASIC

    }

    return OkHttpClient.Builder()

      .connectTimeout(30, TimeUnit.SECONDS)

      .readTimeout(30, TimeUnit.SECONDS)

      .addInterceptor(logging)

      .build()

  }



  /**

   * 提供 OkHttpClient（聊天，较长超时）

   */

  @Provides

  @Singleton

  @Named("chat")

  fun provideChatOkHttpClient(): OkHttpClient {

    val logging = HttpLoggingInterceptor().apply {

      level = HttpLoggingInterceptor.Level.BASIC

    }

    return OkHttpClient.Builder()

      .connectTimeout(30, TimeUnit.SECONDS)

      .readTimeout(120, TimeUnit.SECONDS)

      .writeTimeout(60, TimeUnit.SECONDS)

      .addInterceptor(logging)

      .build()

  }



  /**

   * 提供 Retrofit 实例

   */

  @Provides

  @Singleton

  fun provideRetrofit(moshi: Moshi, client: OkHttpClient): Retrofit = Retrofit.Builder()

    .baseUrl(BASE_URL)

    .client(client)

    .addConverterFactory(MoshiConverterFactory.create(moshi))

    .build()



  /**

   * 提供 DeepSeek API

   */

  @Provides

  @Singleton

  fun provideDeepSeekApi(retrofit: Retrofit): DeepSeekApi =

    retrofit.create(DeepSeekApi::class.java)

}

