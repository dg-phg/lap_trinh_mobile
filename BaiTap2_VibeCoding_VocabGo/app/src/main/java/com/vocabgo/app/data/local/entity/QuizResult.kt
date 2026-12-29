package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quiz_results",
    indices = [Index(value = ["completedAt"])]
)
data class QuizResult(
    @PrimaryKey(autoGenerate = true)
    val resultId: Long = 0,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val score: Int,
    val completedAt: Long = System.currentTimeMillis()
)
