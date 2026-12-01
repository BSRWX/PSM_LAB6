package com.example.lab6.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
private val DeepNavy = Color(0xFF0F172A)
private val SlateCardDark = Color(0xFF1E293B)
private val CyanAccentDark = Color(0xFF38BDF8)
private val AmberSecondaryDark = Color(0xFFFBBF24)

private val SoftCloud = Color(0xFFF8FAFC)
private val PureWhiteCard = Color(0xFFFFFFFF)
private val OceanBlueLight = Color(0xFF0284C7)
private val WarmAmberLight = Color(0xFFD97706)

private val DarkColorScheme = darkColorScheme(
    primary = CyanAccentDark,
    onPrimary = Color(0xFF003549),
    primaryContainer = Color(0xFF004D68),
    onPrimaryContainer = Color(0xFFBCE9FF),
    secondary = AmberSecondaryDark,
    onSecondary = Color(0xFF422C00),
    background = DeepNavy,
    onBackground = Color(0xFFF1F5F9),
    surface = DeepNavy,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = SlateCardDark,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = OceanBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = WarmAmberLight,
    onSecondary = Color.White,
    background = SoftCloud,
    onBackground = Color(0xFF0F172A),
    surface = SoftCloud,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = PureWhiteCard,
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun Lab6Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}