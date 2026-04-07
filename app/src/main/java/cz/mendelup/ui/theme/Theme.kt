package cz.mendelup.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PeaGreenPrimaryNight,
    onPrimary = OnPrimaryDark,
    primaryContainer = PeaGreenContainerDark,
    onPrimaryContainer = PeaGreenPrimaryLight,
    secondary = PeaGreenSecondaryNight,
    onSecondary = OnPrimaryDark,
    secondaryContainer = Color(0xFF3E4A32),
    onSecondaryContainer = PeaGreenSecondaryNight,
    tertiary = PeaGreenTertiary,
    onTertiary = Color(0xFF1E2000),
    tertiaryContainer = Color(0xFF3D4100),
    onTertiaryContainer = Color(0xFFE5EA7A),
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFC4C8BA),
    error = ErrorColorDark,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = ErrorColorDark,
    outline = Color(0xFF8E9285),
    outlineVariant = Color(0xFF44483E),
    inverseSurface = Color(0xFFE3E3DC),
    inverseOnSurface = Color(0xFF303030),
    inversePrimary = PeaGreenPrimary,
    surfaceTint = PeaGreenPrimaryNight
)

private val LightColorScheme = lightColorScheme(
    primary = PeaGreenPrimary,
    onPrimary = OnPrimaryLight,
    primaryContainer = PeaGreenContainer,
    onPrimaryContainer = Color(0xFF102000),
    secondary = PeaGreenSecondary,
    onSecondary = OnPrimaryLight,
    secondaryContainer = Color(0xFFD7F0B2),
    onSecondaryContainer = Color(0xFF131F00),
    tertiary = PeaGreenTertiary,
    onTertiary = Color(0xFF1E2000),
    tertiaryContainer = Color(0xFFF2F7B0),
    onTertiaryContainer = Color(0xFF1A1D00),
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF44483E),
    error = ErrorColor,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF74796D),
    outlineVariant = Color(0xFFC4C8BA),
    inverseSurface = Color(0xFF2F312C),
    inverseOnSurface = Color(0xFFF1F1EA),
    inversePrimary = PeaGreenPrimaryLight,
    surfaceTint = PeaGreenPrimary
)

@Composable
fun MendelUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
