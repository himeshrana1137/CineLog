package com.example.data.model

enum class DiscoverRegion(
    val key: String,
    val label: String,
    val regionCode: String?,
) {
    INDIA(key = "india", label = "India", regionCode = "IN"),
    WORLDWIDE(key = "worldwide", label = "Worldwide", regionCode = null);

    companion object {
        fun fromKey(raw: String?): DiscoverRegion =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: INDIA
    }
}

enum class DiscoverSortOption(
    val key: String,
    val label: String,
    val movieSortBy: String,
    val tvSortBy: String,
    val minVoteCount: Int?,
) {
    POPULAR(
        key = "popular",
        label = "Popular",
        movieSortBy = "popularity.desc",
        tvSortBy = "popularity.desc",
        minVoteCount = null,
    ),
    NEWEST(
        key = "newest",
        label = "Newest",
        movieSortBy = "primary_release_date.desc",
        tvSortBy = "first_air_date.desc",
        minVoteCount = null,
    ),
    TOP_RATED(
        key = "top_rated",
        label = "Top rated",
        movieSortBy = "vote_average.desc",
        tvSortBy = "vote_average.desc",
        minVoteCount = 100,
    );

    companion object {
        fun fromKey(raw: String?): DiscoverSortOption =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: POPULAR
    }
}

enum class DiscoverRowId(
    val key: String,
    val title: String,
    val maxItems: Int = 20,
) {
    TRENDING_IN_INDIA("trending_in_india", "Trending in India"),
    IN_THEATRES_IN_INDIA("in_theatres_in_india", "In theatres in India"),
    HINDI_SERIES_AND_SHOWS("hindi_series_and_shows", "Hindi series and shows"),
    SOUTH_INDIAN_CINEMA("south_indian_cinema", "South Indian cinema"),
    GUJARATI("gujarati", "Gujarati"),
    POPULAR_ON_INDIAN_OTT("popular_on_indian_ott", "Popular on Indian OTT"),
}

data class DiscoverLanguageOption(
    val code: String,
    val label: String,
)

object DiscoverLanguages {
    const val ALL = "all"

    val OPTIONS: List<DiscoverLanguageOption> = listOf(
        DiscoverLanguageOption(ALL, "All"),
        DiscoverLanguageOption("en", "English"),
        DiscoverLanguageOption("hi", "Hindi"),
        DiscoverLanguageOption("gu", "Gujarati"),
        DiscoverLanguageOption("ta", "Tamil"),
        DiscoverLanguageOption("te", "Telugu"),
        DiscoverLanguageOption("ml", "Malayalam"),
        DiscoverLanguageOption("kn", "Kannada"),
        DiscoverLanguageOption("mr", "Marathi"),
        DiscoverLanguageOption("pa", "Punjabi"),
        DiscoverLanguageOption("bn", "Bengali"),
        DiscoverLanguageOption("ko", "Korean"),
        DiscoverLanguageOption("ja", "Japanese"),
        DiscoverLanguageOption("tr", "Turkish"),
    )

    val SELECTABLE_OPTIONS: List<DiscoverLanguageOption> = OPTIONS.filter { it.code != ALL }

    fun labelFor(code: String): String {
        if (code.equals(ALL, ignoreCase = true)) return "Language"
        return OPTIONS.firstOrNull { it.code.equals(code, ignoreCase = true) }?.label
            ?: LanguageUtils.displayName(code)
    }
}

sealed interface DiscoverRowState {
    data object Idle : DiscoverRowState
    data object Loading : DiscoverRowState
    data class Success(
        val items: List<MovieSummary>,
        val isOfflineData: Boolean = false,
    ) : DiscoverRowState
    data class Error(
        val message: String,
        val isMissingApiKey: Boolean = false,
    ) : DiscoverRowState
}

data class LanguageBrowseState(
    val languageCode: String = DiscoverLanguages.ALL,
    val sortOption: DiscoverSortOption = DiscoverSortOption.POPULAR,
    val items: List<MovieSummary> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isLoadingInitial: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val errorMessage: String? = null,
    val isMissingApiKey: Boolean = false,
    val isOfflineData: Boolean = false,
)

data class DiscoverPageResult(
    val items: List<MovieSummary>,
    val page: Int,
    val totalPages: Int,
)
