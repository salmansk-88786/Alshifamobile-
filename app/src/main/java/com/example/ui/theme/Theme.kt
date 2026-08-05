package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ProfessionalBlue,
    onPrimary = Color.White,
    primaryContainer = DeepNavyBlue,
    onPrimaryContainer = Color.White,
    secondary = SoftBlueContainer,
    onSecondary = OnBlueContainer,
    background = Color(0xFF0F172A),
    onBackground = Color.White,
    surface = Color(0xFF1E293B),
    onSurface = Color.White,
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = ProfessionalBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlueContainer,
    onPrimaryContainer = OnBlueContainer,
    secondary = ProfessionalBlue,
    onSecondary = Color.White,
    background = PolishBackground,
    onBackground = PolishTextPrimary,
    surface = PolishSurface,
    onSurface = PolishTextPrimary,
    surfaceVariant = PolishSurfaceVariant,
    onSurfaceVariant = PolishTextSecondary,
    outline = PolishBorder
)

@Composable
fun MyApplicationTheme(
    primaryColor: Color = ProfessionalBlue,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dynamicDarkScheme = darkColorScheme(
        primary = primaryColor,
        onPrimary = Color.White,
        primaryContainer = primaryColor.copy(alpha = 0.3f),
        onPrimaryContainer = Color.White,
        secondary = primaryColor,
        onSecondary = Color.White,
        background = Color(0xFF0F172A),
        onBackground = Color.White,
        surface = Color(0xFF1E293B),
        onSurface = Color.White,
        outline = Color(0xFF334155)
    )

    val dynamicLightScheme = lightColorScheme(
        primary = primaryColor,
        onPrimary = Color.White,
        primaryContainer = primaryColor.copy(alpha = 0.15f),
        onPrimaryContainer = primaryColor,
        secondary = primaryColor,
        onSecondary = Color.White,
        background = PolishBackground,
        onBackground = PolishTextPrimary,
        surface = PolishSurface,
        onSurface = PolishTextPrimary,
        surfaceVariant = PolishSurfaceVariant,
        onSurfaceVariant = PolishTextSecondary,
        outline = PolishBorder
    )

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> dynamicDarkScheme
        else -> dynamicLightScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

