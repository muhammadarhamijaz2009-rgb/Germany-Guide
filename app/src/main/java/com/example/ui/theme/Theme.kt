package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = InkObsidian,
    onPrimary = Color.White,
    primaryContainer = ParchmentSurfaceVariant,
    onPrimaryContainer = InkObsidian,
    secondary = WarmGold,
    onSecondary = Color.White,
    secondaryContainer = WarmGoldContainer,
    onSecondaryContainer = InkObsidian,
    tertiary = HeritageCrimson,
    onTertiary = Color.White,
    tertiaryContainer = HeritageCrimsonContainer,
    onTertiaryContainer = HeritageCrimson,
    background = ParchmentBackground,
    onBackground = InkObsidian,
    surface = ParchmentSurface,
    onSurface = InkObsidian,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkTextMuted,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant,
    error = HeritageCrimson,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = WarmGoldLight,
    onPrimary = InkObsidian,
    primaryContainer = WarmGoldContainerDark,
    onPrimaryContainer = CreamText,
    secondary = WarmGold,
    onSecondary = InkObsidian,
    secondaryContainer = SlateSurfaceVariantDark,
    onSecondaryContainer = CreamText,
    tertiary = HeritageCrimsonSoft,
    onTertiary = Color.White,
    tertiaryContainer = HeritageCrimsonContainerDark,
    onTertiaryContainer = CreamText,
    background = SlateBackgroundDark,
    onBackground = CreamText,
    surface = SlateSurfaceDark,
    onSurface = CreamText,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = CreamTextMuted,
    outline = SlateOutlineDark,
    outlineVariant = SlateOutlineVariantDark,
    error = HeritageCrimsonSoft,
    onError = InkObsidian,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val EnglishTypography by lazy { buildAppTypography(isUrdu = false) }
private val UrduTypography by lazy { buildAppTypography(isUrdu = true) }

@Composable
fun GermanyGuideTheme(
    isUrdu: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = if (isUrdu) UrduTypography else EnglishTypography

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
