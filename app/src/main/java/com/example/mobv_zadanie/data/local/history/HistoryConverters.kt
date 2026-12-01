package com.example.mobv_zadanie.data.local.history

import androidx.room.TypeConverter
import com.example.mobv_zadanie.domain.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryConverters {
    private val gson = Gson()
    @TypeConverter fun difficultyToText(value: Difficulty): String = value.name
    @TypeConverter fun textToDifficulty(value: String): Difficulty = Difficulty.valueOf(value)
    @TypeConverter fun typeToText(value: QuestionType): String = value.name
    @TypeConverter fun textToType(value: String): QuestionType = QuestionType.valueOf(value)
    @TypeConverter fun modeToText(value: GameMode): String = value.name
    @TypeConverter fun textToMode(value: String): GameMode = GameMode.valueOf(value)
    @TypeConverter fun optionsToJson(value: List<AnswerOption>): String = gson.toJson(value)
    @TypeConverter fun jsonToOptions(value: String): List<AnswerOption> =
        gson.fromJson(value, object : TypeToken<List<AnswerOption>>() {}.type)
}
