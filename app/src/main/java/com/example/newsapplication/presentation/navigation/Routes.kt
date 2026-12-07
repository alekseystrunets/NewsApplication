package com.example.newsapplication.presentation.navigation

object Routes {
    private const val LOGIN_PATH = "login"
    private const val REGISTER_PATH = "register"
    private const val NEWS_PATH = "news"
    private const val BOOKMARKS_PATH = "bookmarks"
    private const val PROFILE_PATH = "profile"
    private const val ARTICLE_PREFIX = "article/"
    private const val ARTICLE_ID_ARG = "articleId"

    const val LOGIN = LOGIN_PATH
    const val REGISTER = REGISTER_PATH
    const val NEWS = NEWS_PATH
    const val BOOKMARKS = BOOKMARKS_PATH
    const val PROFILE = PROFILE_PATH
    const val ARTICLE_ID = ARTICLE_ID_ARG
    const val ARTICLE = "$ARTICLE_PREFIX{$ARTICLE_ID_ARG}"

    fun article(articleId: String): String = "$ARTICLE_PREFIX$articleId"
}
