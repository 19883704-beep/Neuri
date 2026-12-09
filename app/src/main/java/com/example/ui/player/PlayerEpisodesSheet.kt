package com.example.ui.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.model.EpisodeCarouselState
import com.example.core.model.VideoItem
import com.example.core.util.FormatUtils
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NetflixRed
import java.io.File

private val CarouselCardBg = Color(0xFF1A1A1A)
private val CarouselSubtleBorder = Color(0x1CFFFFFF)

@Composable
fun EpisodeCarouselSheetContent(
    carouselState: EpisodeCarouselState,
    accentColor: Color = NetflixRed,
    onSelectSeason: (Int?) -> Unit,
    onSelectEpisode: (VideoItem) -> Unit,
) {
    val visibleEpisodes = carouselState.visibleEpisodes
    val listState = rememberLazyListState()

    LaunchedEffect(visibleEpisodes, carouselState.currentVideoUri) {
        val activeIndex = visibleEpisodes.indexOfFirst { it.uri == carouselState.currentVideoUri }
        if (activeIndex >= 0) {
            listState.scrollToItem(activeIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Optional Season Selector Pills (only when series spans multiple seasons)
        if (carouselState.seasons.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SeasonChip(
                    label = "Todos",
                    selected = carouselState.selectedSeason == null,
                    accentColor = accentColor,
                    onClick = { onSelectSeason(null) },
                )
                carouselState.seasons.forEach { season ->
                    SeasonChip(
                        label = "Temporada $season",
                        selected = carouselState.selectedSeason == season,
                        accentColor = accentColor,
                        onClick = { onSelectSeason(season) },
                    )
                }
            }
        }

        if (visibleEpisodes.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                shape = RoundedCornerShape(10.dp),
                color = CarouselCardBg,
                border = BorderStroke(1.dp, CarouselSubtleBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "No hay capítulos vinculados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }
        } else {
            LazyRow(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("episodes_carousel_row"),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(
                    items = visibleEpisodes,
                    key = { _, item -> item.uri },
                ) { index, episode ->
                    val isCurrent = episode.uri == carouselState.currentVideoUri
                    NetflixEpisodeCarouselCard(
                        episode = episode,
                        index = index,
                        isCurrent = isCurrent,
                        accentColor = accentColor,
                        onClick = { onSelectEpisode(episode) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NetflixEpisodeCarouselCard(
    episode: VideoItem,
    index: Int,
    isCurrent: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val epTag = buildString {
        episode.seasonNumber?.let { append("T$it · ") }
        append("E${episode.episodeNumber ?: (index + 1)}")
    }
    val model: File? = episode.thumbnailPath
        ?.takeIf { it.isNotBlank() }
        ?.let { File(it) }
        ?.takeIf { it.exists() && it.length() > 0L }

    Surface(
        modifier = Modifier
            .width(228.dp)
            .sizeIn(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("episode_carousel_card_$index"),
        shape = RoundedCornerShape(10.dp),
        color = if (isCurrent) {
            Color(
                red = 0.11f + accentColor.red * 0.13f,
                green = 0.11f + accentColor.green * 0.13f,
                blue = 0.11f + accentColor.blue * 0.13f,
                alpha = 1f,
            )
        } else {
            CarouselCardBg
        },
        border = BorderStroke(
            width = if (isCurrent) 1.5.dp else 1.dp,
            color = if (isCurrent) accentColor else CarouselSubtleBorder,
        ),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color(0xFF0E0E0E)),
            ) {
                if (model != null) {
                    AsyncImage(
                        model = model,
                        contentDescription = episode.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.20f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(28.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.55f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.82f),
                            ),
                        ),
                )

                // Episode tag top-left
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = if (isCurrent) accentColor else Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                ) {
                    Text(
                        text = epTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }

                // Active / Play center badge
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent) accentColor.copy(alpha = 0.90f) else Color.Black.copy(alpha = 0.54f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = if (isCurrent) "Reproduciendo" else "Reproducir capítulo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }

                // Duration bottom-right
                if (episode.durationMs > 0L) {
                    Text(
                        text = FormatUtils.formatDuration(episode.durationMs),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                    )
                }

                // Watch progress bar at bottom edge of thumbnail
                if (episode.progressFraction > 0.02f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(episode.progressFraction)
                                .height(3.dp)
                                .background(accentColor),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                }
            }
        }
    }
}

@Composable
private fun SeasonChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (selected) accentColor.copy(alpha = 0.22f) else CarouselCardBg,
            border = BorderStroke(1.dp, if (selected) accentColor else CarouselSubtleBorder),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else InkSecondary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}
