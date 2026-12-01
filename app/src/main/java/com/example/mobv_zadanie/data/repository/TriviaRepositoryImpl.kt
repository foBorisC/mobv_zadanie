package com.example.mobv_zadanie.data.repository

import com.example.mobv_zadanie.data.remote.TriviaRemoteDataSource
import androidx.core.text.HtmlCompat
import com.example.mobv_zadanie.domain.model.*
import java.util.UUID
import com.example.mobv_zadanie.domain.repository.TriviaRepository

class TriviaRepositoryImpl(private val remoteDataSource: TriviaRemoteDataSource) :
    TriviaRepository {
    override suspend fun getCategories(): List<QuizCategory> {
        val response = remoteDataSource.getCategories()
        return response.categories.map { dto -> QuizCategory(id = dto.id, name = dto.name) }
    }

    override suspend fun getClassicQuestions(config: QuizConfig): List<QuizQuestion> {
        require(config.gameMode == GameMode.CLASSIC)
        return getQuestions(config, 10)
    }

    override suspend fun createSessionToken(): String {
        val response = remoteDataSource.createSessionToken()
        val token = response.token
        if (response.responseCode != 0 || token.isNullOrBlank()) {
            throw TriviaException("Nepodarilo sa vytvoriť reláciu maratónu. Skús znova neskôr.")
        }
        return token
    }

    override suspend fun getMarathonBatch(config: QuizConfig, token: String): List<QuizQuestion> {
        require(config.gameMode == GameMode.MARATHON)
        return getQuestions(config, 50, token)
    }

    private suspend fun getQuestions(config: QuizConfig, amount: Int, token: String? = null): List<QuizQuestion> {
        val difficulty = when (config.difficulty) {
            Difficulty.ANY -> null
            Difficulty.EASY -> "easy"
            Difficulty.MEDIUM -> "medium"
            Difficulty.HARD -> "hard"
        }
        val type = when (config.questionType) {
            QuestionType.MULTIPLE_CHOICE -> "multiple"
            QuestionType.TRUE_FALSE -> "boolean"
        }
        val response = remoteDataSource.getQuestions(amount, config.categoryId, difficulty, type, token)
        when (response.responseCode) {
            0 -> Unit
            1 -> {
                val message = "Pre tieto nastavenia nie je dostupná celá dávka $amount otázok."
                if (token != null) throw MarathonUnavailableException(message)
                throw TriviaException("$message Zmeň kategóriu, náročnosť alebo typ.")
            }
            2 -> throw TriviaException("API odmietlo parametre kvízu.")
            3 -> throw MarathonUnavailableException("Relácia maratónu vypršala. Začni nový maratón.")
            4 -> throw MarathonUnavailableException("V tejto relácii už nie je dostupná ďalšia dávka nových otázok.")
            5 -> throw TriviaException("API je dočasne obmedzené. Počkaj aspoň 5 sekúnd a skús znova.")
            else -> throw TriviaException("Server vrátil neplatnú odpoveď.")
        }
        val results = response.results ?: throw TriviaException("V odpovedi chýbajú otázky.")
        if (results.size != amount) throw TriviaException("Server nevrátil požadovaných $amount otázok.")
        return results.map { dto ->
            val question = dto.question ?: throw TriviaException("Chýba text otázky.")
            val category = dto.category ?: throw TriviaException("Chýba kategória otázky.")
            val correct = dto.correctAnswer ?: throw TriviaException("Chýba správna odpoveď.")
            val incorrect = dto.incorrectAnswers ?: throw TriviaException("Chýbajú možnosti odpovedí.")
            val questionType = when (dto.type) {
                "multiple" -> QuestionType.MULTIPLE_CHOICE
                "boolean" -> QuestionType.TRUE_FALSE
                else -> throw TriviaException("Neznámy typ otázky.")
            }
            val questionDifficulty = when (dto.difficulty) {
                "easy" -> Difficulty.EASY
                "medium" -> Difficulty.MEDIUM
                "hard" -> Difficulty.HARD
                else -> throw TriviaException("Neznáma náročnosť otázky.")
            }
            val expectedIncorrect = if (questionType == QuestionType.MULTIPLE_CHOICE) 3 else 1
            if (incorrect.size != expectedIncorrect || questionType != config.questionType) {
                throw TriviaException("Server vrátil neplatné možnosti odpovedí.")
            }
            val correctOption = AnswerOption(UUID.randomUUID().toString(), decode(correct))
            val options = (listOf(correctOption) + incorrect.map {
                AnswerOption(UUID.randomUUID().toString(), decode(it))
            }).shuffled()
            QuizQuestion(
                id = UUID.randomUUID().toString(), text = decode(question),
                category = decode(category), difficulty = questionDifficulty,
                questionType = questionType, options = options,
                correctOptionId = correctOption.id
            )
        }
    }

    private fun decode(text: String): String =
        HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
}
