package com.calendarioazulpixel.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import androidx.compose.ui.graphics.Color

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.calendarioazulpixel.data.local.PreferencesRepository
import com.calendarioazulpixel.domain.model.AppThemeColors
import com.calendarioazulpixel.domain.model.PredefinedThemesCatalog

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    secondary = BlueSecondary,
    tertiary = BlueLight,
    background = BackgroundLight,
    surface = SurfaceWhite,
    onPrimary = SurfaceWhite,
    onSecondary = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

// Opcional: Paleta oscura si más adelante deseas implementarla.
private val DarkColorScheme = darkColorScheme(
    primary = BlueSecondary,
    secondary = BlueLight,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E)
)

@Composable
fun CalendarioAzulTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    
    val themeType by repository.themeType.collectAsState(initial = "PREDESIGNED")
    val predesignedId by repository.predesignedThemeId.collectAsState(initial = "DEFAULT")
    val customJson by repository.customThemeColorsJson.collectAsState(initial = "")

    val activeAppColors = remember(themeType, predesignedId, customJson) {
        when (themeType) {
            "PREDESIGNED" -> PredefinedThemesCatalog.getById(predesignedId).colors
            "CUSTOM" -> AppThemeColors.fromJson(customJson)
            else -> PredefinedThemesCatalog.defaultTheme.colors
        }
    }

    val colorScheme = lightColorScheme(
        primary = activeAppColors.primary,
        secondary = activeAppColors.secondary,
        tertiary = activeAppColors.light,
        background = activeAppColors.background,
        surface = activeAppColors.surface,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = activeAppColors.textPrimary,
        onSurface = activeAppColors.textPrimary
    )
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = activeAppColors.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppColors provides activeAppColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
