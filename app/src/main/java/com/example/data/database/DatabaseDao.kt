package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DatabaseDao {
    @Query("SELECT * FROM dpi_presets ORDER BY timestamp DESC")
    fun getAllPresetsFlow(): Flow<List<DpiPreset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: DpiPreset)

    @Query("DELETE FROM dpi_presets WHERE id = :id")
    suspend fun deletePresetById(id: Int)

    @Query("SELECT * FROM aim_trainer_scores ORDER BY timestamp DESC")
    fun getAllScoresFlow(): Flow<List<AimTrainerScore>>

    @Query("SELECT * FROM aim_trainer_scores ORDER BY score DESC LIMIT 1")
    fun getHighScoreFlow(): Flow<AimTrainerScore?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: AimTrainerScore)

    @Query("DELETE FROM aim_trainer_scores")
    suspend fun clearAllScores()
}
