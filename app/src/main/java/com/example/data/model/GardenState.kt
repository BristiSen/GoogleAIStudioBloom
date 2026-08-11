package com.example.data.model

data class GardenState(
    val totalXp: Int = 50,
    val level: Int = 1,
    val plantName: String = "Sproutling",
    val waterCount: Int = 2,
    val sunCount: Int = 1,
    val fertilizerCount: Int = 0,
    val activePlantType: String = "Cherry Bloom", // Cherry Bloom, Golden Sunflower, Lucky Clover
    val unlockedBadges: List<String> = listOf("Seedling Pioneer", "First Study Habit"),
    val streakDays: Int = 3
) {
    // XP needed for current level advancement
    val xpForNextLevel: Int
        get() = when (level) {
            1 -> 100
            2 -> 300
            3 -> 600
            4 -> 1000
            else -> 2000
        }

    val growthProgress: Float
        get() {
            val prevXp = when (level) {
                1 -> 0
                2 -> 100
                3 -> 300
                4 -> 600
                else -> 1000
            }
            val range = (xpForNextLevel - prevXp).coerceAtLeast(1)
            val currentInLevel = (totalXp - prevXp).coerceAtLeast(0)
            return (currentInLevel.toFloat() / range.toFloat()).coerceIn(0f, 1f)
        }

    val growthStageTitle: String
        get() = when (level) {
            1 -> "Baby Sprout 🌿"
            2 -> "Growing Seedling 🌱"
            3 -> "Budding Flower 🌸"
            4 -> "Full Blossom 🌼"
            else -> "Enchanted Garden 🏡✨"
        }
}
