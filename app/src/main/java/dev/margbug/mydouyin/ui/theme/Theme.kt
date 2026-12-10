package dev.margbug.mydouyin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.margbug.mydouyin.data.ThemeMode

enum class AppMode(val label: String, val accent: Color) {
    DOUYIN("抖音", Color(0xFFFF2D55)),
    HONGGUO("红果短剧", Color(0xFFFF5E3A)),
    BILI("B站", Color(0xFF00A8E8))
}

@Immutable
data class CupertinoColors(
    val isDark: Boolean,
    val background: Color,
    val secondaryBackground: Color,
    val groupedBackground: Color,
    val cardBackground: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val separator: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val accent: Color,
    val systemBlue: Color = Color(0xFF0A84FF),
    val systemGreen: Color = Color(0xFF34C759),
    val systemOrange: Color = Color(0xFFFF9F0A),
    val systemRed: Color = Color(0xFFFF453A),
    val systemIndigo: Color = Color(0xFF5E5CE6),
    val systemPurple: Color = Color(0xFFBF5AF2)
)

private val DarkCupertino = CupertinoColors(
    isDark = true,
    background = Color(0xFF0A0A0A),
    secondaryBackground = Color(0xFF161618),
    groupedBackground = Color(0xFF0A0A0A),
    cardBackground = Color(0xFF1A1A1E),
    glassFill = Color(0xCC1C1C1E),
    glassBorder = Color(0x28FFFFFF),
    separator = Color(0x33545458),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0x99EBEBF5),
    tertiaryLabel = Color(0x4DEBEBF5),
    accent = Color(0xFFFF2D55)
)

private val LightCupertino = CupertinoColors(
    isDark = false,
    background = Color.White,
    secondaryBackground = Color(0xFFF5F5F7),
    groupedBackground = Color(0xFFF5F5F7),
    cardBackground = Color(0xFFF5F5F7),
    glassFill = Color(0xF2FFFFFF),
    glassBorder = Color(0x0F000000),
    separator = Color(0x12000000),
    label = Color(0xFF141416),
    secondaryLabel = Color(0xFF6E6E73),
    tertiaryLabel = Color(0xFF9A9AA0),
    accent = Color(0xFFFF2D55)
)

val LocalCupertinoColors = staticCompositionLocalOf { DarkCupertino }

private val CupertinoTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleSmall = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun MyDouyinTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    appMode: AppMode = AppMode.DOUYIN,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accent = appMode.accent
    val cupertino = (if (dark) DarkCupertino else LightCupertino).copy(accent = accent)
    val material = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent.copy(alpha = 0.85f),
            background = cupertino.background,
            surface = cupertino.cardBackground,
            surfaceVariant = Color(0xFF2C2C2E),
            onBackground = cupertino.label,
            onSurface = cupertino.label,
            onSurfaceVariant = cupertino.secondaryLabel,
            outline = cupertino.separator
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = accent.copy(alpha = 0.85f),
            background = cupertino.background,
            surface = cupertino.cardBackground,
            surfaceVariant = Color(0xFFF2F2F7),
            onBackground = cupertino.label,
            onSurface = cupertino.label,
            onSurfaceVariant = cupertino.secondaryLabel,
            outline = cupertino.separator
        )
    }
    CompositionLocalProvider(LocalCupertinoColors provides cupertino) {
        MaterialTheme(
            colorScheme = material,
            typography = CupertinoTypography,
            content = content
        )
    }
}
