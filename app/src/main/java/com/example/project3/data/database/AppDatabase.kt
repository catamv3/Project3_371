package com.example.project3.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.project3.data.dao.GameProgressDao
import com.example.project3.data.dao.UserDao
import com.example.project3.data.entities.GameProgress
import com.example.project3.data.entities.User

/**
 * Room database for the educational game application.
 * Contains user accounts and game progress records.
 *
 * Version 1: Initial database schema with User and GameProgress entities.
 */
@Database(
    entities = [User::class, GameProgress::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Provides access to User table operations.
     */
    abstract fun userDao(): UserDao

    /**
     * Provides access to GameProgress table operations.
     */
    abstract fun gameProgressDao(): GameProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Gets the singleton database instance.
         * Creates a new instance if one doesn't exist.
         *
         * @param context Application context
         * @return The database instance
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kodable_kids_database"
                )
                    .fallbackToDestructiveMigration() // For development; remove in production
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
