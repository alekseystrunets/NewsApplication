package com.example.newsapplication.domain.model

import androidx.annotation.StringRes
import com.example.newsapplication.R

enum class NewsCategory(@StringRes val titleRes: Int) {
    APPLE(R.string.category_apple),
    TESLA(R.string.category_tesla),
    US_BUSINESS(R.string.category_us_business),
    TECHCRUNCH(R.string.category_techcrunch),
    WSJ(R.string.category_wsj)
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    fun next(): ThemeMode = when (this) {
        SYSTEM -> LIGHT
        LIGHT -> DARK
        DARK -> SYSTEM
    }
}
