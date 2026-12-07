package com.example.newsapplication.core.identity

import java.security.MessageDigest

object ArticleId {
    fun fromUrl(url: String): String {
        val digest = MessageDigest
            .getInstance(ALGORITHM)
            .digest(
                url.toByteArray(
                    Charsets.UTF_8
                )
            )
        return digest.joinToString("") {
            HEX_FORMAT.format(
                it
            )
        }.take(
            ID_LENGTH
        )
    }

    private const val ALGORITHM = "SHA-256"
    private const val HEX_FORMAT = "%02x"
    private const val ID_LENGTH = 32
}
