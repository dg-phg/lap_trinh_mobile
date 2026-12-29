package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_goals",
    indices = [Index(value = ["studyDate"], unique = true)]
)
data class DailyGoal(
    @PrimaryKey(autoGenerate = true)
    val goalId: Long = 0,
    val targetWords: Int = 10,
    val completedWords: Int = 0,
    val studyDate: String // yyyy-MM-dd
)
