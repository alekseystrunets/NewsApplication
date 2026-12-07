package com.example.newsapplication.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.newsapplication.data.local.db.dao.BookmarkDao
import com.example.newsapplication.data.local.db.dao.UserDao
import com.example.newsapplication.data.local.db.entity.ArticleEntity
import com.example.newsapplication.data.local.db.entity.UserBookmarkEntity
import com.example.newsapplication.data.local.db.entity.UserEntity

@Database(
    entities = [UserEntity::class, ArticleEntity::class, UserBookmarkEntity::class],
    version = 3,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun bookmarkDao(): BookmarkDao
}
