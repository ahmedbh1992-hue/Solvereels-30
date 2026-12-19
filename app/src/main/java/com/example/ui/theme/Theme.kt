package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.AppLanguage

private val SolveReelsDarkScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = TextPrimary,
    primaryContainer = CoralContainer,
    onPrimaryContainer = TextPrimary,
    secondary = MintAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = MintContainer,
    onSecondaryContainer = MintAccent,
    tertiary = AmberHighlight,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = ErrorRed,
    onError = TextPrimary
)

@Composable
fun SolveReelsTheme(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val isArabic = language == AppLanguage.AR
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildAppTypography(isArabic = isArabic)

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = SolveReelsDarkScheme,
            typography = typography,
            content = content
        )
    }
}
