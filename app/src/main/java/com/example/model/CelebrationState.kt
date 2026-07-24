package com.example.model

import com.example.audio.SiuuuSoundMode

data class CelebrationTitle(
    val title: String,
    val minSiuuus: Int,
    val iconName: String,
    val description: String
)

object CelebrationBadges {
    val ALL_TITLES = listOf(
        CelebrationTitle("Canterano", 0, "⚽", "Primeros pasos en la academia"),
        CelebrationTitle("Promesa Juvenil", 10, "⚡", "¡10 SIUUUs celebrados con fuerza!"),
        CelebrationTitle("Crack del Equipo", 50, "🔥", "¡50 SIUUUs retumbando en el estadio!"),
        CelebrationTitle("Bicho Legendario", 100, "👑", "¡100 SIUUUs! ¡El comandante absoluto!"),
        CelebrationTitle("Míster Champions", 500, "🏆", "¡500 SIUUUs! Rey de las noches europeas"),
        CelebrationTitle("EL GOAT SIUUU", 1000, "🐐", "¡1000 SIUUUs! Leyenda inmortal del fútbol")
    )

    fun getTitleForCount(count: Int): CelebrationTitle {
        return ALL_TITLES.lastOrNull { count >= it.minSiuuus } ?: ALL_TITLES.first()
    }
}

data class SiuuuUiState(
    val totalCount: Int = 0,
    val currentCombo: Int = 0,
    val highestCombo: Int = 0,
    val soundMode: SiuuuSoundMode = SiuuuSoundMode.CLASSIC,
    val pitchMultiplier: Float = 1.0f,
    val vibrationEnabled: Boolean = true,
    val flashEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val particleIntensity: Int = 2, // 1: Low, 2: Medium, 3: Ultra Fireworks
    val isCelebrating: Boolean = false,
    val triggerId: Long = 0L, // Timestamp or ID to re-trigger animations
    val goals: String = "907",
    val assists: String = "256",
    val trophies: String = "35",
    val isStatsLoading: Boolean = false,
    val statsNetworkSource: String = "📡 Conectando red..."
)
