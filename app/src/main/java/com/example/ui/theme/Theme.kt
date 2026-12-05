package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ResguardaSemanticColors(
    val navyHeader: Color,
    val navyAccent: Color,
    val alertOrange: Color,
    val alertOrangeContainer: Color,
    val emergencyRed: Color,
    val emergencyRedContainer: Color,
    val safeGreen: Color,
    val safeGreenContainer: Color,
    val safeTeal: Color,
    val safeTealContainer: Color,
    val blueprintBg: Color,
    val blueprintGrid: Color,
    val blueprintWall: Color
)

val LocalResguardaColors = staticCompositionLocalOf {
    ResguardaSemanticColors(
        navyHeader = NavyDeep,
        navyAccent = NavyRoyal,
        alertOrange = AlertOrange,
        alertOrangeContainer = AlertOrangeLight,
        emergencyRed = EmergencyRed,
        emergencyRedContainer = EmergencyRedLight,
        safeGreen = SafeEmerald,
        safeGreenContainer = SafeEmeraldLight,
        safeTeal = SafeTeal,
        safeTealContainer = SafeTealLight,
        blueprintBg = Color(0xFFEFF6FF),
        blueprintGrid = Color(0xFFBFDBFE),
        blueprintWall = NavyDeep
    )
}

private val LightColorScheme = lightColorScheme(
    primary = NavyRoyal,
    onPrimary = PureWhite,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = NavyDeep,
    secondary = AlertOrange,
    onSecondary = PureWhite,
    secondaryContainer = AlertOrangeLight,
    onSecondaryContainer = AlertOrangeDark,
    tertiary = SafeTeal,
    onTertiary = PureWhite,
    tertiaryContainer = SafeTealLight,
    onTertiaryContainer = NavyDeep,
    error = EmergencyRed,
    onError = PureWhite,
    errorContainer = EmergencyRedLight,
    onErrorContainer = EmergencyRedDark,
    background = OffWhiteBackground,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceMutedLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    outlineVariant = Color(0xFFE2E8F0)
)

private val DarkColorScheme = darkColorScheme(
    primary = NavyRoyalLight,
    onPrimary = PureWhite,
    primaryContainer = NavyRoyal,
    onPrimaryContainer = PureWhite,
    secondary = AlertOrange,
    onSecondary = PureWhite,
    secondaryContainer = AlertOrangeDark,
    onSecondaryContainer = Color(0xFFFED7AA),
    tertiary = SafeTeal,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFF134E4A),
    onTertiaryContainer = Color(0xFFCCFBF1),
    error = EmergencyRed,
    onError = PureWhite,
    errorContainer = EmergencyRedDark,
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1E293B)
)

private val ResguardaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ResguardaRDTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        ResguardaSemanticColors(
            navyHeader = NavyDeep,
            navyAccent = NavyRoyalLight,
            alertOrange = AlertOrange,
            alertOrangeContainer = AlertOrangeDark,
            emergencyRed = EmergencyRed,
            emergencyRedContainer = EmergencyRedDark,
            safeGreen = SafeEmerald,
            safeGreenContainer = SafeEmeraldDark,
            safeTeal = SafeTeal,
            safeTealContainer = Color(0xFF134E4A),
            blueprintBg = Color(0xFF0F172A),
            blueprintGrid = Color(0xFF1E3A8A),
            blueprintWall = Color(0xFFE2E8F0)
        )
    } else {
        ResguardaSemanticColors(
            navyHeader = NavyDeep,
            navyAccent = NavyRoyal,
            alertOrange = AlertOrange,
            alertOrangeContainer = AlertOrangeLight,
            emergencyRed = EmergencyRed,
            emergencyRedContainer = EmergencyRedLight,
            safeGreen = SafeEmerald,
            safeGreenContainer = SafeEmeraldLight,
            safeTeal = SafeTeal,
            safeTealContainer = SafeTealLight,
            blueprintBg = Color(0xFFEFF6FF),
            blueprintGrid = Color(0xFFBFDBFE),
            blueprintWall = NavyDeep
        )
    }

    CompositionLocalProvider(LocalResguardaColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ResguardaTypography,
            shapes = ResguardaShapes,
            content = content
        )
    }
}
