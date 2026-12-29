package com.vocabgo.app.data.local.entity

import androidx.room.Embedded

data class TopicWithCount(
    @Embedded val topic: Topic,
    val wordCount: Int
)

data class VocabularyWithProgress(
    @Embedded val vocabulary: Vocabulary,
    val topicName: String?,
    val status: String?,
    val reviewCount: Int?,
    val nextReviewDate: Long?,
    val correctCount: Int?,
    val incorrectCount: Int?
) {
    val isMastered: Boolean get() = status == StudyStatus.MASTERED
}
