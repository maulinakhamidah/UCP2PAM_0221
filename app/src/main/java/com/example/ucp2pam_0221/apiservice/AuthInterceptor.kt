package com.example.ucp2pam_0221.apiservice

import com.example.ucp2pam_0221.repositori.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        val isAuthRoute = path.endsWith("/auth/login") || path.endsWith("/auth/register")
        val token = sessionManager.getToken()

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (!isAuthRoute && !token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}

class DynamicBaseUrlInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = sessionManager.getBaseUrl().toHttpUrlOrNull()
        if (configuredBase != null) {
            val newUrl = original.url.newBuilder()
                .scheme(configuredBase.scheme)
                .host(configuredBase.host)
                .port(configuredBase.port)
                .build()
            return chain.proceed(original.newBuilder().url(newUrl).build())
        }
        return chain.proceed(original)
    }
}
