package com.example.newsapplication.data.remote.interceptor

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor

class ApiKeyInterceptor(
    private val apiKey: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val key = apiKey.trim()
        if (key.isBlank()) {
            Log.e(TAG, "NEWS_API_KEY is empty. Add it to local.properties and rebuild the app.")
        }
        val original = chain.request()
        val url = original.url.newBuilder()
            .removeAllQueryParameters(QUERY_PARAM)
            .addQueryParameter(QUERY_PARAM, key)
            .build()
        return chain.proceed(original.newBuilder().url(url).build())
    }

    private companion object {
        const val TAG = "NewsApi"
        const val QUERY_PARAM = "apiKey"
    }
}

class UserAgentInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header(HEADER_USER_AGENT, BROWSER_USER_AGENT)
            .build()
        return chain.proceed(request)
    }

    private companion object {
        const val HEADER_USER_AGENT = "User-Agent"
        const val BROWSER_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
    }
}

class NewsApiLoggingInterceptor(
    enabled: Boolean
) : Interceptor {
    private val delegate = HttpLoggingInterceptor { message ->
        Log.d(TAG, redactSecrets(message))
    }.apply {
        level = if (enabled) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        redactHeader(HEADER_AUTHORIZATION)
        redactHeader(HEADER_API_KEY)
    }

    override fun intercept(chain: Interceptor.Chain): Response = delegate.intercept(chain)

    private companion object {
        const val TAG = "NewsApi"
        const val HEADER_AUTHORIZATION = "Authorization"
        const val HEADER_API_KEY = "X-Api-Key"
        val API_KEY_QUERY = Regex("apiKey=[^&\\s]+")

        fun redactSecrets(message: String): String = API_KEY_QUERY.replace(message, "apiKey=***")
    }
}
