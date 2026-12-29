package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sentence_vocabularies",
    foreignKeys = [
        ForeignKey(
            entity = SavedSentence::class,
            parentColumns = ["sentenceId"],
            childColumns = ["sentenceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Vocabulary::class,
            parentColumns = ["vocabularyId"],
            childColumns = ["vocabularyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sentenceId"]),
        Index(value = ["vocabularyId"])
    ]
)
data class SentenceVocabulary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sentenceId: Long,
    val vocabularyId: Long
)
