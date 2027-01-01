package com.pranshulgg.watchmaster.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme


val LocalStatusColors = staticCompositionLocalOf {
    MediaStatusColors(
        success = MediaStatusColor(Color(0xFF16520E), Color(0xFFB1F49D)),
        pending = MediaStatusColor(Color(0xFFD4D4D4), Color(0xFF000000)),
        warning = MediaStatusColor(Color(0xFF5D4200), Color(0xFFFFDEA4)),
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WatchMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    seedColor: Color = Color.Green,
    themeVariantType: ThemeVariantType,
    dynamicColor: Boolean = false,
    applySystemUi: Boolean = true,
    artworkTint: Color? = null,
    paletteStyleOverride: PaletteStyle? = null,
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> {
            rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = darkTheme,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
                style = paletteStyleOverride ?: themeVariantType.paletteStyle,
            )
        }
    }

    val colorScheme = if (artworkTint != null) {
        baseScheme.withArtworkTint(artworkTint, darkTheme)
    } else {
        baseScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        if (applySystemUi) {
            SideEffect {
                val window = (view.context as Activity).window
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                    !darkTheme
            }
        }
    }

    val statusColors = if (darkTheme) {
        MediaStatusColors(
            success = MediaStatusColor(Color(0xFF16520E), Color(0xFFB1F49D)),
            pending = MediaStatusColor(Color(0xFFD4D4D4), Color(0xFF000000)),
            warning = MediaStatusColor(Color(0xFF5D4200), Color(0xFFFFDEA4)),
        )
    } else {
        MediaStatusColors(
            success = MediaStatusColor(Color(0xFFC4F18C), Color(0xFF304F00)),
            pending = MediaStatusColor(Color(0xFF3B3B3B), Color(0xFFFFFFFF)),
            warning = MediaStatusColor(Color(0xFFFFDEA4), Color(0xFF5D4200)),
        )
    }


    CompositionLocalProvider(
        LocalStatusColors provides statusColors
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            motionScheme = MotionScheme.expressive(),
            content = content
        )
    }

}

// Builds the background and surfaces from the artwork's hue, as clean deep shades in dark
// mode and soft pastels in light mode
private fun ColorScheme.withArtworkTint(tint: Color, dark: Boolean): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(tint.toArgb(), hsl)
    val hue = hsl[0]
    val saturation = hsl[1].coerceIn(0.4f, 0.7f)

    fun tone(lightness: Float) =
        Color(ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness)))

    return if (dark) {
        copy(
            background = tone(0.10f),
            surface = tone(0.10f),
            surfaceDim = tone(0.08f),
            surfaceBright = tone(0.22f),
            surfaceContainerLowest = tone(0.07f),
            surfaceContainerLow = tone(0.12f),
            surfaceContainer = tone(0.14f),
            surfaceContainerHigh = tone(0.17f),
            surfaceContainerHighest = tone(0.20f),
        )
    } else {
        copy(
            background = tone(0.96f),
            surface = tone(0.96f),
            surfaceDim = tone(0.88f),
            surfaceBright = tone(0.97f),
            surfaceContainerLowest = tone(0.99f),
            surfaceContainerLow = tone(0.95f),
            surfaceContainer = tone(0.93f),
            surfaceContainerHigh = tone(0.91f),
            surfaceContainerHighest = tone(0.89f),
        )
    }
}