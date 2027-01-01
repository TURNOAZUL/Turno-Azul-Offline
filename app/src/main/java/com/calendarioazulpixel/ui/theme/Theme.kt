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
    val overridesJson by repository.predesignedOverridesJson.collectAsState(initial = "{}")

    val activeAppColors = remember(themeType, predesignedId, customJson, overridesJson) {
        when (themeType) {
            "PREDESIGNED" -> {
                val base = PredefinedThemesCatalog.getById(predesignedId).colors
                val overrideStr = try {
                    val jsonObj = org.json.JSONObject(overridesJson)
                    jsonObj.optString(predesignedId, "")
                } catch (e: Exception) { "" }
                if (overrideStr.isNotBlank()) AppThemeColors.fromJson(overrideStr) else base
            }
            "CUSTOM" -> AppThemeColors.fromJson(customJson)
            else -> PredefinedThemesCatalog.defaultTheme.colors
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val statusBarColor = activeAppColors.primary
            val navBarColor = activeAppColors.navBarBg

            window.statusBarColor = statusBarColor.toArgb()
            window.navigationBarColor = navBarColor.toArgb()
            
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = statusBarColor.luminance() > 0.45f
            insetsController.isAppearanceLightNavigationBars = navBarColor.luminance() > 0.45f
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppColors provides activeAppColors) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}

private fun Color.luminance(): Float {
    val argb = toArgb()
    val r = (argb shr 16 and 0xFF) / 255f
    val g = (argb shr 8 and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    return 0.2126f * r + 0.7152f * g + 0.0722f * b
}
