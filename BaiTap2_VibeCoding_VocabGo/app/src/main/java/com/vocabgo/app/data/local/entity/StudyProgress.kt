package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object StudyStatus {
    const val NEW = "NEW"
    const val LEARNING = "LEARNING"
    const val MASTERED = "MASTERED"
}

@Entity(
    tableName = "study_progress",
    foreignKeys = [
        ForeignKey(
            entity = Vocabulary::class,
            parentColumns = ["vocabularyId"],
            childColumns = ["vocabularyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["vocabularyId"], unique = true),
        Index(value = ["status"]),
        Index(value = ["nextReviewDate"])
    ]
)
data class StudyProgress(
    @PrimaryKey(autoGenerate = true)
    val progressId: Long = 0,
    val vocabularyId: Long,
    val status: String = StudyStatus.NEW,
    val reviewCount: Int = 0,
    val lastReviewDate: Long = 0L,
    val nextReviewDate: Long = 0L,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0
)
