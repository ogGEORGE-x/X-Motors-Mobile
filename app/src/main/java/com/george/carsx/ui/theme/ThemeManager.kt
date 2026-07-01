package com.george.carsx.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object ThemeManager {
    var isDarkMode by mutableStateOf(true)

    val backgroundColor: Color
        get() = if (isDarkMode) Color.Black else Color.White

    val surfaceColor: Color
        get() = if (isDarkMode) Color(0xFF111111) else Color(0xFFF5F5F5)

    val textColor: Color
        get() = if (isDarkMode) Color.White else Color.Black

    val secondaryTextColor: Color
        get() = Color.Gray
}
