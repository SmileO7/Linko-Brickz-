package com.linkobrickz.app.ui

import androidx.compose.ui.graphics.Color

/** Anzeigefarbe für einen Farbnamen aus dem Inventar. */
internal fun brickDisplayColor(colorName: String): Color = when (colorName.lowercase()) {
    "red" -> Color(0xFFD01012)
    "green" -> Color(0xFF237841)
    "blue" -> Color(0xFF0057B8)
    "grey", "gray", "dark grey" -> Color(0xFF6D6E71)
    "yellow" -> Color(0xFFF5C518)
    else -> Color(0xFF9CA3AF)
}
