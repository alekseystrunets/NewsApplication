package com.example.newsapplication.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.newsapplication.data.local.db.entity.ArticleEntity
import com.example.newsapplication.data.local.db.entity.UserBookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticle(article: ArticleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserBookmark(link: UserBookmarkEntity)

    @Query("DELETE FROM user_bookmarks WHERE userLogin = :userLogin AND articleId = :articleId")
    suspend fun deleteUserBookmark(userLogin: String, articleId: String)

    @Query("SELECT COUNT(*) FROM user_bookmarks WHERE userLogin = :userLogin AND articleId = :articleId")
    suspend fun isBookmarked(userLogin: String, articleId: String): Int

    @Query("SELECT COUNT(*) FROM user_bookmarks WHERE userLogin = :userLogin AND articleId = :articleId")
    fun observeIsBookmarked(userLogin: String, articleId: String): Flow<Int>

    @Query(
        """
        SELECT articles.* FROM articles
        INNER JOIN user_bookmarks ON articles.id = user_bookmarks.articleId
        WHERE user_bookmarks.userLogin = :userLogin
        ORDER BY articles.publishedAt DESC
        """
    )
    fun observeUserBookmarks(userLogin: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :articleId LIMIT 1")
    suspend fun getArticle(articleId: String): ArticleEntity?

    @Query("SELECT COUNT(*) FROM user_bookmarks WHERE articleId = :articleId")
    suspend fun bookmarkUsageCount(articleId: String): Int

    @Query("DELETE FROM articles WHERE id = :articleId")
    suspend fun deleteArticle(articleId: String)

    @Transaction
    suspend fun toggleBookmark(userLogin: String, article: ArticleEntity): Boolean {
        val currentlyBookmarked = isBookmarked(userLogin, article.id) > 0
        return if (currentlyBookmarked) {
            deleteUserBookmark(userLogin, article.id)
            if (bookmarkUsageCount(article.id) == 0) {
                deleteArticle(article.id)
            }
            false
        } else {
            upsertArticle(article)
            insertUserBookmark(UserBookmarkEntity(userLogin, article.id))
            true
        }
    }
}
