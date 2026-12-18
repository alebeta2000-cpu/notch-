package com.nothing.phone3.glyph.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NothingColors {
    val PureBlack = Color(0xFF000000)
    val SurfaceDark = Color(0xFF141417)
    val BorderHairline = Color(0xFF26262B)
    val OffWhite = Color(0xFFF4F4F5)
    val MutedGray = Color(0xFF9CA3AF)
    val NothingRed = Color(0xFFD71921)
}

private val NothingDarkColorScheme = darkColorScheme(
    primary = NothingColors.NothingRed,
    onPrimary = Color.White,
    background = NothingColors.PureBlack,
    onBackground = NothingColors.OffWhite,
    surface = NothingColors.SurfaceDark,
    onSurface = NothingColors.OffWhite,
    surfaceVariant = Color(0xFF1C1C21),
    onSurfaceVariant = NothingColors.MutedGray,
    outline = NothingColors.BorderHairline
)

private val NothingTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

@Composable
fun NothingPhone3Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NothingDarkColorScheme,
        typography = NothingTypography,
        content = content
    )
}
