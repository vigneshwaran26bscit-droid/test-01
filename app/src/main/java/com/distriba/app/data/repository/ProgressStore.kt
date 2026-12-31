package com.distriba.app.data.repository

import android.content.Context

object ProgressStore {
    private const val PREFS_NAME = "distriba_progress"
    private const val ACTIVITIES_PREFS = "distriba_activities"

    private const val KEY_LESSONS_DONE = "lessons_done"
    private const val KEY_LESSONS_TOTAL = "lessons_total"
    private const val KEY_QUIZ_BEST = "quiz_best_score"
    private const val KEY_QUIZ_LAST = "quiz_last_score"
    private const val KEY_QUIZ_ATTEMPTS = "quiz_attempts"

    private val activityKeys = listOf("act_preparedness", "act_awareness", "act_distribution", "act_kit")

    data class Snapshot(
        val lessonsDone: Int,
        val lessonsTotal: Int,
        val quizBestPercent: Int,
        val quizLastPercent: Int,
        val quizAttempts: Int,
        val activityScores: Map<String, Int>
    ) {
        val activitiesDone: Int get() = activityScores.size
        val activitiesTotal: Int get() = activityKeys.size
        val lessonsPercent: Int get() = if (lessonsTotal == 0) 0 else (lessonsDone * 100) / lessonsTotal
        val activitiesPercent: Int get() = if (activitiesTotal == 0) 0 else (activitiesDone * 100) / activitiesTotal
        val overallPercent: Int get() = (lessonsPercent + quizBestPercent + activitiesPercent) / 3
    }

    fun saveLessonsProgress(context: Context, done: Int, total: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_LESSONS_DONE, done)
            .putInt(KEY_LESSONS_TOTAL, total)
            .apply()
    }

    fun saveQuizResult(context: Context, scorePercent: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val best = maxOf(prefs.getInt(KEY_QUIZ_BEST, 0), scorePercent.coerceIn(0, 100))
        val attempts = prefs.getInt(KEY_QUIZ_ATTEMPTS, 0) + 1
        prefs.edit()
            .putInt(KEY_QUIZ_BEST, best)
            .putInt(KEY_QUIZ_LAST, scorePercent.coerceIn(0, 100))
            .putInt(KEY_QUIZ_ATTEMPTS, attempts)
            .apply()
    }

    fun loadSnapshot(context: Context): Snapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val actPrefs = context.getSharedPreferences(ACTIVITIES_PREFS, Context.MODE_PRIVATE)
        val scores = buildMap {
            activityKeys.forEach { key ->
                val v = actPrefs.getInt(key, -1)
                if (v >= 0) put(key, v)
            }
        }
        return Snapshot(
            lessonsDone = prefs.getInt(KEY_LESSONS_DONE, 1),
            lessonsTotal = prefs.getInt(KEY_LESSONS_TOTAL, 4),
            quizBestPercent = prefs.getInt(KEY_QUIZ_BEST, 0),
            quizLastPercent = prefs.getInt(KEY_QUIZ_LAST, 0),
            quizAttempts = prefs.getInt(KEY_QUIZ_ATTEMPTS, 0),
            activityScores = scores
        )
    }

    fun clearAll(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences(ACTIVITIES_PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
