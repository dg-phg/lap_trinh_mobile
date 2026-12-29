package com.vocabgo.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vocabgo.app.data.local.entity.Topic
import com.vocabgo.app.data.local.entity.TopicWithCount
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query(
        """
        SELECT t.*, COUNT(v.vocabularyId) AS wordCount
        FROM topics t
        LEFT JOIN vocabularies v ON t.topicId = v.topicId
        GROUP BY t.topicId
        ORDER BY t.topicId ASC
        """
    )
    fun observeTopicsWithCount(): Flow<List<TopicWithCount>>

    @Query("SELECT * FROM topics ORDER BY topicId ASC")
    fun observeAllTopics(): Flow<List<Topic>>

    @Query("SELECT * FROM topics ORDER BY topicId ASC")
    suspend fun getAllTopics(): List<Topic>

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun getTopicCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: Topic): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<Topic>): List<Long>

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)
}
