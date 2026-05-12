package com.example.santepriceindex.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf

// Composition local so any composable can read current theme tokens
data class AppColors(
    val background: androidx.compose.ui.graphics.Color,
    val surface: androidx.compose.ui.graphics.Color,
    val surfaceVariant: androidx.compose.ui.graphics.Color,
    val primary: androidx.compose.ui.graphics.Color,
    val primaryVariant: androidx.compose.ui.graphics.Color,
    val negative: androidx.compose.ui.graphics.Color,
    val accent: androidx.compose.ui.graphics.Color,
    val textPrimary: androidx.compose.ui.graphics.Color,
    val textSecondary: androidx.compose.ui.graphics.Color,
    val border: androidx.compose.ui.graphics.Color
)

val DarkAppColors = AppColors(
    background     = Dark_Background,
    surface        = Dark_Surface,
    surfaceVariant = Dark_SurfaceVariant,
    primary        = Dark_Primary,
    primaryVariant = Dark_PrimaryVariant,
    negative       = Dark_Negative,
    accent         = Dark_Accent,
    textPrimary    = Dark_TextPrimary,
    textSecondary  = Dark_TextSecondary,
    border         = Dark_Border
)

val LightAppColors = AppColors(
    background     = Light_Background,
    surface        = Light_Surface,
    surfaceVariant = Light_SurfaceVariant,
    primary        = Light_Primary,
    primaryVariant = Light_PrimaryVariant,
    negative       = Light_Negative,
    accent         = Light_Accent,
    textPrimary    = Light_TextPrimary,
    textSecondary  = Light_TextSecondary,
    border         = Light_Border
)

val LocalAppColors = compositionLocalOf { DarkAppColors }

@Composable
fun SantePriceIndexTheme(isDark: Boolean = true, content: @Composable () -> Unit) {
    val appColors = if (isDark) DarkAppColors else LightAppColors

    val material = if (isDark) {
        darkColorScheme(
            primary        = Dark_Primary,
            onPrimary      = Dark_Background,
            background     = Dark_Background,
            surface        = Dark_Surface,
            onBackground   = Dark_TextPrimary,
            onSurface      = Dark_TextPrimary,
            error          = Dark_Negative
        )
    } else {
        lightColorScheme(
            primary        = Light_Primary,
            onPrimary      = Light_Surface,
            background     = Light_Background,
            surface        = Light_Surface,
            onBackground   = Light_TextPrimary,
            onSurface      = Light_TextPrimary,
            error          = Light_Negative
        )
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(colorScheme = material, typography = AppTypography, content = content)
    }
}

// Convenience accessor
val appColors @Composable get() = LocalAppColors.current
