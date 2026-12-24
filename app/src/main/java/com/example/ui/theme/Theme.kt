package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = TerracottaOnContainerLight,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = SlateOnContainerLight,
    tertiary = CobaltTertiary,
    onTertiary = Color.White,
    tertiaryContainer = CobaltContainerLight,
    onTertiaryContainer = CobaltOnContainerLight,
    background = PaperBackgroundLight,
    onBackground = InkOnPaperLight,
    surface = PaperSurfaceLight,
    onSurface = InkOnPaperLight,
    surfaceVariant = PaperSurfaceVariantLight,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLow = PaperSurfaceContainerLowLight,
    surfaceContainer = PaperSurfaceContainerLight,
    surfaceContainerHigh = PaperSurfaceContainerHighLight,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = CrimsonError,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3E1202),
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = TerracottaOnContainerDark,
    secondary = Color(0xFFB7C6DA),
    onSecondary = Color(0xFF1A2433),
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = SlateOnContainerDark,
    tertiary = Color(0xFF8FB0FF),
    onTertiary = Color(0xFF0A2264),
    tertiaryContainer = CobaltContainerDark,
    onTertiaryContainer = CobaltOnContainerDark,
    background = DeskBackgroundDark,
    onBackground = InkOnDeskDark,
    surface = DeskSurfaceDark,
    onSurface = InkOnDeskDark,
    surfaceVariant = DeskSurfaceVariantDark,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLow = DeskSurfaceContainerLowDark,
    surfaceContainer = DeskSurfaceContainerDark,
    surfaceContainerHigh = DeskSurfaceContainerHighDark,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = CrimsonErrorDark,
    onError = Color(0xFF690005),
)

val FolioShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FolioPDFTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = FolioShapes,
        content = content
    )
}
