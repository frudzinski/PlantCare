package com.example.plantcare.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor(
    private val apiKey: String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val urlWithKey = original.url.newBuilder()
            .addQueryParameter("key", apiKey)
            .build()
        val request = original.newBuilder()
            .url(urlWithKey)
            .build()
        return chain.proceed(request)
    }
}