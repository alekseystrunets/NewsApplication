package com.example.newsapplication.data.remote.interceptor

import com.google.common.truth.Truth.assertThat
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ApiKeyInterceptorTest {

    @Nested
    inner class RequestRewriting {
        @Test
        fun addsApiKeyQueryParam() {
            val server = MockWebServer()
            server.enqueue(MockResponse().setBody(EMPTY_BODY))
            server.start()
            val client = OkHttpClient.Builder()
                .addInterceptor(ApiKeyInterceptor(API_KEY))
                .build()
            val request = Request.Builder()
                .url(server.url(PATH_WITH_OLD_KEY))
                .build()
            client.newCall(request).execute()
            val recorded = server.takeRequest()
            assertThat(recorded.requestUrl?.queryParameter(QUERY_PARAM)).isEqualTo(API_KEY)
            server.shutdown()
        }
    }

    private companion object {
        const val API_KEY = "secret-key"
        const val QUERY_PARAM = "apiKey"
        const val PATH_WITH_OLD_KEY = "/everything?apiKey=old"
        const val EMPTY_BODY = "{}"
    }
}
