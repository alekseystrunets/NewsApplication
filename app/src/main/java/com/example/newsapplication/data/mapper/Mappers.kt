package com.example.newsapplication.data.mapper

import com.example.newsapplication.core.datetime.ArticleDateFormatter
import com.example.newsapplication.core.identity.ArticleId
import com.example.newsapplication.data.local.db.entity.ArticleEntity
import com.example.newsapplication.data.local.db.entity.UserEntity
import com.example.newsapplication.data.remote.dto.ArticleDto
import com.example.newsapplication.domain.model.Article
import com.example.newsapplication.domain.model.User

class ArticleMapper(
    private val dateFormatter: ArticleDateFormatter
) {
    fun dtoToDomain(dto: ArticleDto): Article? {
        val url = dto.url?.trim().orEmpty()
        val title = dto.title?.trim().orEmpty()
        if (url.isBlank() || title.isBlank() || title == REMOVED) return null
        return Article(
            id = ArticleId.fromUrl(url),
            title = title,
            author = dto.author.orEmpty().trim(),
            publishedAt = dto.publishedAt.orEmpty(),
            displayDate = dateFormatter.format(dto.publishedAt),
            imageUrl = normalizeImageUrl(dto.urlToImage),
            description = dto.description.orEmpty(),
            content = dto.content.orEmpty(),
            source = dto.source?.name.orEmpty().trim(),
            url = url
        )
    }

    fun entityToDomain(entity: ArticleEntity): Article = Article(
        id = entity.id,
        title = entity.title,
        author = entity.author,
        publishedAt = entity.publishedAt,
        displayDate = entity.displayDate,
        imageUrl = entity.imageUrl,
        description = entity.description,
        content = entity.content,
        source = entity.source,
        url = entity.url
    )

    fun domainToEntity(article: Article): ArticleEntity = ArticleEntity(
        id = article.id,
        title = article.title,
        author = article.author,
        publishedAt = article.publishedAt,
        displayDate = article.displayDate,
        imageUrl = article.imageUrl,
        description = article.description,
        content = article.content,
        source = article.source,
        url = article.url
    )

    private fun normalizeImageUrl(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isBlank()) return null
        return when {
            value.startsWith(HTTPS_PREFIX) -> value
            value.startsWith(PROTOCOL_RELATIVE_PREFIX) -> "$HTTPS_PREFIX${value.drop(PROTOCOL_RELATIVE_PREFIX.length)}"
            value.startsWith(HTTP_PREFIX) -> "$HTTPS_PREFIX${value.removePrefix(HTTP_PREFIX)}"
            else -> null
        }
    }

    private companion object {
        const val REMOVED = "[Removed]"
        const val HTTPS_PREFIX = "https://"
        const val HTTP_PREFIX = "http://"
        const val PROTOCOL_RELATIVE_PREFIX = "//"
    }
}

fun UserEntity.toDomain(): User = User(id = id, login = login, email = email)
