package com.example.mobv_zadanie.data.local.history

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [QuizSessionEntity::class, QuizAnswerEntity::class], version = 1, exportSchema = true)
@TypeConverters(HistoryConverters::class)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun historyDao(): QuizHistoryDao

    companion object {
        @Volatile private var instance: QuizDatabase? = null

        fun getInstance(context: Context): QuizDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, QuizDatabase::class.java, "quiz_history.db"
            ).build().also { instance = it }
        }
    }
}
