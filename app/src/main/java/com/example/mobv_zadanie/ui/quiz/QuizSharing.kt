package com.example.mobv_zadanie.ui.quiz

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.mobv_zadanie.domain.model.GameMode
import com.example.mobv_zadanie.domain.model.QuizResult
import java.util.Locale

internal fun shareQuizResult(context: Context, result: QuizResult) {
    val category = if (result.config.categoryId == null) {
        "Ľubovoľná kategória"
    } else {
        result.answers.firstOrNull()?.question?.category ?: "Kategória ${result.config.categoryId}"
    }
    val time = String.format(Locale.getDefault(), "%.1f", result.durationMillis / 1000.0)
    val text = buildString {
        appendLine(if (result.config.gameMode == GameMode.MARATHON) {
            "Maratón: ${result.correctCount} správnych odpovedí"
        } else {
            "Klasický kvíz: ${result.correctCount}/${result.answers.size} správnych odpovedí"
        })
        appendLine("Kategória: $category")
        appendLine("Náročnosť: ${result.config.difficulty.label}")
        appendLine("Čas odpovedania: $time s")
        result.completionNote?.let { appendLine(it) }
    }.trimEnd()
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(Intent.createChooser(sendIntent, "Zdieľať výsledok"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Zdieľanie na tomto zariadení nie je dostupné.", Toast.LENGTH_SHORT).show()
    }
}
