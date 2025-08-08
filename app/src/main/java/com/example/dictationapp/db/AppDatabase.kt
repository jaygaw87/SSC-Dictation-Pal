package com.example.dictationapp.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File
import java.io.FileOutputStream

/**
 * The Room database for the application.
 * This class is responsible for creating the database instance. On first launch, it copies
 * the pre-populated database file from the app's assets directory to the app's private
 * data directory so Room can access it.
 */
@Database(entities = [Word::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private const val DATABASE_NAME = "dictation_words.db"

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = buildDatabase(context)
                INSTANCE = instance
                instance
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            val dbFile = context.getDatabasePath(DATABASE_NAME)

            // If the database file does not exist, copy it from assets
            if (!dbFile.exists()) {
                try {
                    copyDatabaseFromAssets(context, dbFile)
                } catch (e: Exception) {
                    // If copying fails, you might want to throw an exception or handle it
                    // For now, we'll let Room create an empty database.
                    e.printStackTrace()
                }
            }

            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
            // Note: No .createFromAsset() here because we are handling the copy manually
            // to ensure it happens only once and to have more control.
            // We also don't need a fallbackToDestructiveMigration() for version 1.
            .build()
        }

        private fun copyDatabaseFromAssets(context: Context, dbFile: File) {
            // Ensure the parent directory exists
            dbFile.parentFile?.mkdirs()

            val inputStream = context.assets.open(DATABASE_NAME)
            val outputStream = FileOutputStream(dbFile)

            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
        }
    }
}
