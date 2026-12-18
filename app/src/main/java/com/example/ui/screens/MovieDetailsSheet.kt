package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CastMember
import com.example.data.model.MediaType
import com.example.data.model.QuickReaction
import com.example.data.model.TmdbImageItem
import com.example.data.model.TvProgressCalculator
import com.example.data.model.TvSeasonSummary
import com.example.data.model.WatchProviderInfo
import com.example.data.model.WatchProvidersRegion
import com.example.data.model.WatchedMovie
import com.example.data.model.WatchedSeason
import com.example.ui.CineSnackbarEvent
import com.example.ui.EarlierSeasonsPrompt
import com.example.ui.MovieModalState
import com.example.ui.SeasonEpisodesLoadState
import com.example.ui.components.ConfigureDialogSystemBars
import com.example.ui.components.InteractiveStarRatingBar
import com.example.ui.components.TvSeasonEpisodeSection
import com.example.ui.components.YouTubeTrailerPlayer
import com.example.ui.theme.CineTheme
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailsSheet(
    modalState: MovieModalState,
    watchedMovie: WatchedMovie?,
    watchedSeasonsMap: Map<Int, WatchedSeason>,
    seasonEpisodeStates: Map<Int, SeasonEpisodesLoadState>,
    isSavingTvProgress: Boolean,
    earlierSeasonsPrompt: EarlierSeasonsPrompt?,
    snackbarMessages: SharedFlow<String>? = null,
    snackbarEvents: SharedFlow<CineSnackbarEvent>? = null,
    isTogglingWatched: Boolean,
    onDismiss: () -> Unit,
    onToggleWatched: () -> Unit,
    onLogRewatch: (WatchedMovie) -> Unit,
    onRemoveWatchDate: (WatchedMovie, Int) -> Unit,
    onShareCard: ((WatchedMovie) -> Unit)?,
    onOpenImageGalleryItem: (String, TmdbImageItem) -> Unit,
    onExpandSeason: (Int) -> Unit,
    onRetrySeason: (Int) -> Unit,
    onToggleSeasonWatched: (TvSeasonSummary, Long?) -> Unit,
    onToggleEpisodeWatched: (TvSeasonSummary, Int) -> Unit,
    onUpdateEpisodeWatchDate: (TvSeasonSummary, Int, Long) -> Unit,
    onMarkAllSeasonsWatched: (Long?) -> Unit,
    onResetTvProgress: () -> Unit,
    onConfirmEarlierSeasons: (Boolean, Long?) -> Unit,
    onDismissEarlierPrompt: () -> Unit,
    onSaveReview: (userRating: Int, note: String, watchedSeason: Int, reaction: String) -> Unit,
) {
    val sheetSnackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val dragOffsetY = remember(modalState.uniqueKey) { Animatable(0f) }
    val dismissThresholdPx = with(LocalDensity.current) { 120.dp.toPx() }
    val blockParentVerticalScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset = Offset(0f, available.y)

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity,
            ): Velocity = Velocity(0f, available.y)
        }
    }
    LaunchedEffect(snackbarEvents, snackbarMessages) {
        if (snackbarEvents != null) {
            snackbarEvents.collect { event ->
                val result = sheetSnackbarHostState.showSnackbar(
                    message = event.message,
                    actionLabel = event.actionLabel,
                    withDismissAction = event.actionLabel != null,
                    duration = if (event.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    event.onAction?.invoke()
                }
            }
        } else {
            snackbarMessages?.collect { msg ->
                sheetSnackbarHostState.showSnackbar(msg)
            }
        }
    }
    val summary = modalState.summary
    val details = modalState.details
    val isWatched = watchedMovie != null
    val isTv = modalState.mediaType == MediaType.TV

    var draftRating by remember(modalState.uniqueKey, watchedMovie?.userRating) {
        mutableIntStateOf(watchedMovie?.userRating ?: 0)
    }
    var draftNote by remember(modalState.uniqueKey, watchedMovie?.note) {
        mutableStateOf(watchedMovie?.note.orEmpty())
    }
    var draftSeason by remember(modalState.uniqueKey, watchedMovie?.watchedSeason) {
        mutableIntStateOf(watchedMovie?.watchedSeason ?: 0)
    }
    var draftReaction by remember(modalState.uniqueKey, watchedMovie?.reaction) {
        mutableStateOf(watchedMovie?.reaction.orEmpty())
    }

    LaunchedEffect(
        watchedMovie?.userRating,
        watchedMovie?.note,
        watchedMovie?.watchedSeason,
        watchedMovie?.reaction,
    ) {
        if (watchedMovie != null) {
            draftRating = watchedMovie.userRating
            draftNote = watchedMovie.note
            draftSeason = watchedMovie.watchedSeason
            draftReaction = watchedMovie.reaction
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ConfigureDialogSystemBars()
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .statusBarsPadding()
                .padding(top = 8.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, dragOffsetY.value.roundToInt()) },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Dedicated top handle bar: ONLY this strip drags/closes the sheet
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .pointerInput(modalState.uniqueKey) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            coroutineScope.launch {
                                                if (dragOffsetY.value > dismissThresholdPx) {
                                                    onDismiss()
                                                } else {
                                                    dragOffsetY.animateTo(0f, tween(180))
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            coroutineScope.launch {
                                                dragOffsetY.animateTo(0f, tween(180))
                                            }
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            coroutineScope.launch {
                                                val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                                dragOffsetY.snapTo(next)
                                            }
                                        },
                                    )
                                }
                                .padding(top = 10.dp, bottom = 10.dp)
                                .testTag("details_sheet_drag_handle"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .nestedScroll(blockParentVerticalScroll)
                                .verticalScroll(scrollState)
                                .navigationBarsPadding(),
                        ) {
            // Hero Backdrop / Poster header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                val heroUrl = details?.fullBackdropUrl()
                    ?: summary.fullBackdropUrl()
                    ?: summary.fullPosterUrl()
                if (heroUrl != null) {
                    AsyncImage(
                        model = heroUrl,
                        contentDescription = "${summary.title} backdrop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    CineTheme.extraColors.posterOverlayScrim.copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                    MaterialTheme.colorScheme.surface,
                                )
                            )
                        )
                )

                // TV Series pill (top-left)
                if (isTv) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LiveTv,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "TV SERIES",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Close button
                Surface(
                    color = CineTheme.extraColors.posterOverlayScrim.copy(alpha = 0.7f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp),
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_details_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = CineTheme.extraColors.posterOverlayContent,
                        )
                    }
                }

                // Title & tagline pinned at bottom of hero
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = summary.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!details?.tagline.isNullOrBlank()) {
                        Text(
                            text = details!!.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (modalState.isLoadingDetails) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Year • Seasons/Episodes • Runtime • Language • TMDB Score
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = summary.releaseYear,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }

                    val languageName = details?.languageName?.takeIf { it.isNotBlank() }
                        ?: summary.languageName.takeIf { it.isNotBlank() }
                        ?: watchedMovie?.languageName.orEmpty()
                    if (languageName.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = languageName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    val totalSeasons = details?.numberOfSeasons ?: watchedMovie?.numberOfSeasons ?: 0
                    val totalEpisodes = details?.numberOfEpisodes ?: watchedMovie?.numberOfEpisodes ?: 0
                    if (isTv && totalSeasons > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            val epSuffix = if (totalEpisodes > 0) " • $totalEpisodes Eps" else ""
                            Text(
                                text = "$totalSeasons ${if (totalSeasons == 1) "Season" else "Seasons"}$epSuffix",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    val runtime = details?.runtime ?: watchedMovie?.runtime ?: 0
                    if (runtime > 0) {
                        val hours = runtime / 60
                        val mins = runtime % 60
                        val runtimeText = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (isTv) "$runtimeText / ep" else runtimeText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Surface(
                        color = CineTheme.extraColors.gold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CineTheme.extraColors.gold,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.1f", summary.rating)} TMDB",
                                style = MaterialTheme.typography.labelLarge,
                                color = CineTheme.extraColors.gold,
                            )
                        }
                    }
                }

                // Directors / Creators line
                val directors = details?.directors?.takeIf { it.isNotEmpty() }
                    ?: watchedMovie?.directors.orEmpty()
                if (directors.isNotEmpty()) {
                    Text(
                        text = "${if (isTv) "Created by" else "Directed by"} ${directors.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                }

                // Genre pills
                val genres = details?.genres?.takeIf { it.isNotEmpty() }
                    ?: watchedMovie?.genres.orEmpty()
                if (genres.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        genres.forEach { genre ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // Mark as Watched / Share Card / Rewatch Actions
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (isWatched) {
                            Surface(
                                color = CineTheme.extraColors.successContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CineTheme.extraColors.success.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = CineTheme.extraColors.success,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "In Watched",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CineTheme.extraColors.success,
                                    )
                                }
                            }
                            if (onShareCard != null) {
                                Button(
                                    onClick = { onShareCard(watchedMovie!!) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("modal_share_card_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share Card")
                                }
                            }
                            OutlinedButton(
                                onClick = onToggleWatched,
                                enabled = !isTogglingWatched,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("modal_remove_watched_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.remove_from_watched),
                                )
                            }
                        } else {
                            Button(
                                onClick = onToggleWatched,
                                enabled = !isTogglingWatched,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("modal_mark_watched_button"),
                            ) {
                                if (isTogglingWatched) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.watched_badge),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    if (watchedMovie != null) {
                        Button(
                            onClick = { onLogRewatch(watchedMovie) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = CineTheme.extraColors.gold,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("modal_watched_again_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Watched again (${watchedMovie.watchCount}×)")
                        }
                    }

                    // Watch Diary date chips when watched
                    if (watchedMovie != null && watchedMovie.resolvedWatchDates.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Watch dates:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                            val dates = watchedMovie.resolvedWatchDates
                            dates.forEachIndexed { idx, iso ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = 10.dp,
                                            top = 4.dp,
                                            end = if (dates.size > 1) 4.dp else 10.dp,
                                            bottom = 4.dp,
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = iso,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (dates.size > 1) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove watch date $iso",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { onRemoveWatchDate(watchedMovie, idx) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Season & Episode-Wise Progress Tracker for TV Series
                if (isTv) {
                    TvSeasonEpisodeSection(
                        tvId = modalState.movieId,
                        seasons = details?.seasons.orEmpty(),
                        watchedMovie = watchedMovie,
                        watchedSeasonsMap = watchedSeasonsMap,
                        episodeStates = seasonEpisodeStates,
                        fallbackSeasonsCount = details?.numberOfSeasons ?: watchedMovie?.numberOfSeasons ?: 0,
                        fallbackEpisodesCount = details?.numberOfEpisodes ?: watchedMovie?.numberOfEpisodes ?: 0,
                        avgEpisodeRuntime = details?.runtime ?: watchedMovie?.runtime ?: 0,
                        isSavingProgress = isSavingTvProgress,
                        earlierSeasonsPrompt = earlierSeasonsPrompt,
                        onExpandSeason = onExpandSeason,
                        onRetrySeason = onRetrySeason,
                        onToggleSeasonWatched = onToggleSeasonWatched,
                        onToggleEpisodeWatched = onToggleEpisodeWatched,
                        onUpdateEpisodeWatchDate = onUpdateEpisodeWatchDate,
                        onMarkAllSeasonsWatched = onMarkAllSeasonsWatched,
                        onResetProgress = onResetTvProgress,
                        onConfirmEarlierSeasons = onConfirmEarlierSeasons,
                        onDismissEarlierPrompt = onDismissEarlierPrompt,
                    )
                }

                // Personal Rating, Quick Emoji Reaction & Watch Note card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val reactionRowState = rememberLazyListState()
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.your_rating_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            InteractiveStarRatingBar(
                                rating = draftRating,
                                onRatingSelected = { draftRating = it },
                            )
                            Text(
                                text = if (draftRating > 0) "$draftRating / 5" else "Unrated",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (draftRating > 0) CineTheme.extraColors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        // Quick Emoji Reactions selector with full-bleed edge padding & right fade
                        Text(
                            text = "Quick Reaction",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LazyRow(
                                state = reactionRowState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                flingBehavior = rememberSnapFlingBehavior(lazyListState = reactionRowState),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(QuickReaction.entries, key = { it.key }) { reaction ->
                                    val selected = draftReaction == reaction.key
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            draftReaction = if (selected) "" else reaction.key
                                        },
                                        label = {
                                            Text(
                                                text = "${reaction.emoji} ${reaction.label}",
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                        modifier = Modifier.testTag("modal_reaction_${reaction.key}"),
                                    )
                                }
                            }
                            if (reactionRowState.canScrollForward) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .width(28.dp)
                                        .height(40.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color.Transparent, MaterialTheme.colorScheme.surfaceVariant)
                                            )
                                        )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = draftNote,
                            onValueChange = { if (it.length <= 1000) draftNote = it },
                            label = { Text(stringResource(R.string.your_note_label)) },
                            placeholder = { Text(stringResource(R.string.your_note_placeholder)) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("personal_note_input"),
                        )

                        if (isTv) {
                            val seasonsList = details?.seasons.orEmpty()
                            val computedProgress = remember(
                                seasonsList,
                                watchedSeasonsMap,
                                details?.numberOfSeasons,
                                details?.numberOfEpisodes,
                                details?.runtime,
                            ) {
                                TvProgressCalculator.compute(
                                    seasons = seasonsList,
                                    seasonDocs = watchedSeasonsMap,
                                    fallbackTotalSeasons = details?.numberOfSeasons ?: watchedMovie?.numberOfSeasons ?: 0,
                                    fallbackTotalEpisodes = details?.numberOfEpisodes ?: watchedMovie?.numberOfEpisodes ?: 0,
                                    fallbackAvgEpisodeRuntime = details?.runtime ?: watchedMovie?.runtime ?: 0,
                                )
                            }
                            val tvSummaryText = when {
                                computedProgress.totalSeasons > 0 || computedProgress.totalEpisodes > 0 ->
                                    "Season ${computedProgress.currentSeason} of ${computedProgress.totalSeasons.coerceAtLeast(1)} • Episodes ${computedProgress.watchedEpisodesCount} / ${computedProgress.totalEpisodes}"
                                else -> watchedMovie?.formatTvProgressSummary()
                            }
                            if (!tvSummaryText.isNullOrBlank()) {
                                Text(
                                    text = tvSummaryText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .testTag("tv_save_review_progress_summary"),
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onSaveReview(draftRating, draftNote, draftSeason, draftReaction)
                            },
                            enabled = !modalState.isSavingReview,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(48.dp)
                                .testTag("save_review_button"),
                        ) {
                            if (modalState.isSavingReview) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.saving_review))
                            } else {
                                Text(
                                    text = if (isTv || isWatched) {
                                        stringResource(R.string.save_review)
                                    } else {
                                        "Mark Watched & Save Review"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Lazy-loaded YouTube Official Trailer
                val trailer = details?.trailerVideo
                val trailerCandidates = details?.trailerCandidates.orEmpty()
                if (trailer != null || trailerCandidates.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    YouTubeTrailerPlayer(
                        trailer = trailer,
                        trailerCandidates = trailerCandidates,
                    )
                }

                // India OTT Watch Providers Section
                val providersIN = details?.watchProvidersIN
                if (providersIN != null && !providersIN.isEmpty) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    IndiaWatchProvidersSection(providersIN = providersIN)
                }

                // Synopsis (15sp readable + Read more after 4 lines)
                val overview = details?.overview?.takeIf { it.isNotBlank() } ?: summary.overview
                if (overview.isNotBlank()) {
                    var isSynopsisExpanded by remember(modalState.uniqueKey) { mutableStateOf(false) }
                    var hasSynopsisOverflow by remember(modalState.uniqueKey, overview) { mutableStateOf(false) }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.overview_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = overview,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                            maxLines = if (isSynopsisExpanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { result ->
                                if (!isSynopsisExpanded) {
                                    hasSynopsisOverflow = result.hasVisualOverflow || result.lineCount > 4
                                }
                            },
                            modifier = Modifier.testTag("synopsis_text"),
                        )
                        if (hasSynopsisOverflow || isSynopsisExpanded) {
                            TextButton(
                                onClick = { isSynopsisExpanded = !isSynopsisExpanded },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("synopsis_toggle_button"),
                            ) {
                                Text(
                                    text = if (isSynopsisExpanded) "Show less" else "Read more",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                // High-Quality Backdrops & Posters Gallery (Wallpaper / Download)
                val images = details?.images
                if (images != null && !images.isEmpty) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "BACKDROPS & POSTERS GALLERY",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = "Tap any artwork to download original quality or crop a 9:16 phone wallpaper.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val galleryItems = (images.backdrops + images.posters).distinctBy { it.filePath }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 8.dp),
                        ) {
                            items(galleryItems, key = { it.filePath }) { img ->
                                Box(
                                    modifier = Modifier
                                        .width(if (img.isBackdrop) 200.dp else 104.dp)
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onOpenImageGalleryItem(summary.title, img) }
                                        .testTag("gallery_image_${img.filePath}"),
                                ) {
                                    AsyncImage(
                                        model = img.previewUrl(),
                                        contentDescription = "${summary.title} artwork",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Surface(
                                        color = CineTheme.extraColors.posterOverlayScrim.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp),
                                    ) {
                                        Text(
                                            text = if (img.isBackdrop) "Backdrop" else "Poster",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CineTheme.extraColors.posterOverlayContent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Top Cast
                val cast = details?.cast.orEmpty()
                if (cast.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.cast_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 8.dp),
                        ) {
                            items(cast, key = { it.id }) { member ->
                                CastChipCard(member = member)
                            }
                        }
                    }
                }

                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }
                    }

                    SnackbarHost(
                        hostState = sheetSnackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(16.dp),
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            actionColor = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IndiaWatchProvidersSection(providersIN: WatchProvidersRegion) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("india_watch_providers_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tv,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "WHERE TO WATCH (INDIA)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (providersIN.flatrate.isNotEmpty()) {
            ProviderCategoryRow(label = "Stream", providers = providersIN.flatrate)
        }
        if (providersIN.rent.isNotEmpty()) {
            ProviderCategoryRow(label = "Rent", providers = providersIN.rent)
        }
        if (providersIN.buy.isNotEmpty()) {
            ProviderCategoryRow(label = "Buy", providers = providersIN.buy)
        }

        Text(
            text = stringResource(R.string.justwatch_attribution),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderCategoryRow(
    label: String,
    providers: List<WatchProviderInfo>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            providers.forEach { provider ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val logoUrl = provider.fullLogoUrl()
                        if (logoUrl != null) {
                            AsyncImage(
                                model = logoUrl,
                                contentDescription = provider.providerName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                            )
                        }
                        Text(
                            text = provider.providerName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CastChipCard(member: CastMember) {
    Column(
        modifier = Modifier.width(84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            val url = member.fullProfileUrl()
            if (url != null) {
                AsyncImage(
                    model = url,
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Text(
            text = member.name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (member.character.isNotBlank()) {
            Text(
                text = member.character,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}
