package com.gmvp.parayan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val GmvpLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = KumkumSecondary,
    onSecondary = Color.White,
    secondaryContainer = KumkumContainer,
    onSecondaryContainer = OnKumkumContainer,
    tertiary = BrassGold,
    onTertiary = Color.White,
    tertiaryContainer = BrassGoldSoft,
    onTertiaryContainer = BrassGoldDark,
    background = TempleCream,
    onBackground = TempleInk,
    surface = TempleCreamCard,
    onSurface = TempleInk,
    surfaceVariant = TempleSand,
    onSurfaceVariant = TempleMutedInk,
    outline = TempleOutline
)

private val GmvpDarkColorScheme = darkColorScheme(
    primary = SaffronBright,
    onPrimary = Color(0xFF2B1100),
    primaryContainer = Color(0xFF5D2A05),
    onPrimaryContainer = SaffronContainer,
    secondary = Color(0xFFFFB3B4),
    onSecondary = Color(0xFF440B12),
    secondaryContainer = KumkumSecondary,
    onSecondaryContainer = KumkumContainer,
    tertiary = Color(0xFFE7BA46),
    onTertiary = Color(0xFF3E2A00),
    tertiaryContainer = Color(0xFF5A3F00),
    onTertiaryContainer = BrassGoldSoft,
    background = TeakBackground,
    onBackground = TeakInk,
    surface = TeakSurface,
    onSurface = TeakInk,
    surfaceVariant = TeakSurfaceVariant,
    onSurfaceVariant = TeakMutedInk,
    outline = TeakOutline
)

val GmvpTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 23.sp,
        lineHeight = 31.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 27.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

@Composable
fun GmvpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GmvpDarkColorScheme else GmvpLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = GmvpTypography,
        content = content
    )
}
