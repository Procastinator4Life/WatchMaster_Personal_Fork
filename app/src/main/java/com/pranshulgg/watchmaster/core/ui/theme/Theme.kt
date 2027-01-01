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

import androidx.compose.ui.graphics.lerp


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

// Blends a tint from the artwork's hue into the scheme's own surfaces
private fun ColorScheme.withArtworkTint(tint: Color, dark: Boolean): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(tint.toArgb(), hsl)
    val hue = hsl[0]
    val saturation = hsl[1].coerceIn(0.3f, 0.55f)

    // 0 = the scheme's own surfaces, 1 = full artwork tint
    val strength = if (dark) 0.65f else 0.5f

    fun tone(lightness: Float) =
        Color(ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness)))

    fun mix(base: Color, lightness: Float) = lerp(base, tone(lightness), strength)

    val tinted = if (dark) {
        copy(
            background = mix(background, 0.10f),
            surface = mix(surface, 0.10f),
            surfaceDim = mix(surfaceDim, 0.08f),
            surfaceBright = mix(surfaceBright, 0.22f),
            surfaceContainerLowest = mix(surfaceContainerLowest, 0.07f),
            surfaceContainerLow = mix(surfaceContainerLow, 0.12f),
            surfaceContainer = mix(surfaceContainer, 0.14f),
            surfaceContainerHigh = mix(surfaceContainerHigh, 0.17f),
            surfaceContainerHighest = mix(surfaceContainerHighest, 0.20f),
        )
    } else {
        copy(
            background = mix(background, 0.96f),
            surface = mix(surface, 0.96f),
            surfaceDim = mix(surfaceDim, 0.88f),
            surfaceBright = mix(surfaceBright, 0.97f),
            surfaceContainerLowest = mix(surfaceContainerLowest, 0.99f),
            surfaceContainerLow = mix(surfaceContainerLow, 0.95f),
            surfaceContainer = mix(surfaceContainer, 0.93f),
            surfaceContainerHigh = mix(surfaceContainerHigh, 0.91f),
            surfaceContainerHighest = mix(surfaceContainerHighest, 0.89f),
        )
    }

    // Badges use the tertiary colours. Make them match the artwork instead of clashing.
    return tinted.copy(
        tertiary = tinted.primary,
        onTertiary = tinted.onPrimary,
        tertiaryContainer = tinted.primaryContainer,
        onTertiaryContainer = tinted.onPrimaryContainer,
    )
}