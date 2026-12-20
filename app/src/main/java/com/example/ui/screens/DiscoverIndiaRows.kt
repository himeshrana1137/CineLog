package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DiscoverLanguages
import com.example.data.model.DiscoverRowId
import com.example.data.model.DiscoverRowState
import com.example.data.model.DiscoverSortOption
import com.example.data.model.MovieSummary
import com.example.data.model.WatchProvidersRegion
import com.example.data.model.WatchedMovie
import com.example.ui.components.DiscoverMovieCard
import com.example.ui.theme.CineTheme

@Composable
internal fun DiscoverLanguageChipsBar(
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowState = rememberLazyListState()
    Box(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = rowState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(end = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("discover_language_chips_row"),
        ) {
            items(DiscoverLanguages.OPTIONS, key = { it.code }) { option ->
                val isSelected = selectedLanguage.equals(option.code, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val next = if (isSelected && option.code != DiscoverLanguages.ALL) {
                            DiscoverLanguages.ALL
                        } else {
                            option.code
                        }
                        onLanguageSelected(next)
                    },
                    label = {
                        Text(
                            text = option.label,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("discover_lang_chip_${option.code}"),
                )
            }
        }
        if (rowState.canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(24.dp)
                    .height(40.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background)
                        )
                    )
            )
        }
    }
}

@Composable
internal fun DiscoverSortRow(
    selectedSortOption: DiscoverSortOption,
    onSortOptionSelected: (DiscoverSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("discover_sort_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.discover_sort_by),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            items(DiscoverSortOption.entries, key = { it.key }) { option ->
                FilterChip(
                    selected = selectedSortOption == option,
                    onClick = { onSortOptionSelected(option) },
                    label = {
                        Text(
                            text = option.label,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("discover_sort_${option.key}"),
                )
            }
        }
    }
}

@Composable
internal fun DiscoverHorizontalMoviesRow(
    title: String,
    icon: ImageVector,
    items: List<MovieSummary>,
    watchedMap: Map<String, WatchedMovie>,
    watchProvidersCache: Map<String, WatchProvidersRegion>,
    pendingToggleKeys: Set<String>,
    onMovieClick: (MovieSummary) -> Unit,
    onToggleWatched: (MovieSummary) -> Unit,
    testTag: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DiscoverRowHeader(
            title = title,
            icon = icon,
            subtitle = subtitle,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(
                items = items,
                key = { "${testTag}_${it.uniqueKey}" },
            ) { movie ->
                val watchedEntry = watchedMap[movie.uniqueKey]
                DiscoverMovieCard(
                    movie = movie,
                    isWatched = watchedEntry != null,
                    isToggling = pendingToggleKeys.contains(movie.uniqueKey),
                    userRating = watchedEntry?.userRating ?: 0,
                    providers = watchProvidersCache[movie.uniqueKey],
                    onCardClick = { onMovieClick(movie) },
                    onToggleWatched = { onToggleWatched(movie) },
                    compact = true,
                    modifier = Modifier.width(136.dp),
                )
            }
        }
    }
}

@Composable
internal fun IndiaDiscoverRowSection(
    rowId: DiscoverRowId,
    state: DiscoverRowState,
    watchedMap: Map<String, WatchedMovie>,
    watchProvidersCache: Map<String, WatchProvidersRegion>,
    pendingToggleKeys: Set<String>,
    onAppear: (DiscoverRowId) -> Unit,
    onRetry: (DiscoverRowId) -> Unit,
    onMovieClick: (MovieSummary) -> Unit,
    onToggleWatched: (MovieSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(rowId) {
        onAppear(rowId)
    }

    // Hide any India row that successfully loads fewer than 3 items.
    if (state is DiscoverRowState.Success && state.items.size < MIN_INDIA_ROW_ITEMS) {
        return
    }

    val icon = rowIconFor(rowId)
    when (state) {
        is DiscoverRowState.Idle,
        is DiscoverRowState.Loading,
        -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("india_row_loading_${rowId.key}"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DiscoverRowHeader(title = rowId.title, icon = icon)
                CompactSkeletonRow()
            }
        }

        is DiscoverRowState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("india_row_error_${rowId.key}"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DiscoverRowHeader(title = rowId.title, icon = icon)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = CineTheme.extraColors.warning,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = state.message.ifBlank { stringResource(R.string.discover_row_error) },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TextButton(
                            onClick = { onRetry(rowId) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("india_row_retry_${rowId.key}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.discover_retry_button),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }

        is DiscoverRowState.Success -> {
            DiscoverHorizontalMoviesRow(
                title = rowId.title,
                icon = icon,
                items = state.items,
                watchedMap = watchedMap,
                watchProvidersCache = watchProvidersCache,
                pendingToggleKeys = pendingToggleKeys,
                onMovieClick = onMovieClick,
                onToggleWatched = onToggleWatched,
                testTag = "india_row_${rowId.key}",
                subtitle = if (state.isOfflineData) stringResource(R.string.discover_offline_data_label) else null,
                modifier = modifier,
            )
        }
    }
}

@Composable
internal fun CompactSkeletonRow(
    count: Int = 4,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false,
        modifier = modifier.fillMaxWidth(),
    ) {
        items(count) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.width(136.dp),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .background(CineTheme.extraColors.shimmerBase),
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(12.dp)
                                .background(
                                    color = CineTheme.extraColors.shimmerHighlight,
                                    shape = RoundedCornerShape(4.dp),
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(10.dp)
                                .background(
                                    color = CineTheme.extraColors.shimmerBase,
                                    shape = RoundedCornerShape(4.dp),
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverRowHeader(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = CineTheme.extraColors.warning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun rowIconFor(rowId: DiscoverRowId): ImageVector = when (rowId) {
    DiscoverRowId.TRENDING_IN_INDIA -> Icons.Rounded.LocalFireDepartment
    DiscoverRowId.IN_THEATRES_IN_INDIA -> Icons.Rounded.Theaters
    DiscoverRowId.HINDI_SERIES_AND_SHOWS -> Icons.Rounded.LiveTv
    DiscoverRowId.SOUTH_INDIAN_CINEMA -> Icons.Rounded.Movie
    DiscoverRowId.GUJARATI -> Icons.Rounded.Movie
    DiscoverRowId.POPULAR_ON_INDIAN_OTT -> Icons.Rounded.SmartDisplay
}

private const val MIN_INDIA_ROW_ITEMS = 3
