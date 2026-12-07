package com.example.newsapplication.core.identity

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ArticleIdTest {

    @Nested
    inner class Stability {
        @Test
        fun fromUrl_isStable() {
            val first = ArticleId.fromUrl(URL_NEWS)
            val second = ArticleId.fromUrl(URL_NEWS)
            assertThat(first).isEqualTo(second)
            assertThat(first).hasLength(ID_LENGTH)
        }

        @Test
        fun fromUrl_differsForDifferentUrls() {
            val apple = ArticleId.fromUrl(URL_APPLE)
            val tesla = ArticleId.fromUrl(URL_TESLA)
            assertThat(apple).isNotEqualTo(tesla)
        }
    }

    private companion object {
        const val URL_NEWS = "https://example.com/news/1"
        const val URL_APPLE = "https://example.com/apple"
        const val URL_TESLA = "https://example.com/tesla"
        const val ID_LENGTH = 32
    }
}
