package com.example.mobv_zadanie.data.local.history

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [QuizSessionEntity::class, QuizAnswerEntity::class], version = 2, exportSchema = true)
@TypeConverters(HistoryConverters::class)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun historyDao(): QuizHistoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE quiz_sessions ADD COLUMN finishedAtEpochMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile private var instance: QuizDatabase? = null

        fun getInstance(context: Context): QuizDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, QuizDatabase::class.java, "quiz_history.db"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
