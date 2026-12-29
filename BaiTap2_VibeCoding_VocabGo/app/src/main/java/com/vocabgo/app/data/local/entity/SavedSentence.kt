package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_sentences",
    indices = [Index(value = ["createdAt"])]
)
data class SavedSentence(
    @PrimaryKey(autoGenerate = true)
    val sentenceId: Long = 0,
    val sourceText: String,
    val sourceLanguage: String, // "ZH" or "VI"
    val targetLanguage: String, // "VI" or "ZH"
    val chineseSentence: String,
    val pinyin: String,
    val vietnameseTranslation: String,
    val grammarNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = true
)
