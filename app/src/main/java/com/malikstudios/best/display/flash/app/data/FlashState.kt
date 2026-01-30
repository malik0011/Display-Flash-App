package com.malikstudios.best.display.flash.app.data

import androidx.compose.ui.graphics.Color

data class FlashState(
    val isActive: Boolean = false,
    val brightness: Float = 0.8f, // 0.0 to 1.0
    val transparency: Float = 0.2f, // 0.0 to 1.0 (0 = fully opaque, 1 = fully transparent)
    val color: Color = Color.White,
    val size: Float = 0.5f, // 0.0 to 1.0 (relative to screen)
    val positionX: Float = 0.5f, // 0.0 to 1.0 (center)
    val positionY: Float = 0.5f // 0.0 to 1.0 (center)
)

enum class FlashColorPreset(val color: Color, val displayName: String) {
    WHITE(Color(0xFFFFFFFF), "White"),
    WARM(Color(0xFFFFF4E6), "Warm"),
    COOL(Color(0xFFE6F4FF), "Cool"),
    CUSTOM(Color(0xFFFFFFFF), "Custom")
}
