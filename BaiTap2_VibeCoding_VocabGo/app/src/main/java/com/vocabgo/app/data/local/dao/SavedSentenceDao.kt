package com.vocabgo.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vocabgo.app.data.local.entity.SavedSentence
import com.vocabgo.app.data.local.entity.SentenceVocabulary
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedSentenceDao {
    @Query("SELECT * FROM saved_sentences ORDER BY createdAt DESC")
    fun observeAllSentences(): Flow<List<SavedSentence>>

    @Query("SELECT COUNT(*) FROM saved_sentences")
    suspend fun getSentenceCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentence(sentence: SavedSentence): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentenceVocabularies(links: List<SentenceVocabulary>)

    @Query("UPDATE saved_sentences SET isFavorite = :isFavorite WHERE sentenceId = :sentenceId")
    suspend fun updateFavorite(sentenceId: Long, isFavorite: Boolean)

    @Delete
    suspend fun deleteSentence(sentence: SavedSentence)
}
