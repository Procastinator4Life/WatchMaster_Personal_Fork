package com.pranshulgg.watchmaster.core.ui.theme

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import com.materialkolor.ktx.themeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The main colour of a TMDB backdrop, or null if it has no usable colour. */
@Composable
fun rememberArtworkColor(backdropPath: String?): Color? {
    val context = LocalContext.current
    var color by remember(backdropPath) { mutableStateOf<Color?>(null) }

    LaunchedEffect(backdropPath) {
        color = null
        if (backdropPath.isNullOrBlank()) return@LaunchedEffect

        color = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data("https://image.tmdb.org/t/p/w300$backdropPath")
                    .allowHardware(false)
                    .size(160, 90)
                    .build()

                context.imageLoader.execute(request).drawable
                    ?.toBitmap()
                    ?.let { pickColor(it) }
            }.getOrNull()
        }
    }

    return color
}

private fun pickColor(bitmap: Bitmap): Color? {
    // Ranked colours that suit UI theming, best first. Transparent means "nothing found".
    val candidates = bitmap.asImageBitmap()
        .themeColors(fallback = Color.Transparent)
        .filter { it != Color.Transparent }

    if (candidates.isEmpty()) return null

    // Faces make film stills orange. Prefer another colour when there is one.
    val hsl = FloatArray(3)
    val pick = candidates.firstOrNull { c ->
        ColorUtils.colorToHSL(c.toArgb(), hsl)
        !(hsl[0] in 8f..45f && hsl[1] < 0.75f)
    } ?: candidates.first()

    // Keep the hue, but make it a clear, lively mid-tone
    ColorUtils.colorToHSL(pick.toArgb(), hsl)
    val vivid = floatArrayOf(
        hsl[0],
        hsl[1].coerceAtLeast(0.6f),
        hsl[2].coerceIn(0.4f, 0.6f)
    )
    return Color(ColorUtils.HSLToColor(vivid))
}