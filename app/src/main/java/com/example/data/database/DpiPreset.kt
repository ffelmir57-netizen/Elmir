package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dpi_presets")
data class DpiPreset(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val deviceName: String,
    val dpi: Int,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniper: Int,
    val freeLook: Int,
    val fireButtonSize: Int,
    val timestamp: Long = System.currentTimeMillis()
)
