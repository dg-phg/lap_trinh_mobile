package com.vocabgo.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vocabgo.app.data.local.entity.StudyProgress
import com.vocabgo.app.data.local.entity.StudyStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyProgressDao {
    @Query("SELECT * FROM study_progress")
    fun observeAllProgress(): Flow<List<StudyProgress>>

    @Query("SELECT * FROM study_progress WHERE vocabularyId = :vocabId LIMIT 1")
    suspend fun getByVocabularyId(vocabId: Long): StudyProgress?

    @Query("SELECT COUNT(*) FROM study_progress WHERE status = :status")
    fun observeCountByStatus(status: String = StudyStatus.MASTERED): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(progress: StudyProgress): Long

    @Update
    suspend fun update(progress: StudyProgress)
}
