package com.example.ucp2pam_0221.repositori

import android.content.Context
import com.example.ucp2pam_0221.apiservice.AuthInterceptor
import com.example.ucp2pam_0221.apiservice.DynamicBaseUrlInterceptor
import com.example.ucp2pam_0221.apiservice.TernakApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val authRepository: AuthRepository
    val hewanRepository: HewanRepository
}

class DefaultContainerApp(context: Context) : ContainerApp {
    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(DynamicBaseUrlInterceptor(sessionManager))
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(sessionManager.defaultBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val apiService: TernakApiService by lazy {
        retrofit.create(TernakApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(apiService, sessionManager)
    }

    override val hewanRepository: HewanRepository by lazy {
        NetworkHewanRepository(apiService)
    }
}
