package com.codetracker.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// === DARK CYBERPUNK PALETTE ===
val Background      = Color(0xFF090E1A)
val Surface1        = Color(0xFF0F1629)
val Surface2        = Color(0xFF141D35)
val Surface3        = Color(0xFF1A2540)
val Border          = Color(0xFF1E2D4A)

val NeonCyan        = Color(0xFF00E5FF)
val NeonPurple      = Color(0xFF7C4DFF)
val NeonGreen       = Color(0xFF00E676)
val NeonOrange      = Color(0xFFFF6D00)
val NeonPink        = Color(0xFFE040FB)

val LeetCodeOrange  = Color(0xFFFFA116)
val CodeforcesBlue  = Color(0xFF1890FF)
val StreakFire      = Color(0xFFFF5722)

val TextPrimary     = Color(0xFFE8F0FE)
val TextSecondary   = Color(0xFF8899BB)
val TextMuted       = Color(0xFF445577)

private val DarkColorScheme = darkColorScheme(
    primary          = NeonCyan,
    onPrimary        = Background,
    primaryContainer = Surface2,
    secondary        = NeonPurple,
    onSecondary      = TextPrimary,
    tertiary         = NeonGreen,
    background       = Background,
    onBackground     = TextPrimary,
    surface          = Surface1,
    onSurface        = TextPrimary,
    surfaceVariant   = Surface2,
    onSurfaceVariant = TextSecondary,
    outline          = Border,
    error            = Color(0xFFFF5252),
)

@Composable
fun CodeTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = CodeTrackerTypography,
        content = content
    )
}
