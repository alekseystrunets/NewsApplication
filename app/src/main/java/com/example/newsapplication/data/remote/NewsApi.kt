package com.example.newsapplication.data.remote

import com.example.newsapplication.data.remote.dto.NewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET(EVERYTHING)
    suspend fun getEverything(
        @Query(QUERY) query: String? = null,
        @Query(DOMAINS) domains: String? = null,
        @Query(FROM) from: String? = null,
        @Query(TO) to: String? = null,
        @Query(LANGUAGE) language: String? = LANGUAGE_EN,
        @Query(SORT_BY) sortBy: String? = SORT_PUBLISHED_AT,
        @Query(PAGE_SIZE) pageSize: Int = DEFAULT_PAGE_SIZE
    ): NewsResponseDto

    @GET(TOP_HEADLINES)
    suspend fun getTopHeadlines(
        @Query(COUNTRY) country: String? = null,
        @Query(CATEGORY) category: String? = null,
        @Query(PAGE_SIZE) pageSize: Int = DEFAULT_PAGE_SIZE
    ): NewsResponseDto

    private companion object {
        const val EVERYTHING = "everything"
        const val TOP_HEADLINES = "top-headlines"
        const val QUERY = "q"
        const val DOMAINS = "domains"
        const val FROM = "from"
        const val TO = "to"
        const val LANGUAGE = "language"
        const val SORT_BY = "sortBy"
        const val PAGE_SIZE = "pageSize"
        const val COUNTRY = "country"
        const val CATEGORY = "category"
        const val SORT_PUBLISHED_AT = "publishedAt"
        const val LANGUAGE_EN = "en"
        const val DEFAULT_PAGE_SIZE = 50
    }
}
