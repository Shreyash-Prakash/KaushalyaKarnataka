package com.sjc.kaushalyakarnataka.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = KarnatakaGreen,
    onPrimary = CardLight,
    secondary = KarnatakaGold,
    onSecondary = SurfaceDark,
    tertiary = KarnatakaRed,
    background = SurfaceLight,
    surface = CardLight
)

private val DarkColors = darkColorScheme(
    primary = KarnatakaGold,
    onPrimary = SurfaceDark,
    secondary = KarnatakaGreen,
    onSecondary = CardLight,
    tertiary = KarnatakaRed,
    background = SurfaceDark,
    surface = CardDark
)

@Composable
fun KaushalyaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
