package com.example.newsapplication.data.mapper

import com.example.newsapplication.core.datetime.ArticleDateFormatter
import com.example.newsapplication.core.identity.ArticleId
import com.example.newsapplication.data.remote.dto.ArticleDto
import com.example.newsapplication.data.remote.dto.SourceDto
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.Locale

class ArticleMapperTest {

    private val mapper = ArticleMapper(ArticleDateFormatter(Locale.US))

    @Nested
    inner class Mapping {
        @Test
        fun mapsValidArticle() {
            val domain = mapper.dtoToDomain(
                ArticleDto(
                    source = SourceDto(SOURCE_ID, SOURCE_NAME),
                    author = AUTHOR,
                    title = TITLE_BREAKING,
                    description = DESCRIPTION,
                    url = URL,
                    urlToImage = IMAGE_URL,
                    publishedAt = PUBLISHED_AT,
                    content = CONTENT
                )
            )
            assertThat(domain).isNotNull()
            assertThat(domain!!.id).isEqualTo(ArticleId.fromUrl(URL))
            assertThat(domain.title).isEqualTo(TITLE_BREAKING)
            assertThat(domain.author).isEqualTo(AUTHOR)
            assertThat(domain.source).isEqualTo(SOURCE_NAME)
            assertThat(domain.displayDate).isEqualTo(DISPLAY_DATE)
        }

        @Test
        fun fillsDefaultsAndIgnoresNonHttpImages() {
            val domain = mapper.dtoToDomain(
                ArticleDto(
                    source = null,
                    author = BLANK,
                    title = TITLE,
                    description = null,
                    url = URL,
                    urlToImage = NON_HTTP_IMAGE,
                    publishedAt = null,
                    content = null
                )
            )
            assertThat(domain!!.author).isEmpty()
            assertThat(domain.source).isEmpty()
            assertThat(domain.imageUrl).isNull()
        }

        @Test
        fun upgradesHttpAndProtocolRelativeImageUrls() {
            val http = mapper.dtoToDomain(dtoWithImage(HTTP_IMAGE_URL))
            val relative = mapper.dtoToDomain(dtoWithImage(PROTOCOL_RELATIVE_IMAGE_URL))
            assertThat(http!!.imageUrl).isEqualTo(IMAGE_URL)
            assertThat(relative!!.imageUrl).isEqualTo(IMAGE_URL)
        }
    }

    private fun dtoWithImage(imageUrl: String) = ArticleDto(
        source = null,
        author = AUTHOR,
        title = TITLE,
        description = DESCRIPTION,
        url = URL,
        urlToImage = imageUrl,
        publishedAt = PUBLISHED_AT,
        content = CONTENT
    )

    @Nested
    inner class Filtering {
        @Test
        fun dropsRemovedArticles() {
            val domain = mapper.dtoToDomain(
                ArticleDto(
                    source = null,
                    author = null,
                    title = REMOVED_TITLE,
                    description = null,
                    url = URL,
                    urlToImage = null,
                    publishedAt = null,
                    content = null
                )
            )
            assertThat(domain).isNull()
        }

        @Test
        fun dropsBlankUrl() {
            val domain = mapper.dtoToDomain(
                ArticleDto(
                    source = null,
                    author = null,
                    title = TITLE,
                    description = null,
                    url = BLANK,
                    urlToImage = NON_HTTP_IMAGE,
                    publishedAt = null,
                    content = null
                )
            )
            assertThat(domain).isNull()
        }
    }

    private companion object {
        const val SOURCE_ID = "cnn"
        const val SOURCE_NAME = "CNN"
        const val AUTHOR = "Jane"
        const val TITLE = "Title"
        const val TITLE_BREAKING = "Breaking"
        const val DESCRIPTION = "Desc"
        const val URL = "https://cnn.com/a"
        const val IMAGE_URL = "https://cnn.com/img.png"
        const val HTTP_IMAGE_URL = "http://cnn.com/img.png"
        const val PROTOCOL_RELATIVE_IMAGE_URL = "//cnn.com/img.png"
        const val PUBLISHED_AT = "2024-01-15T10:00:00Z"
        const val DISPLAY_DATE = "Jan 15, 2024"
        const val CONTENT = "Body"
        const val REMOVED_TITLE = "[Removed]"
        const val NON_HTTP_IMAGE = "ftp://bad"
        const val BLANK = "  "
    }
}
