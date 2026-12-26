package com.filotheque.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FilothequeExtendedColors(
    val success: Color,
    val successContainer: Color,
    val danger: Color,
    val dangerContainer: Color
)

private val LightExtendedColors = FilothequeExtendedColors(
    success = SuccessGreen,
    successContainer = SuccessBg,
    danger = DangerRed,
    dangerContainer = DangerBg
)

private val DarkExtendedColors = FilothequeExtendedColors(
    success = SuccessGreenDark,
    successContainer = SuccessBgDark,
    danger = DangerRedDark,
    dangerContainer = DangerBgDark
)

val LocalFilothequeColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColors = lightColorScheme(
    primary = PrimaryLavender,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = SecondaryCoral,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextMuted,
    outline = OutlineSoft,
    outlineVariant = OutlineVariantLight,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerBg,
    onErrorContainer = DangerRed
)

private val DarkColors = darkColorScheme(
    primary = PrimaryLavenderDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryCoralDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextMutedDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = DangerRedDark,
    onError = Color(0xFF690005),
    errorContainer = DangerBgDark,
    onErrorContainer = DangerRedDark
)

object FilothequeTheme {
    val colors: FilothequeExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFilothequeColors.current
}

@Composable
fun FilothequeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalFilothequeColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}
