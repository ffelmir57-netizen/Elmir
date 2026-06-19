package com.example.data.repository

import com.example.data.database.AimTrainerScore
import com.example.data.database.DatabaseDao
import com.example.data.database.DpiPreset
import kotlinx.coroutines.flow.Flow

class AppRepository(private val databaseDao: DatabaseDao) {
    val allPresets: Flow<List<DpiPreset>> = databaseDao.getAllPresetsFlow()
    val allScores: Flow<List<AimTrainerScore>> = databaseDao.getAllScoresFlow()
    val highScore: Flow<AimTrainerScore?> = databaseDao.getHighScoreFlow()

    suspend fun insertPreset(preset: DpiPreset) {
        databaseDao.insertPreset(preset)
    }

    suspend fun deletePresetById(id: Int) {
        databaseDao.deletePresetById(id)
    }

    suspend fun insertScore(score: AimTrainerScore) {
        databaseDao.insertScore(score)
    }

    suspend fun clearAllScores() {
        databaseDao.clearAllScores()
    }
}
