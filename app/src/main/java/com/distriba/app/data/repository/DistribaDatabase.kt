package com.distriba.app.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.distriba.app.data.model.UserSession

/**
 * Local SQLite database for Distriba.
 * Stores user profiles, completed lessons, quiz scores, learning activities,
 * and notification preferences securely with parameterized queries.
 */
class DistribaDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user_profiles (
                email TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                is_guest INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS completed_lessons (
                lesson_id TEXT PRIMARY KEY,
                completed_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS quiz_scores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                score_percent INTEGER NOT NULL,
                taken_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS learning_activities (
                activity_key TEXT PRIMARY KEY,
                score_percent INTEGER NOT NULL,
                saved_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS notification_prefs (
                pref_key TEXT PRIMARY KEY,
                enabled INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
    }

    // --- User Profile ---
    fun upsertProfile(session: UserSession) {
        val values = ContentValues().apply {
            put("email", session.email.trim())
            put("name", session.name.trim())
            put("is_guest", if (session.isGuest) 1 else 0)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict(
            "user_profiles",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getLastProfile(): UserSession? {
        readableDatabase.rawQuery(
            "SELECT name, email, is_guest FROM user_profiles ORDER BY updated_at DESC LIMIT 1",
            null
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return UserSession(
                    name = cursor.getString(0),
                    email = cursor.getString(1),
                    isGuest = cursor.getInt(2) == 1
                )
            }
        }
        return null
    }

    fun deleteProfile(email: String) {
        writableDatabase.delete("user_profiles", "email = ?", arrayOf(email.trim()))
    }

    // --- Completed Lessons ---
    fun setLessonCompleted(lessonId: String, completed: Boolean) {
        if (completed) {
            val values = ContentValues().apply {
                put("lesson_id", lessonId)
                put("completed_at", System.currentTimeMillis())
            }
            writableDatabase.insertWithOnConflict(
                "completed_lessons",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
        } else {
            writableDatabase.delete("completed_lessons", "lesson_id = ?", arrayOf(lessonId))
        }
    }

    fun getCompletedLessonCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM completed_lessons", null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    // --- Quiz Scores ---
    fun recordQuizScore(scorePercent: Int) {
        val values = ContentValues().apply {
            put("score_percent", scorePercent.coerceIn(0, 100))
            put("taken_at", System.currentTimeMillis())
        }
        writableDatabase.insert("quiz_scores", null, values)
    }

    fun getQuizSummary(): Triple<Int, Int, Int> { // best, last, attempts
        var best = 0
        var last = 0
        var attempts = 0
        readableDatabase.rawQuery(
            "SELECT score_percent FROM quiz_scores ORDER BY id ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val s = c.getInt(0)
                if (s > best) best = s
                last = s
                attempts++
            }
        }
        return Triple(best, last, attempts)
    }

    // --- Activities ---
    fun saveActivityScore(key: String, scorePercent: Int) {
        val values = ContentValues().apply {
            put("activity_key", key)
            put("score_percent", scorePercent.coerceIn(0, 100))
            put("saved_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict(
            "learning_activities",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getActivityScores(): Map<String, Int> = buildMap {
        readableDatabase.rawQuery("SELECT activity_key, score_percent FROM learning_activities", null).use { c ->
            while (c.moveToNext()) put(c.getString(0), c.getInt(1))
        }
    }

    // --- Notification Preferences ---
    fun setNotificationPref(key: String, enabled: Boolean) {
        val values = ContentValues().apply {
            put("pref_key", key)
            put("enabled", if (enabled) 1 else 0)
        }
        writableDatabase.insertWithOnConflict(
            "notification_prefs",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getNotificationPref(key: String, defaultValue: Boolean = true): Boolean {
        readableDatabase.rawQuery(
            "SELECT enabled FROM notification_prefs WHERE pref_key = ?",
            arrayOf(key)
        ).use { c ->
            return if (c.moveToFirst()) c.getInt(0) == 1 else defaultValue
        }
    }

    fun clearLearningData() {
        writableDatabase.apply {
            delete("completed_lessons", null, null)
            delete("quiz_scores", null, null)
            delete("learning_activities", null, null)
        }
    }

    companion object {
        private const val DB_NAME = "distriba.db"
        private const val DB_VERSION = 1

        @Volatile
        private var instance: DistribaDatabase? = null

        fun getInstance(context: Context): DistribaDatabase =
            instance ?: synchronized(this) {
                instance ?: DistribaDatabase(context).also { instance = it }
            }
    }
}
