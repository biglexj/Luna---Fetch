package com.biglexj.lunafetch.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

enum class ThemeMode { System, Light, Dark }

enum class AppTheme(val label: String) {
    Aurora("Aurora"),
    Classic("Clásico"),
}

/** Tema efectivo en pantalla (claro u oscuro) para que la UI pueda reflejarlo. */
val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
expect fun platformDynamicColorScheme(useDarkTheme: Boolean): ColorScheme?

private val LunaLightColors = lightColorScheme(
    primary = Color(0xFF00796B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00201B),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2F1),
    onSecondaryContainer = Color(0xFF00201B),
    tertiary = Color(0xFF0288D1),
    tertiaryContainer = Color(0xFFE1F5FE),
    onTertiaryContainer = Color(0xFF001F2D),
    background = Color(0xFFF6FBF9),
    onBackground = Color(0xFF141E1C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141E1C),
    surfaceVariant = Color(0xFFEEF6F4),
    onSurfaceVariant = Color(0xFF455450),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF70827D),
    outlineVariant = Color(0xFFD4E3DF),
    // Roles de contenedor con matiz teal: sin esto Material usa su gris lavanda por defecto.
    surfaceBright = Color(0xFFF6FBF9),
    surfaceDim = Color(0xFFDCE6E3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5F3),
    surfaceContainer = Color(0xFFE9F0EE),
    surfaceContainerHigh = Color(0xFFE2EAE7),
    surfaceContainerHighest = Color(0xFFDCE4E1),
)

private val LunaDarkColors = darkColorScheme(
    primary = Color(0xFF00E5C1),
    onPrimary = Color(0xFF00372E),
    primaryContainer = Color(0xFF004D42),
    onPrimaryContainer = Color(0xFF80F7E4),
    secondary = Color(0xFF80D8C8),
    onSecondary = Color(0xFF00372E),
    secondaryContainer = Color(0xFF223835),
    onSecondaryContainer = Color(0xFFCCE8E1),
    tertiary = Color(0xFF82CFFF),
    tertiaryContainer = Color(0xFF004C6D),
    onTertiaryContainer = Color(0xFFC7E7FF),
    background = Color(0xFF0D1415),
    onBackground = Color(0xFFE1E8E6),
    surface = Color(0xFF141E20),
    onSurface = Color(0xFFE1E8E6),
    surfaceVariant = Color(0xFF1C2B2E),
    onSurfaceVariant = Color(0xFFB5C4C0),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF50615D),
    outlineVariant = Color(0xFF263639),
    surfaceBright = Color(0xFF343C3D),
    surfaceDim = Color(0xFF0D1415),
    surfaceContainerLowest = Color(0xFF080E0F),
    surfaceContainerLow = Color(0xFF182123),
    surfaceContainer = Color(0xFF1C2628),
    surfaceContainerHigh = Color(0xFF263033),
    surfaceContainerHighest = Color(0xFF313B3D),
    inverseSurface = Color(0xFF313B3D),
    inverseOnSurface = Color(0xFFE1E8E6),
)

private val LunaClassicLightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF0EA5E9),
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF082F49),
    background = Color(0xFFF8FAFF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEEF2FF),
    onSurfaceVariant = Color(0xFF475569),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1),
    surfaceBright = Color(0xFFF8FAFF),
    surfaceDim = Color(0xFFE2E8F0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5FE),
    surfaceContainer = Color(0xFFE8EEFC),
    surfaceContainerHigh = Color(0xFFDFE7F9),
    surfaceContainerHighest = Color(0xFFD5DFF5),
)

private val LunaClassicDarkColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFF38BDF8),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = Color(0xFF0B0F19),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111726),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF283548),
    surfaceBright = Color(0xFF283548),
    surfaceDim = Color(0xFF0B0F19),
    surfaceContainerLowest = Color(0xFF070A12),
    surfaceContainerLow = Color(0xFF131A2B),
    surfaceContainer = Color(0xFF182238),
    surfaceContainerHigh = Color(0xFF1F2C48),
    surfaceContainerHighest = Color(0xFF273658),
    inverseSurface = Color(0xFF273658),
    inverseOnSurface = Color(0xFFF1F5F9),
)

private val LunaShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
)



@Composable
fun rememberDynamicSystemInDarkTheme(): Boolean {
    val composeSystemDark = isSystemInDarkTheme()
    val platformDark = isPlatformInDarkTheme()
    var isDarkState by remember(composeSystemDark, platformDark) {
        mutableStateOf(platformDark ?: composeSystemDark)
    }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1_000)
            val currentPlatform = isPlatformInDarkTheme()
            if (currentPlatform != null && isDarkState != currentPlatform) {
                isDarkState = currentPlatform
            }
        }
    }
    return isDarkState
}

@Composable
fun LunaFetchTheme(
    mode: ThemeMode,
    appTheme: AppTheme = AppTheme.Aurora,
    content: @Composable () -> Unit,
) {
    val systemInDark = rememberDynamicSystemInDarkTheme()
    val dark = when (mode) {
        ThemeMode.System -> systemInDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val colors = when (appTheme) {
        AppTheme.Aurora -> platformDynamicColorScheme(dark) ?: if (dark) LunaDarkColors else LunaLightColors
        AppTheme.Classic -> if (dark) LunaClassicDarkColors else LunaClassicLightColors
    }
    CompositionLocalProvider(LocalIsDarkTheme provides dark) {
        MaterialTheme(colorScheme = colors, shapes = LunaShapes, content = content)
    }
}
