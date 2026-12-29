package com.vocabgo.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topics")
data class Topic(
    @PrimaryKey(autoGenerate = true)
    val topicId: Long = 0,
    val topicName: String,
    val description: String = ""
)
