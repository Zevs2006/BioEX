package com.example.bioexam.data

import android.content.Context
import android.content.SharedPreferences

object ProgressManager {
    private const val PREFS_NAME = "bioexam_progress"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ---- Прогресс билетов ----
    fun markTicketLearned(ticketId: Int) {
        prefs.edit().putBoolean("ticket_$ticketId", true).apply()
    }

    fun isTicketLearned(ticketId: Int): Boolean {
        return prefs.getBoolean("ticket_$ticketId", false)
    }

    fun getLearnedCount(totalTickets: Int): Int {
        var count = 0
        for (i in 1..totalTickets) {
            if (isTicketLearned(i)) count++
        }
        return count
    }

    // ---- Избранное ----
    fun toggleFavorite(questionId: Int) {
        val current = prefs.getBoolean("fav_$questionId", false)
        prefs.edit().putBoolean("fav_$questionId", !current).apply()
    }

    fun isFavorite(questionId: Int): Boolean {
        return prefs.getBoolean("fav_$questionId", false)
    }

    fun getFavoriteQuestionIds(): List<Int> {
        val list = mutableListOf<Int>()
        val all = prefs.all
        for (key in all.keys) {
            if (key.startsWith("fav_")) {
                val id = key.substring(4).toIntOrNull()
                if (id != null && all[key] == true) {
                    list.add(id)
                }
            }
        }
        return list
    }

    // ---- Результаты тестов ----
    fun saveTestResult(correct: Int, total: Int) {
        val best = prefs.getInt("best_score", 0)
        if (correct > best) {
            prefs.edit().putInt("best_score", correct).apply()
        }
        prefs.edit().putInt("last_score", correct).apply()
        prefs.edit().putInt("last_total", total).apply()

        val history = prefs.getString("history", "").orEmpty()
        val newEntry = "$correct/$total,"
        prefs.edit().putString("history", newEntry + history).apply()
    }

    fun getBestScore(): Int = prefs.getInt("best_score", 0)
    fun getLastScore(): Int = prefs.getInt("last_score", 0)
    fun getLastTotal(): Int = prefs.getInt("last_total", 0)
    fun getHistory(): String = prefs.getString("history", "").orEmpty()

    fun resetProgress() {
        prefs.edit().clear().apply()
    }
}