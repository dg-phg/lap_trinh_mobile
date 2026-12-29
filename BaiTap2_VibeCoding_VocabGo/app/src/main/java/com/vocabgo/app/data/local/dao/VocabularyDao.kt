package com.vocabgo.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vocabgo.app.data.local.entity.Vocabulary
import com.vocabgo.app.data.local.entity.VocabularyWithProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabularyDao {
    @Query(
        """
        SELECT v.*,
               t.topicName AS topicName,
               sp.status AS status,
               sp.reviewCount AS reviewCount,
               sp.nextReviewDate AS nextReviewDate,
               sp.correctCount AS correctCount,
               sp.incorrectCount AS incorrectCount
        FROM vocabularies v
        LEFT JOIN topics t ON v.topicId = t.topicId
        LEFT JOIN study_progress sp ON v.vocabularyId = sp.vocabularyId
        ORDER BY v.createdAt DESC, v.vocabularyId ASC
        """
    )
    fun observeAllVocabulariesWithProgress(): Flow<List<VocabularyWithProgress>>

    @Query("SELECT * FROM vocabularies ORDER BY vocabularyId ASC")
    suspend fun getAllVocabularies(): List<Vocabulary>

    @Query("SELECT * FROM vocabularies WHERE vocabularyId = :id LIMIT 1")
    suspend fun getVocabularyById(id: Long): Vocabulary?

    @Query("SELECT COUNT(*) FROM vocabularies")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabularies")
    suspend fun getTotalCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(vocabulary: Vocabulary): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabularies(vocabularies: List<Vocabulary>): List<Long>

    @Update
    suspend fun updateVocabulary(vocabulary: Vocabulary)

    @Delete
    suspend fun deleteVocabulary(vocabulary: Vocabulary)

    @Query("UPDATE vocabularies SET isFavorite = :isFavorite WHERE vocabularyId = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)
}
