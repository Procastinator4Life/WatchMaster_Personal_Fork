package com.pranshulgg.watchmaster.feature.tv.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pranshulgg.watchmaster.R
import com.pranshulgg.watchmaster.core.ui.components.Symbol
import com.pranshulgg.watchmaster.core.ui.components.media.MediaDetailsScreenHeader
import com.pranshulgg.watchmaster.core.ui.theme.ShapeRadius
import com.pranshulgg.watchmaster.data.getTvGenreNames
import com.pranshulgg.watchmaster.data.local.entity.SeasonEntity
import com.pranshulgg.watchmaster.data.local.entity.TvBundle
import com.pranshulgg.watchmaster.data.local.entity.WatchlistItemEntity
import androidx.compose.ui.platform.LocalConfiguration
import com.pranshulgg.watchmaster.core.prefs.DisplayPrefs

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TvHeroHeader(
    tv: TvBundle,
    watchlistItem: WatchlistItemEntity?,
    navController: NavController,
    isFinished: Boolean,
    seasonItem: SeasonEntity,
    userRating: Double? = 0.0,
    onUpdateRating: (Double) -> Unit,
    onRemoveRating: () -> Unit = {}
) {
    val genre = tv.genres
    val genreList = getTvGenreNames(genre.map { it.id })

    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val backdropHeight = if (isTablet) 480.dp else 460.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = "https://image.tmdb.org/t/p/original${watchlistItem?.backdropOverride ?: tv.backdropOverride ?: tv.backdrop_path}",
            contentDescription = tv.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(backdropHeight),
            contentScale = ContentScale.Crop,
            alignment = if (isTablet) Alignment.TopCenter else Alignment.Center
        )

        MediaDetailsScreenHeader(
            navController,
            isFinished,
            userRating,
            onUpdateRating = onUpdateRating,
            onRemoveRating = onRemoveRating,
            isTv = true,
            seasonUserRating = seasonItem.seasonUserRating
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.20f to Color.Transparent,
                            0.34f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.10f),
                            0.49f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.25f),
                            0.64f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
                            0.81f to MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f),
                            1.0f to MaterialTheme.colorScheme.surfaceContainer
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 6.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TV title
            Text(
                text = tv.name,
                style = MaterialTheme.typography.headlineMedium.copy(
                    shadow = Shadow(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        offset = Offset(2f, 2f),
                        blurRadius = 6f
                    )
                ),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                lineHeight = 30.sp,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Small gap between title and season/year
            Spacer(
                modifier = Modifier.height(2.dp)
            )

            // Season + release year
            Text(
                text = "${seasonItem.name} • ${seasonItem.airDate?.take(4) ?: "—"}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Slightly larger gap between season/year and badges
            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // Genre + rating badges
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    8.dp,
                    Alignment.CenterHorizontally
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                genreList.forEach { text ->
                    GenreChip(text)
                }

                val avgRating = watchlistItem?.avgRating
                if (avgRating != null && !DisplayPrefs.hideRatings) {
                    GenreChip("%.1f".format(avgRating), rating = true)
                }
            }
        }
    }
}

@Composable
private fun GenreChip(text: String, rating: Boolean = false) {
    val schemeColor = MaterialTheme.colorScheme

    Surface(
        color = if (rating) schemeColor.tertiary else schemeColor.tertiaryContainer,
        shape = if (rating) RoundedCornerShape(ShapeRadius.Small) else CircleShape
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(start = if (rating) 6.dp else 8.dp, end = 8.dp)
                .height(24.dp)
        ) {
            if (rating) {
                Symbol(R.drawable.star_24px, size = 16.dp, color = schemeColor.onTertiary)
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text,
                color = if (rating) schemeColor.onTertiary else schemeColor.onTertiaryContainer,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
