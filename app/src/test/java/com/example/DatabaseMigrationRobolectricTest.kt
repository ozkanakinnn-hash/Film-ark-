package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** v5 veritabanındaki kullanıcı verisi v6 göçünden (userRating sütunu) sonra korunmalı. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseMigrationRobolectricTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val dbName = "migration_test_db"

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun migrate5To6_keepsWatchedMoviesNotesAndFavorites() = runBlocking {
        context.deleteDatabase(dbName)
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """CREATE TABLE watched_movies (movieId TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, year INTEGER NOT NULL,
                           durationMins INTEGER NOT NULL, genre TEXT NOT NULL, imdb REAL NOT NULL, watchedAtMillis INTEGER NOT NULL,
                           personalNote TEXT NOT NULL DEFAULT '', wantToRewatch INTEGER NOT NULL DEFAULT 0,
                           isFavorite INTEGER NOT NULL DEFAULT 0, posterPath TEXT)"""
                    )
                    AppDatabase.MIGRATION_3_4.migrate(db)
                    AppDatabase.MIGRATION_4_5.migrate(db)
                    db.execSQL("INSERT INTO watched_movies VALUES ('m1','Film',2024,120,'Dram',7.5,1000,'Harika not',1,1,'/a.jpg')")
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        FrameworkSQLiteOpenHelperFactory().create(config).apply { writableDatabase; close() }

        val db = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_5_6)
            .allowMainThreadQueries()
            .build()
        val rows = db.watchedMovieDao().getAllWatchedMoviesOnce()
        assertEquals(1, rows.size)
        val m = rows.first()
        assertEquals("Harika not", m.personalNote)
        assertEquals(true, m.isFavorite)
        assertEquals(true, m.wantToRewatch)
        assertEquals(0, m.userRating)
        db.watchedMovieDao().updateUserRating("m1", 5)
        assertEquals(5, db.watchedMovieDao().getAllWatchedMoviesOnce().first().userRating)
        db.close()
    }
}
