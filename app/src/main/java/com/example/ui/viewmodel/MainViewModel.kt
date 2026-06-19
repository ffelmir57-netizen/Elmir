package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AimTrainerScore
import com.example.data.database.AppDatabase
import com.example.data.database.DpiPreset
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppRepository

    val allPresets: StateFlow<List<DpiPreset>>
    val allScores: StateFlow<List<AimTrainerScore>>
    val highScore: StateFlow<AimTrainerScore?>

    // Main Calculator UI States
    private val _deviceModel = MutableStateFlow("")
    val deviceModel = _deviceModel.asStateFlow()

    private val _selectedTier = MutableStateFlow("BALANCED") // "LOW_END", "BALANCED", "PRO_VIP"
    val selectedTier = _selectedTier.asStateFlow()

    private val _calculatedPreset = MutableStateFlow<DpiPreset?>(null)
    val calculatedPreset = _calculatedPreset.asStateFlow()

    init {
        val databaseDao = AppDatabase.getDatabase(application).databaseDao()
        repository = AppRepository(databaseDao)

        allPresets = repository.allPresets.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allScores = repository.allScores.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        highScore = repository.highScore.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun setDeviceModel(model: String) {
        _deviceModel.value = model
    }

    fun setSelectedTier(tier: String) {
        _selectedTier.value = tier
    }

    fun calculateSensitivity() {
        val model = _deviceModel.value.trim().ifEmpty { "Android Device" }
        val tier = _selectedTier.value

        val hash = model.lowercase().hashCode().let { if (it == 0) 1 else it }
        val random = Random(hash.toLong())

        val modelLower = model.lowercase()
        
        // Brand-specific baseline modifiers for custom professional gamer feel
        val brandMultiplier = when {
            modelLower.contains("iphone") || modelLower.contains("apple") || modelLower.contains("ios") -> 1.15f
            modelLower.contains("xiaomi") || modelLower.contains("redmi") || modelLower.contains("poco") -> 1.08f
            modelLower.contains("samsung") || modelLower.contains("galaxy") -> 1.02f
            modelLower.contains("realme") || modelLower.contains("oppo") -> 1.05f
            modelLower.contains("infinix") || modelLower.contains("tecno") -> 0.98f
            modelLower.contains("oneplus") || modelLower.contains("asus") || modelLower.contains("rog") -> 1.12f
            else -> 1.00f
        }

        // New 200-scale system calculations in modern Free Fire update
        val (dpi, baseGen, baseRed, buttonSize) = when (tier) {
            "LOW_END" -> {
                val dpiVal = 390 + (random.nextInt(6) * 10)
                val gen = (174 + random.nextInt(12)) * brandMultiplier
                val red = (168 + random.nextInt(12)) * brandMultiplier
                val button = 50 + random.nextInt(10)
                Quadruplet(dpiVal, gen.toInt(), red.toInt(), button)
            }
            "PRO_VIP" -> {
                val dpiVal = 700 + (random.nextInt(16) * 10)
                val gen = (188 + random.nextInt(10)) * brandMultiplier
                val red = (180 + random.nextInt(10)) * brandMultiplier
                val button = 38 + random.nextInt(8)
                Quadruplet(dpiVal, gen.toInt(), red.toInt(), button)
            }
            else -> { // BALANCED
                val dpiVal = 500 + (random.nextInt(13) * 10)
                val gen = (180 + random.nextInt(12)) * brandMultiplier
                val red = (172 + random.nextInt(12)) * brandMultiplier
                val button = 44 + random.nextInt(8)
                Quadruplet(dpiVal, gen.toInt(), red.toInt(), button)
            }
        }

        val scope2x = (baseRed + random.nextInt(6)).coerceAtMost(200)
        val scope4x = (scope2x - random.nextInt(6)).coerceAtMost(200)
        val sniper = (85 + random.nextInt(35)).coerceAtMost(200)
        val freeLook = (140 + random.nextInt(30)).coerceAtMost(200)

        val newPreset = DpiPreset(
            deviceName = model,
            dpi = dpi,
            general = baseGen.coerceIn(50, 200),
            redDot = baseRed.coerceIn(50, 200),
            scope2x = scope2x.coerceIn(50, 200),
            scope4x = scope4x.coerceIn(50, 200),
            sniper = sniper.coerceIn(30, 200),
            freeLook = freeLook.coerceIn(50, 200),
            fireButtonSize = buttonSize,
            timestamp = System.currentTimeMillis()
        )

        _calculatedPreset.value = newPreset
    }

    fun saveCurrentPreset() {
        val preset = _calculatedPreset.value ?: return
        viewModelScope.launch {
            repository.insertPreset(preset)
        }
    }

    fun deletePreset(id: Int) {
        viewModelScope.launch {
            repository.deletePresetById(id)
        }
    }

    fun recordTargetTrainingSession(mode: String, score: Int, hits: Int, totalTargets: Int, headshots: Int) {
        viewModelScope.launch {
            val accuracy = if (totalTargets > 0) (hits.toFloat() / totalTargets.toFloat()) * 100f else 0f
            val hsRate = if (hits > 0) (headshots.toFloat() / hits.toFloat()) * 100f else 0f

            val scoreObject = AimTrainerScore(
                mode = mode,
                score = score,
                accuracy = accuracy.coerceIn(0f, 100f),
                headshotRate = hsRate.coerceIn(0f, 100f),
                targetsHit = hits,
                timestamp = System.currentTimeMillis()
            )
            repository.insertScore(scoreObject)
        }
    }

    fun clearScores() {
        viewModelScope.launch {
            repository.clearAllScores()
        }
    }
}

private data class Quadruplet(val first: Int, val second: Int, val third: Int, val fourth: Int)
