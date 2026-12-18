package com.example.ui.theme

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
    primary = KeroTealDark,
    onPrimary = Color(0xFF00382D),
    primaryContainer = Color(0xFF135043),
    onPrimaryContainer = Color(0xFFD3F2E7),
    secondary = Color(0xFFE9B3DF),
    onSecondary = Color(0xFF4C1043),
    secondaryContainer = Color(0xFF6A1E5C),
    onSecondaryContainer = Color(0xFFFAD8F2),
    tertiary = KeroGold,
    background = KeroDarkBg,
    surface = KeroDarkSurface,
    onBackground = KeroDarkText,
    onSurface = KeroDarkText,
    surfaceVariant = Color(0xFF23322E),
    onSurfaceVariant = Color(0xFFB4C8C1)
)

private val LightColorScheme = lightColorScheme(
    primary = KeroTealPrimary,
    onPrimary = KeroTealOnPrimary,
    primaryContainer = KeroTealContainer,
    onPrimaryContainer = KeroTealOnContainer,
    secondary = MitaPurple,
    onSecondary = Color.White,
    secondaryContainer = MitaPurpleContainer,
    onSecondaryContainer = MitaPurpleOnContainer,
    tertiary = KeroGold,
    background = KeroMintBg,
    surface = Color.White,
    onBackground = KeroTextDark,
    onSurface = KeroTextDark,
    surfaceVariant = KeroSurfaceVariant,
    onSurfaceVariant = KeroTextMedium
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent Kero branding by default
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
        content = content
    )
}
