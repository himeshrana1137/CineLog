package com.example

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CastMember
import com.example.data.model.LanguageChipCount
import com.example.data.model.MediaImages
import com.example.data.model.MediaType
import com.example.data.model.MediaVideo
import com.example.data.model.MovieDetails
import com.example.data.model.MovieSummary
import com.example.data.model.PersonStat
import com.example.data.model.QuickReaction
import com.example.data.model.StatsCalculator
import com.example.data.model.StatsMediaFilter
import com.example.data.model.TmdbImageItem
import com.example.data.model.TvEpisode
import com.example.data.model.TvSeasonDetail
import com.example.data.model.TvSeasonSummary
import com.example.data.model.WatchDiaryEntry
import com.example.data.model.WatchedMovie
import com.example.data.model.WatchedSeason
import com.example.ui.ConnectionCheckUiState
import com.example.ui.DiscoverMediaFilter
import com.example.ui.DiscoverUiState
import com.example.ui.ImportUiState
import com.example.ui.MigrationProgressState
import com.example.ui.MovieModalState
import com.example.ui.SeasonEpisodesLoadState
import com.example.ui.WatchedFilterOption
import com.example.ui.WatchedSortOption
import com.example.ui.WatchedSubTab
import com.example.ui.WatchedUiState
import com.example.ui.components.CineTopNavbar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.ImportExportDialog
import com.example.ui.screens.MovieDetailsSheet
import com.example.ui.screens.PersonWatchedMoviesSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialCardSheet
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WallpaperCropDialog
import com.example.ui.screens.WatchedScreen
import com.example.ui.theme.CineLogTheme
import com.example.ui.theme.ThemeMode
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CrashReproTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun ensureFirebaseInitialized() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
    }

    private val sampleMovie = MovieSummary(
        movieId = 101L,
        mediaType = MediaType.MOVIE,
        title = "Inception",
        posterPath = "/test.jpg",
        backdropPath = "/backdrop.jpg",
        releaseDate = "2010-07-16",
        rating = 8.8,
        overview = "Dream within a dream",
        originalLanguage = "en",
    )

    private val sampleWatched = WatchedMovie(
        movieId = 101L,
        mediaType = MediaType.MOVIE.value,
        title = "Inception",
        posterPath = "/test.jpg",
        releaseDate = "2010-07-16",
        rating = 8.8,
        userRating = 5,
        runtime = 148,
        genres = listOf("Sci-Fi", "Action"),
        cast = listOf("Leonardo DiCaprio"),
        directors = listOf("Christopher Nolan"),
        originalLanguage = "en",
        reaction = QuickReaction.MIND_BLOWN.key,
        watchLog = listOf("2026-12-18"),
    )

    private val sampleTvWatched = WatchedMovie(
        movieId = 202L,
        mediaType = MediaType.TV.value,
        title = "VisionQuest",
        posterPath = "/tv.jpg",
        releaseDate = "2026-01-01",
        rating = 8.4,
        userRating = 4,
        runtime = 45,
        genres = listOf("Sci-Fi & Fantasy"),
        cast = listOf("Paul Bettany"),
        directors = listOf("Terry Matalas"),
        originalLanguage = "en",
        numberOfSeasons = 1,
        numberOfEpisodes = 2,
        watchedEpisodesCount = 1,
        watchedSeasonsCount = 0,
    )

    @Test
    fun launchMainActivity() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        controller.get()
    }

    @Test
    fun clickAuthScreenButton() {
        composeRule.setContent {
            CineLogTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeRule.mainClock.advanceTimeBy(1000L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_sign_in_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun clickDiscoverScreenElements() {
        var clickedMovie = false
        var toggledWatched = false
        composeRule.setContent {
            CineLogTheme {
                DiscoverScreen(
                    searchQuery = "",
                    onSearchQueryChange = {},
                    selectedMediaFilter = DiscoverMediaFilter.ALL,
                    onMediaFilterSelected = {},
                    languageChips = listOf(LanguageChipCount("en", "English", 1)),
                    selectedLanguage = "all",
                    onLanguageSelected = {},
                    discoverState = DiscoverUiState.Success(
                        movies = listOf(sampleMovie),
                        isSearchResult = false,
                        mediaFilter = DiscoverMediaFilter.ALL,
                    ),
                    filteredMovies = listOf(sampleMovie),
                    watchedMap = emptyMap(),
                    watchProvidersCache = emptyMap(),
                    pendingToggleKeys = emptySet(),
                    columnsCount = 2,
                    onMovieClick = { clickedMovie = true },
                    onToggleWatched = { toggledWatched = true },
                    onRetry = {},
                )
            }
        }
        composeRule.onNodeWithTag("discover_filter_movies").performClick()
        composeRule.onNodeWithTag("discover_language_chip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_lang_en").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("toggle_watched_button_${sampleMovie.uniqueKey}").performClick()
        composeRule.onNodeWithTag("discover_movie_card_${sampleMovie.uniqueKey}").performClick()
        assertTrue(toggledWatched)
        assertTrue(clickedMovie)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun clickTopNavbarElements() {
        var expanded by mutableStateOf(false)
        var settingsOpened = false
        var syncClicked = false
        composeRule.setContent {
            CineLogTheme {
                CineTopNavbar(
                    userName = "User",
                    userPhotoUrl = null,
                    isSearchExpanded = expanded,
                    searchQuery = "",
                    searchPlaceholder = "Search",
                    searchTestTag = "movie_search_input",
                    onSyncClick = { syncClicked = true },
                    onSearchIconClick = { expanded = true },
                    onCollapseSearch = { expanded = false },
                    onSearchQueryChange = {},
                    onOpenSettings = { settingsOpened = true },
                    onLogoutClick = {},
                )
            }
        }
        composeRule.onNodeWithTag("top_sync_button").performClick()
        composeRule.onNodeWithTag("top_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("collapse_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_avatar_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("navbar_settings_menu_item").performClick()
        composeRule.waitForIdle()
        assertTrue(syncClicked)
        assertTrue(settingsOpened)
    }

    @Test
    fun clickWatchedAndDiaryElements() {
        var subTab by mutableStateOf(WatchedSubTab.LIST)
        val diaryEntry = WatchDiaryEntry.MovieEntry(
            entryKey = "movie_101_0",
            watchedMovie = sampleWatched,
            isoDate = "2026-12-18",
        )
        composeRule.setContent {
            CineLogTheme {
                WatchedScreen(
                    watchedSubTab = subTab,
                    diaryMonthYm = "2026-12",
                    diarySelectedDate = "2026-12-18",
                    watchDiaryByDate = mapOf("2026-12-18" to listOf(diaryEntry)),
                    watchedState = WatchedUiState.Success(listOf(sampleWatched)),
                    filteredMovies = listOf(sampleWatched),
                    languageChips = listOf(LanguageChipCount("en", "English", 1)),
                    selectedLanguage = "all",
                    selectedReaction = "",
                    sortOption = WatchedSortOption.RECENT,
                    filterOption = WatchedFilterOption.ALL,
                    watchedSearchQuery = "",
                    columnsCount = 2,
                    onSelectSubTab = { subTab = it },
                    onChangeDiaryMonth = {},
                    onSelectDiaryDate = {},
                    onSortSelected = {},
                    onFilterSelected = {},
                    onLanguageSelected = {},
                    onReactionSelected = {},
                    onWatchedSearchQueryChange = {},
                    onResetFilters = {},
                    onMovieClick = {},
                    onLogRewatch = {},
                    onLogEpisodeRewatch = { _, _, _ -> },
                    onQuickReact = { _, _ -> },
                    onShareCardClick = {},
                    onRemoveClick = {},
                    onExploreClick = {},
                )
            }
        }
        composeRule.onNodeWithTag("watched_filters_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("watched_filters_apply_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("watched_movie_card_${sampleWatched.uniqueKey}").performClick()
        composeRule.onNodeWithTag("watched_subtab_diary").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("diary_prev_month").performClick()
        composeRule.onNodeWithTag("watch_diary_view")
            .performScrollToNode(hasTestTag("diary_rewatch_${diaryEntry.entryKey}"))
        composeRule.onNodeWithTag("diary_rewatch_${diaryEntry.entryKey}").performClick()
    }

    @Test
    fun clickStatsAndPersonSheetElements() {
        val stats = StatsCalculator.computeStats(listOf(sampleWatched, sampleTvWatched))
        var selectedFilter by mutableStateOf(StatsMediaFilter.ALL)
        var showPersonSheet by mutableStateOf(false)
        composeRule.setContent {
            CineLogTheme {
                StatsScreen(
                    stats = stats,
                    selectedFilter = selectedFilter,
                    totalAllWatchedCount = 2,
                    isMigrating = false,
                    onFilterSelected = { selectedFilter = it },
                    onPersonClick = { _, _ -> showPersonSheet = true },
                    onRunMigrationClick = {},
                    onExploreClick = {},
                    watchedState = WatchedUiState.Success(listOf(sampleWatched, sampleTvWatched)),
                )
                if (showPersonSheet) {
                    PersonWatchedMoviesSheet(
                        roleLabel = "Actor",
                        personStat = PersonStat("Leonardo DiCaprio", 1, listOf(sampleWatched)),
                        onMovieClick = {},
                        onDismiss = { showPersonSheet = false },
                    )
                }
            }
        }
        composeRule.onNodeWithTag("stats_filter_movies").performClick()
        composeRule.onNodeWithTag("stats_filter_all").performClick()
        composeRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasTestTag("stats_people_tab_directors"))
        composeRule.onNodeWithTag("stats_people_tab_directors").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun clickSettingsScreenElements() {
        var importExportOpened = false
        var checkRan = false
        composeRule.setContent {
            CineLogTheme(themeMode = ThemeMode.LIGHT) {
                SettingsScreen(
                    userName = "User",
                    userEmail = "user@example.com",
                    isOnline = true,
                    themeMode = ThemeMode.LIGHT,
                    itemsMissingMetadataCount = 0,
                    migrationState = MigrationProgressState(),
                    onSelectThemeMode = {},
                    onRunMigration = {},
                    onOpenImportExport = { importExportOpened = true },
                    onClearImageCache = {},
                    onLogout = {},
                    connectionCheckState = ConnectionCheckUiState(),
                    onRunConnectionCheck = { checkRan = true },
                )
            }
        }
        composeRule.onNodeWithTag("theme_mode_dark").performClick()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_connection_check_button"))
        composeRule.onNodeWithTag("settings_connection_check_button").performClick()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_open_import_export_button"))
        composeRule.onNodeWithTag("settings_open_import_export_button").performClick()
        assertTrue(checkRan)
        assertTrue(importExportOpened)
    }

    @Test
    fun clickMovieAndTvDetailsSheetElements() {
        val tvSummary = MovieSummary(
            movieId = 202L,
            mediaType = MediaType.TV,
            title = "VisionQuest",
            posterPath = "/tv.jpg",
            backdropPath = "/tv_bg.jpg",
            releaseDate = "2026-01-01",
            rating = 8.4,
            overview = "A new Marvel series.",
            originalLanguage = "en",
        )
        val modal = MovieModalState(
            uniqueKey = tvSummary.uniqueKey,
            movieId = tvSummary.movieId,
            mediaType = tvSummary.mediaType,
            summary = tvSummary,
            details = MovieDetails(
                movieId = 202L,
                mediaType = MediaType.TV,
                title = "VisionQuest",
                posterPath = "/tv.jpg",
                backdropPath = "/tv_bg.jpg",
                releaseDate = "2026-01-01",
                rating = 8.4,
                overview = "A new Marvel series.",
                runtime = 45,
                genres = listOf("Sci-Fi & Fantasy", "Drama"),
                cast = listOf(CastMember(1L, "Paul Bettany", "Vision", null)),
                trailerVideo = MediaVideo(
                    id = "1",
                    key = "YoHD9XEInc0",
                    name = "Official Trailer",
                    site = "YouTube",
                    type = "Trailer",
                    official = true,
                ),
                images = MediaImages(
                    backdrops = listOf(TmdbImageItem("/img.jpg", 1920, 1080, 1.77, isBackdrop = true)),
                ),
                numberOfSeasons = 1,
                numberOfEpisodes = 2,
                seasons = listOf(TvSeasonSummary(seasonNumber = 1, name = "Season 1", episodeCount = 2, airDate = "2026-01-01")),
            ),
            isLoadingDetails = false,
        )
        val episode1 = TvEpisode(
            episodeNumber = 1,
            seasonNumber = 1,
            name = "Pilot",
            runtime = 45,
            airDate = "2026-01-01",
        )
        val seasonDoc = WatchedSeason(
            tvId = 202L,
            seasonNumber = 1,
            episodeCount = 2,
            watched = false,
            watchedEpisodes = listOf(1),
            watchedRuntimeMinutes = 45,
            episodeWatchDates = mapOf("1" to listOf(1734500000000L)),
        )
        var episodeToggled = false
        var closed = false
        composeRule.setContent {
            CineLogTheme {
                MovieDetailsSheet(
                    modalState = modal,
                    watchedMovie = sampleTvWatched,
                    watchedSeasonsMap = mapOf(1 to seasonDoc),
                    seasonEpisodeStates = mapOf(
                        1 to SeasonEpisodesLoadState.Success(
                            TvSeasonDetail(
                                tvId = 202L,
                                seasonNumber = 1,
                                name = "Season 1",
                                episodes = listOf(episode1),
                            )
                        )
                    ),
                    isSavingTvProgress = false,
                    earlierSeasonsPrompt = null,
                    isTogglingWatched = false,
                    onDismiss = { closed = true },
                    onToggleWatched = {},
                    onLogRewatch = {},
                    onRemoveWatchDate = { _, _ -> },
                    onShareCard = {},
                    onOpenImageGalleryItem = { _, _ -> },
                    onExpandSeason = {},
                    onRetrySeason = {},
                    onToggleSeasonWatched = { _, _ -> },
                    onToggleEpisodeWatched = { _, _ -> episodeToggled = true },
                    onUpdateEpisodeWatchDate = { _, _, _ -> },
                    onMarkAllSeasonsWatched = {},
                    onResetTvProgress = {},
                    onConfirmEarlierSeasons = { _, _ -> },
                    onDismissEarlierPrompt = {},
                    onSaveReview = { _, _, _, _ -> },
                )
            }
        }
        composeRule.onNodeWithTag("star_rating_5").performScrollTo().performClick()
        composeRule.onNodeWithTag("save_review_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("trailer_lazy_thumbnail").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("season_row_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("episode_checkbox_1_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("close_details_button").performScrollTo().performClick()
        assertTrue(episodeToggled)
        assertTrue(closed)
    }

    @Test
    fun clickDialogsAndBottomSheets() {
        composeRule.setContent {
            CineLogTheme {
                ImportExportDialog(
                    isOpen = true,
                    importUiState = ImportUiState.Idle,
                    watchedCount = 1,
                    buildExportCsv = { "" },
                    buildExportJson = { "{}" },
                    onStartImportCsv = {},
                    onSearchFixQuery = { Result.success(emptyList()) },
                    onFixRow = { _, _ -> },
                    onToggleSkipRow = {},
                    onCommitImport = {},
                    onClearPreview = {},
                    onNotify = {},
                    onDismiss = {},
                )
                SocialCardSheet(
                    movie = sampleWatched,
                    onDismiss = {},
                    onNotify = {},
                )
                WallpaperCropDialog(
                    mediaTitle = "Inception",
                    imageItem = TmdbImageItem("/img.jpg", 1920, 1080, 1.77, isBackdrop = true),
                    onDismiss = {},
                    onNotify = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("paste_csv_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("social_format_square").performClick()
        composeRule.onNodeWithTag("wallpaper_mode_original").performClick()
    }
}
