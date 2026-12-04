package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AwaazColorScheme = lightColorScheme(
    primary = AwaazTerracotta,
    onPrimary = AwaazIvorySurface,
    primaryContainer = AwaazTerracottaLight,
    onPrimaryContainer = AwaazDeepChocolate,
    secondary = AwaazWarmCocoa,
    onSecondary = AwaazIvorySurface,
    secondaryContainer = AwaazSoftPeach,
    onSecondaryContainer = AwaazDeepChocolate,
    tertiary = AwaazBrandBrown,
    onTertiary = AwaazIvorySurface,
    tertiaryContainer = AwaazPeachSurface,
    onTertiaryContainer = AwaazDeepChocolate,
    background = AwaazCreamBg,
    onBackground = AwaazDeepChocolate,
    surface = AwaazIvorySurface,
    onSurface = AwaazDeepChocolate,
    surfaceVariant = AwaazWarmSand,
    onSurfaceVariant = AwaazMutedBrown,
    outline = AwaazBorderBrown,
    outlineVariant = AwaazSubtleBorder,
    error = AwaazDangerRed,
    onError = AwaazIvorySurface,
    errorContainer = AwaazDangerBg,
    onErrorContainer = AwaazDangerRed
)

@Composable
fun AwaazTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AwaazColorScheme,
        typography = Typography,
        content = content
    )
}
