package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.DiscoverRegion
import com.example.data.model.DiscoverRowId
import com.example.data.model.DiscoverRowState
import com.example.data.model.DiscoverSortOption
import com.example.data.model.LanguageBrowseState
import com.example.data.model.LanguageChipCount
import com.example.data.model.MovieSummary
import com.example.data.model.WatchProvidersRegion
import com.example.data.model.WatchedMovie
import com.example.ui.DiscoverMediaFilter
import com.example.ui.DiscoverUiState
import com.example.ui.components.CineEmptyState
import com.example.ui.components.ConfigureDialogSystemBars
import com.example.ui.components.DiscoverMovieCard
import com.example.ui.components.MovieSkeletonCard
import com.example.ui.theme.CineTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedMediaFilter: DiscoverMediaFilter,
    onMediaFilterSelected: (DiscoverMediaFilter) -> Unit,
    languageChips: List<LanguageChipCount>,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    discoverState: DiscoverUiState,
    filteredMovies: List<MovieSummary>,
    watchedMap: Map<String, WatchedMovie>,
    watchProvidersCache: Map<String, WatchProvidersRegion>,
    pendingToggleKeys: Set<String>,
    columnsCount: Int,
    onMovieClick: (MovieSummary) -> Unit,
    onToggleWatched: (MovieSummary) -> Unit,
    onRetry: () -> Unit,
    discoverRegion: DiscoverRegion = DiscoverRegion.INDIA,
    indiaRowStates: Map<DiscoverRowId, DiscoverRowState> = emptyMap(),
    onLoadIndiaRow: (DiscoverRowId) -> Unit = {},
    onRetryIndiaRow: (DiscoverRowId) -> Unit = {},
    selectedSortOption: DiscoverSortOption = DiscoverSortOption.POPULAR,
    onSortOptionSelected: (DiscoverSortOption) -> Unit = {},
    languageBrowseState: LanguageBrowseState = LanguageBrowseState(),
    onLoadNextLanguagePage: () -> Unit = {},
    onRetryLanguageBrowse: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showLanguageSheet by remember { mutableStateOf(false) }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listBottomPadding = 96.dp + navBarBottom
    val trimmedQuery = searchQuery.trim()
    val isLanguageBrowseMode = trimmedQuery.isEmpty() &&
        !selectedLanguage.equals(DiscoverLanguages.ALL, ignoreCase = true)
    val isIndiaHomeMode = trimmedQuery.isEmpty() &&
        selectedLanguage.equals(DiscoverLanguages.ALL, ignoreCase = true) &&
        discoverRegion == DiscoverRegion.INDIA

    val selectedLanguageLabel = remember(selectedLanguage) {
        DiscoverLanguages.labelFor(selectedLanguage)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isLanguageBrowseMode) {
            val gridState = rememberLazyGridState()
            LaunchedEffect(
                gridState,
                languageBrowseState.items.size,
                languageBrowseState.hasMore,
                languageBrowseState.isLoadingMore,
            ) {
                snapshotFlow {
                    val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                    val total = gridState.layoutInfo.totalItemsCount
                    lastVisible to total
                }.collect { (lastVisible, total) ->
                    if (total > 0 && lastVisible >= total - 4 &&
                        languageBrowseState.hasMore &&
                        !languageBrowseState.isLoadingInitial &&
                        !languageBrowseState.isLoadingMore
                    ) {
                        onLoadNextLanguagePage()
                    }
                }
            }

            val mediaSuffix = when (selectedMediaFilter) {
                DiscoverMediaFilter.ALL -> ""
                DiscoverMediaFilter.MOVIES -> " MOVIES"
                DiscoverMediaFilter.TV_SHOWS -> " TV SHOWS"
            }
            val browseHeader = "${selectedLanguageLabel.uppercase()}$mediaSuffix • ${selectedSortOption.label.uppercase()}"

            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(columnsCount),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = listBottomPadding,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("discover_language_grid"),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "discover_filters_row") {
                    DiscoverMergedFilterRow(
                        selectedMediaFilter = selectedMediaFilter,
                        onMediaFilterSelected = onMediaFilterSelected,
                        selectedLanguage = selectedLanguage,
                        selectedLanguageLabel = selectedLanguageLabel,
                        hasLanguages = true,
                        onOpenLanguagePicker = { showLanguageSheet = true },
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }, key = "discover_language_chips") {
                    DiscoverLanguageChipsBar(
                        selectedLanguage = selectedLanguage,
                        onLanguageSelected = onLanguageSelected,
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }, key = "discover_sort_row") {
                    DiscoverSortRow(
                        selectedSortOption = selectedSortOption,
                        onSortOptionSelected = onSortOptionSelected,
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }, key = "language_browse_header") {
                    DiscoverSectionHeader(
                        title = browseHeader,
                        icon = Icons.Rounded.Language,
                        iconTint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }

                when {
                    languageBrowseState.isLoadingInitial -> {
                        items(6) {
                            MovieSkeletonCard()
                        }
                    }

                    languageBrowseState.errorMessage != null && languageBrowseState.items.isEmpty() -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "language_browse_error") {
                            DiscoverErrorCard(
                                message = if (languageBrowseState.isMissingApiKey) {
                                    stringResource(R.string.tmdb_key_banner_title)
                                } else {
                                    languageBrowseState.errorMessage
                                },
                                isMissingApiKey = languageBrowseState.isMissingApiKey,
                                isRetrying = false,
                                technicalDetails = if (languageBrowseState.isMissingApiKey) {
                                    stringResource(R.string.tmdb_key_banner_body)
                                } else {
                                    ""
                                },
                                onRetry = onRetryLanguageBrowse,
                            )
                        }
                    }

                    languageBrowseState.items.isEmpty() -> {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "language_browse_empty") {
                            CineEmptyState(
                                title = stringResource(R.string.discover_language_empty_title),
                                subtitle = stringResource(R.string.discover_language_empty_subtitle),
                                actionLabel = "Show All Languages",
                                onActionClick = { onLanguageSelected(DiscoverLanguages.ALL) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp),
                            )
                        }
                    }

                    else -> {
                        items(
                            items = languageBrowseState.items,
                            key = { "lang_${it.uniqueKey}" },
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
                            )
                        }

                        if (languageBrowseState.isLoadingMore) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "language_loading_more") {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp)
                                        .testTag("discover_language_loading_more"),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        strokeWidth = 2.5.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        } else if (languageBrowseState.errorMessage != null) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "language_more_error") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = languageBrowseState.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    TextButton(
                                        onClick = onRetryLanguageBrowse,
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(stringResource(R.string.discover_retry_button))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (isIndiaHomeMode) {
            val trendingHeader = when (selectedMediaFilter) {
                DiscoverMediaFilter.ALL -> stringResource(R.string.trending_all_week)
                DiscoverMediaFilter.MOVIES -> stringResource(R.string.trending_this_week)
                DiscoverMediaFilter.TV_SHOWS -> stringResource(R.string.trending_tv_week)
            }
            val isMissingKeyError = discoverState is DiscoverUiState.Error && discoverState.isMissingApiKey

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("discover_india_home_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = listBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "discover_filters_row") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DiscoverMergedFilterRow(
                            selectedMediaFilter = selectedMediaFilter,
                            onMediaFilterSelected = onMediaFilterSelected,
                            selectedLanguage = selectedLanguage,
                            selectedLanguageLabel = selectedLanguageLabel,
                            hasLanguages = true,
                            onOpenLanguagePicker = { showLanguageSheet = true },
                        )
                        DiscoverLanguageChipsBar(
                            selectedLanguage = selectedLanguage,
                            onLanguageSelected = onLanguageSelected,
                        )
                    }
                }

                if (discoverState is DiscoverUiState.Success && discoverState.isOfflineData) {
                    item(key = "discover_offline_data_banner") {
                        DiscoverOfflineDataBanner(
                            isRetrying = discoverState.isRetrying,
                            onRetry = onRetry,
                        )
                    }
                }

                // Existing Trending row first
                item(key = "discover_trending_row") {
                    when (discoverState) {
                        is DiscoverUiState.Loading -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DiscoverSectionHeader(
                                    title = trendingHeader,
                                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                )
                                CompactSkeletonRow()
                            }
                        }

                        is DiscoverUiState.Error -> {
                            DiscoverErrorCard(
                                message = if (discoverState.isMissingApiKey) {
                                    stringResource(R.string.tmdb_key_banner_title)
                                } else {
                                    stringResource(R.string.discover_error_message)
                                },
                                isMissingApiKey = discoverState.isMissingApiKey,
                                isRetrying = discoverState.isRetrying,
                                technicalDetails = if (discoverState.isMissingApiKey) {
                                    stringResource(R.string.tmdb_key_banner_body)
                                } else {
                                    discoverState.technicalDetails
                                },
                                onRetry = onRetry,
                            )
                        }

                        is DiscoverUiState.Success -> {
                            if (filteredMovies.isNotEmpty()) {
                                DiscoverHorizontalMoviesRow(
                                    title = trendingHeader,
                                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                    items = filteredMovies,
                                    watchedMap = watchedMap,
                                    watchProvidersCache = watchProvidersCache,
                                    pendingToggleKeys = pendingToggleKeys,
                                    onMovieClick = onMovieClick,
                                    onToggleWatched = onToggleWatched,
                                    testTag = "trending_row",
                                )
                            }
                        }
                    }
                }

                // India-focused horizontal rows right after Trending (lazy-loaded on scroll)
                if (!isMissingKeyError) {
                    items(
                        items = DiscoverRowId.entries,
                        key = { "india_row_${it.key}" },
                    ) { rowId ->
                        IndiaDiscoverRowSection(
                            rowId = rowId,
                            state = indiaRowStates[rowId] ?: DiscoverRowState.Idle,
                            watchedMap = watchedMap,
                            watchProvidersCache = watchProvidersCache,
                            pendingToggleKeys = pendingToggleKeys,
                            onAppear = onLoadIndiaRow,
                            onRetry = onRetryIndiaRow,
                            onMovieClick = onMovieClick,
                            onToggleWatched = onToggleWatched,
                        )
                    }
                }
            }
        } else when (discoverState) {
            is DiscoverUiState.Loading -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnsCount),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = listBottomPadding,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "discover_filters_row") {
                        DiscoverMergedFilterRow(
                            selectedMediaFilter = selectedMediaFilter,
                            onMediaFilterSelected = onMediaFilterSelected,
                            selectedLanguage = selectedLanguage,
                            selectedLanguageLabel = selectedLanguageLabel,
                            hasLanguages = true,
                            onOpenLanguagePicker = { showLanguageSheet = true },
                        )
                    }
                    if (trimmedQuery.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "discover_language_chips") {
                            DiscoverLanguageChipsBar(
                                selectedLanguage = selectedLanguage,
                                onLanguageSelected = onLanguageSelected,
                            )
                        }
                    }
                    items(6) {
                        MovieSkeletonCard()
                    }
                }
            }

            is DiscoverUiState.Error -> {
                var showDetails by remember(discoverState.technicalDetails) { mutableStateOf(false) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = listBottomPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "discover_filters_row") {
                        DiscoverMergedFilterRow(
                            selectedMediaFilter = selectedMediaFilter,
                            onMediaFilterSelected = onMediaFilterSelected,
                            selectedLanguage = selectedLanguage,
                            selectedLanguageLabel = selectedLanguageLabel,
                            hasLanguages = true,
                            onOpenLanguagePicker = { showLanguageSheet = true },
                        )
                    }
                    if (trimmedQuery.isEmpty()) {
                        item(key = "discover_language_chips") {
                            DiscoverLanguageChipsBar(
                                selectedLanguage = selectedLanguage,
                                onLanguageSelected = onLanguageSelected,
                            )
                        }
                    }
                    item(key = "discover_error_card_item") {
                        Surface(
                            color = if (discoverState.isMissingApiKey) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(
                                1.dp,
                                if (discoverState.isMissingApiKey) CineTheme.extraColors.warning.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .testTag("discover_error_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (discoverState.isMissingApiKey) {
                                            Icons.Rounded.Key
                                        } else {
                                            Icons.Rounded.WarningAmber
                                        },
                                        contentDescription = null,
                                        tint = if (discoverState.isMissingApiKey) CineTheme.extraColors.warning else MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = if (discoverState.isMissingApiKey) {
                                            stringResource(R.string.tmdb_key_banner_title)
                                        } else {
                                            stringResource(R.string.discover_error_message)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                if (discoverState.isMissingApiKey) {
                                    Text(
                                        text = stringResource(R.string.tmdb_key_banner_body),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Button(
                                    onClick = onRetry,
                                    enabled = !discoverState.isRetrying,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("retry_discover_button"),
                                ) {
                                    if (discoverState.isRetrying) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.discover_retrying_button),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.discover_retry_button),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }

                                if (discoverState.technicalDetails.isNotBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showDetails = !showDetails }
                                            .padding(horizontal = 4.dp)
                                            .testTag("discover_error_details_toggle"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.sync_details_toggle),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Icon(
                                            imageVector = if (showDetails) {
                                                Icons.Rounded.ExpandLess
                                            } else {
                                                Icons.Rounded.ExpandMore
                                            },
                                            contentDescription = if (showDetails) "Hide details" else "Show details",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    AnimatedVisibility(visible = showDetails) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = discoverState.technicalDetails,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .padding(12.dp)
                                                    .testTag("discover_error_details_text"),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is DiscoverUiState.Success -> {
                if (filteredMovies.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = listBottomPadding,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "discover_filters_row") {
                            DiscoverMergedFilterRow(
                                selectedMediaFilter = selectedMediaFilter,
                                onMediaFilterSelected = onMediaFilterSelected,
                                selectedLanguage = selectedLanguage,
                                selectedLanguageLabel = selectedLanguageLabel,
                                hasLanguages = languageChips.isNotEmpty(),
                                onOpenLanguagePicker = { showLanguageSheet = true },
                            )
                        }
                        if (discoverState.isOfflineData) {
                            item(key = "discover_offline_data_banner_empty") {
                                DiscoverOfflineDataBanner(
                                    isRetrying = discoverState.isRetrying,
                                    onRetry = onRetry,
                                )
                            }
                        }
                        item {
                            CineEmptyState(
                                title = stringResource(R.string.empty_search_title),
                                subtitle = stringResource(R.string.empty_search_subtitle),
                                actionLabel = if (selectedLanguage != "all") "Show All Languages"
                                else if (searchQuery.isNotEmpty()) stringResource(R.string.clear_search) else null,
                                onActionClick = {
                                    if (selectedLanguage != "all") onLanguageSelected("all")
                                    else if (searchQuery.isNotEmpty()) onSearchQueryChange("")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp),
                            )
                        }
                    }
                } else {
                    val trimmedQuery = searchQuery.trim()
                    val headerText = if (discoverState.isSearchResult && trimmedQuery.isNotEmpty()) {
                        "SEARCH RESULTS FOR \"${trimmedQuery.uppercase()}\""
                    } else if (discoverState.isSearchResult) {
                        stringResource(R.string.search_results_title)
                    } else {
                        when (discoverState.mediaFilter) {
                            DiscoverMediaFilter.ALL -> stringResource(R.string.trending_all_week)
                            DiscoverMediaFilter.MOVIES -> stringResource(R.string.trending_this_week)
                            DiscoverMediaFilter.TV_SHOWS -> stringResource(R.string.trending_tv_week)
                        }
                    }

                    val popularTvShows = remember(discoverState, filteredMovies) {
                        if (!discoverState.isSearchResult && discoverState.mediaFilter == DiscoverMediaFilter.ALL) {
                            filteredMovies.filter { it.isTv }.take(12)
                        } else {
                            emptyList()
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnsCount),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = listBottomPadding,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Single scrollable merged filter row: All | Movies | TV Shows | Language ▾
                        item(span = { GridItemSpan(maxLineSpan) }, key = "discover_filters_row") {
                            DiscoverMergedFilterRow(
                                selectedMediaFilter = selectedMediaFilter,
                                onMediaFilterSelected = onMediaFilterSelected,
                                selectedLanguage = selectedLanguage,
                                selectedLanguageLabel = selectedLanguageLabel,
                                hasLanguages = true,
                                onOpenLanguagePicker = { showLanguageSheet = true },
                            )
                        }
                        if (trimmedQuery.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "discover_language_chips") {
                                DiscoverLanguageChipsBar(
                                    selectedLanguage = selectedLanguage,
                                    onLanguageSelected = onLanguageSelected,
                                )
                            }
                        }

                        if (discoverState.isOfflineData) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "discover_offline_data_banner") {
                                DiscoverOfflineDataBanner(
                                    isRetrying = discoverState.isRetrying,
                                    onRetry = onRetry,
                                )
                            }
                        }

                        // "Popular TV Shows" horizontal carousel (compact horizontal posters 134dp wide)
                        if (popularTvShows.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "popular_tv_section") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("popular_tv_shows_section"),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    DiscoverSectionHeader(
                                        title = "POPULAR TV SHOWS",
                                        icon = Icons.Rounded.LiveTv,
                                        iconTint = MaterialTheme.colorScheme.primary,
                                    )

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        contentPadding = PaddingValues(end = 8.dp),
                                    ) {
                                        items(
                                            items = popularTvShows,
                                            key = { "pop_tv_${it.uniqueKey}" },
                                        ) { show ->
                                            val watchedEntry = watchedMap[show.uniqueKey]
                                            DiscoverMovieCard(
                                                movie = show,
                                                isWatched = watchedEntry != null,
                                                isToggling = pendingToggleKeys.contains(show.uniqueKey),
                                                userRating = watchedEntry?.userRating ?: 0,
                                                providers = watchProvidersCache[show.uniqueKey],
                                                onCardClick = { onMovieClick(show) },
                                                onToggleWatched = { onToggleWatched(show) },
                                                compact = true,
                                                modifier = Modifier.width(134.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(span = { GridItemSpan(maxLineSpan) }, key = "trending_header") {
                            DiscoverSectionHeader(
                                title = headerText,
                                icon = if (discoverState.isSearchResult) Icons.Rounded.Search else Icons.AutoMirrored.Rounded.TrendingUp,
                                iconTint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }

                        items(
                            items = filteredMovies,
                            key = { it.uniqueKey },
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
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLanguageSheet) {
        DiscoverLanguagePickerSheet(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = { code ->
                onLanguageSelected(code)
                showLanguageSheet = false
            },
            onDismiss = { showLanguageSheet = false },
        )
    }
}

@Composable
private fun DiscoverErrorCard(
    message: String,
    isMissingApiKey: Boolean,
    isRetrying: Boolean,
    technicalDetails: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDetails by remember(technicalDetails) { mutableStateOf(false) }
    Surface(
        color = if (isMissingApiKey) {
            MaterialTheme.colorScheme.surfaceVariant
        } else {
            MaterialTheme.colorScheme.errorContainer
        },
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            if (isMissingApiKey) CineTheme.extraColors.warning.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("discover_error_card"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (isMissingApiKey) Icons.Rounded.Key else Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = if (isMissingApiKey) CineTheme.extraColors.warning else MaterialTheme.colorScheme.error,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (isMissingApiKey && technicalDetails.isNotBlank()) {
                Text(
                    text = technicalDetails,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Button(
                onClick = onRetry,
                enabled = !isRetrying,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("retry_discover_button"),
            ) {
                if (isRetrying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.discover_retrying_button),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.discover_retry_button),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            if (!isMissingApiKey && technicalDetails.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDetails = !showDetails }
                        .padding(horizontal = 4.dp)
                        .testTag("discover_error_details_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sync_details_toggle),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = if (showDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showDetails) "Hide details" else "Show details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                AnimatedVisibility(visible = showDetails) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = technicalDetails,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(12.dp)
                                .testTag("discover_error_details_text"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverMergedFilterRow(
    selectedMediaFilter: DiscoverMediaFilter,
    onMediaFilterSelected: (DiscoverMediaFilter) -> Unit,
    selectedLanguage: String,
    selectedLanguageLabel: String,
    hasLanguages: Boolean,
    onOpenLanguagePicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowState = rememberLazyListState()
    Box(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = rowState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(end = 16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(DiscoverMediaFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = selectedMediaFilter == filter,
                    onClick = { onMediaFilterSelected(filter) },
                    label = {
                        Text(
                            text = filter.label,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    leadingIcon = when (filter) {
                        DiscoverMediaFilter.ALL -> null
                        DiscoverMediaFilter.MOVIES -> ({
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        })
                        DiscoverMediaFilter.TV_SHOWS -> ({
                            Icon(
                                imageVector = Icons.Rounded.LiveTv,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        })
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.testTag("discover_filter_${filter.name.lowercase()}"),
                )
            }

            if (hasLanguages || selectedLanguage != "all") {
                item(key = "discover_language_chip") {
                    val isLangActive = selectedLanguage != "all"
                    FilterChip(
                        selected = isLangActive,
                        onClick = onOpenLanguagePicker,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = selectedLanguageLabel,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Pick language",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("discover_language_chip"),
                    )
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscoverLanguagePickerSheet(
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("discover_language_sheet"),
    ) {
        ConfigureDialogSystemBars()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Browse by Language",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item(key = "lang_all") {
                    val isSelected = selectedLanguage.equals(DiscoverLanguages.ALL, ignoreCase = true)
                    LanguagePickerRowItem(
                        label = "All Languages",
                        count = 0,
                        isSelected = isSelected,
                        onClick = { onLanguageSelected(DiscoverLanguages.ALL) },
                        testTag = "discover_lang_all",
                    )
                }
                items(DiscoverLanguages.SELECTABLE_OPTIONS, key = { it.code }) { item ->
                    val isSelected = selectedLanguage.equals(item.code, ignoreCase = true)
                    LanguagePickerRowItem(
                        label = item.label,
                        count = 0,
                        isSelected = isSelected,
                        onClick = {
                            onLanguageSelected(if (isSelected) DiscoverLanguages.ALL else item.code)
                        },
                        testTag = "discover_lang_${item.code}",
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerRowItem(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (count > 0) "$label ($count)" else label,
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun DiscoverSectionHeader(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun DiscoverOfflineDataBanner(
    isRetrying: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CineTheme.extraColors.warning.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("discover_offline_data_banner"),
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
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = CineTheme.extraColors.warning,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.discover_offline_data_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = CineTheme.extraColors.warning,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onRetry,
                enabled = !isRetrying,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("discover_offline_retry_button"),
            ) {
                if (isRetrying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.discover_retrying_button),
                        maxLines = 1,
                        softWrap = false,
                    )
                } else {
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

