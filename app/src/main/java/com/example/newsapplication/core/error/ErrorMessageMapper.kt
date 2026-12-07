package com.example.newsapplication.core.error

import com.example.newsapplication.R
import java.io.IOException

object ErrorMessageMapper {
    fun from(throwable: Throwable): Int = when (throwable) {
        is IOException -> R.string.error_no_internet
        else -> R.string.error_generic
    }

    val INVALID_CREDENTIALS = R.string.error_invalid_credentials
    val USERNAME_TAKEN = R.string.error_username_taken
    val EMAIL_TAKEN = R.string.error_email_taken
    val NOT_SIGNED_IN = R.string.error_not_signed_in
    val ARTICLE_NOT_FOUND = R.string.error_article_not_found
    val NEWS_UNAVAILABLE = R.string.error_news_unavailable
}
