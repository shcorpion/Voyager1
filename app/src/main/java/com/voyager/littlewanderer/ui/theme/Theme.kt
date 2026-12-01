package com.voyager.littlewanderer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Space = Color(0xFF080C18)
val SpaceCard = Color(0xFF101629)
val StarWhite = Color(0xFFF7F3E8)
val Muted = Color(0xFF929CAF)
val Mint = Color(0xFFA5E5CE)
val Gold = Color(0xFFF3C777)
val Lilac = Color(0xFFBCAFE9)

private val Colors = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF10251F),
    background = Space,
    onBackground = StarWhite,
    surface = SpaceCard,
    onSurface = StarWhite,
    surfaceVariant = Color(0xFF171E31),
    onSurfaceVariant = Muted,
    outline = Color(0xFF293249),
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.2.sp,
    ),
)

@Composable
fun VoyagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = AppTypography,
        content = content,
    )
}
