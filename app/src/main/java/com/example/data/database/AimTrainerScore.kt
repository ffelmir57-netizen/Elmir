package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "aim_trainer_scores")
data class AimTrainerScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String, // "SPEED_TAP", "DRAG_HEADSHOT"
    val score: Int,
    val accuracy: Float, // percentage
    val headshotRate: Float, // percentage
    val targetsHit: Int,
    val timestamp: Long = System.currentTimeMillis()
)
