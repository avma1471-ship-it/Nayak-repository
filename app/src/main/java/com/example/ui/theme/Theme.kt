package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = CyanOnPrimary,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = CyanOnContainerDark,
    secondary = CobaltSecondary,
    onSecondary = CobaltOnSecondary,
    secondaryContainer = CobaltContainerDark,
    onSecondaryContainer = CobaltOnContainerDark,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberOnContainerDark,
    background = LabBgDark,
    onBackground = LabTextPrimaryDark,
    surface = LabSurfaceDark,
    onSurface = LabTextPrimaryDark,
    surfaceVariant = LabSurfaceContainerDark,
    onSurfaceVariant = LabTextSecondaryDark,
    surfaceContainerLow = LabSurfaceDark,
    surfaceContainer = LabSurfaceContainerDark,
    surfaceContainerHigh = LabSurfaceHighDark,
    outline = LabOutlineDark,
    error = LabErrorDark
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = TealOnPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = TealOnContainerLight,
    secondary = CobaltSecondaryLight,
    onSecondary = TealOnPrimaryLight,
    secondaryContainer = CobaltContainerLight,
    onSecondaryContainer = CobaltOnContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = TealOnPrimaryLight,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = AmberOnContainerLight,
    background = LabBgLight,
    onBackground = LabTextPrimaryLight,
    surface = LabSurfaceLight,
    onSurface = LabTextPrimaryLight,
    surfaceVariant = LabSurfaceContainerLight,
    onSurfaceVariant = LabTextSecondaryLight,
    surfaceContainerLow = LabSurfaceLight,
    surfaceContainer = LabSurfaceContainerLight,
    surfaceContainerHigh = LabSurfaceHighLight,
    outline = LabOutlineLight
)

val ChemLabShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChemLabTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChemLabTypography,
        shapes = ChemLabShapes,
        content = content
    )
}
