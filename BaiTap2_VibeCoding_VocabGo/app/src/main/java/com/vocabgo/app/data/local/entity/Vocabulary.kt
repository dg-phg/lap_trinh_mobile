package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vocabularies",
    foreignKeys = [
        ForeignKey(
            entity = Topic::class,
            parentColumns = ["topicId"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["topicId"]),
        Index(value = ["hskLevel"]),
        Index(value = ["chineseWord"])
    ]
)
data class Vocabulary(
    @PrimaryKey(autoGenerate = true)
    val vocabularyId: Long = 0,
    val chineseWord: String,
    val pinyin: String,
    val vietnameseMeaning: String,
    val wordType: String,
    val exampleChinese: String,
    val examplePinyin: String,
    val exampleVietnamese: String,
    val hskLevel: Int = 1,
    val topicId: Long? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
