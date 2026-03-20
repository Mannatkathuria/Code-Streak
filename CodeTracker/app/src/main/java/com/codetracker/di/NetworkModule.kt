package com.codetracker.di

import com.codetracker.data.api.CodeforcesApi
import com.codetracker.data.api.LeetCodeApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    @Named("codeforces")
    fun provideCodeforcesRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://codeforces.com/api/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    @Named("leetcode")
    fun provideLeetCodeRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://leetcode.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideCodeforcesApi(@Named("codeforces") retrofit: Retrofit): CodeforcesApi =
        retrofit.create(CodeforcesApi::class.java)

    @Provides
    @Singleton
    fun provideLeetCodeApi(@Named("leetcode") retrofit: Retrofit): LeetCodeApi =
        retrofit.create(LeetCodeApi::class.java)
}
