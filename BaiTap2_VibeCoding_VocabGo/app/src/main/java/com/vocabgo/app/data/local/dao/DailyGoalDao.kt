package com.vocabgo.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vocabgo.app.data.local.entity.DailyGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyGoalDao {
    @Query("SELECT * FROM daily_goals WHERE studyDate = :date LIMIT 1")
    fun observeByDate(date: String): Flow<DailyGoal?>

    @Query("SELECT * FROM daily_goals WHERE studyDate = :date LIMIT 1")
    suspend fun getByDate(date: String): DailyGoal?

    @Query("SELECT * FROM daily_goals ORDER BY studyDate DESC LIMIT :limit")
    fun observeRecentGoals(limit: Int = 7): Flow<List<DailyGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: DailyGoal): Long
}
