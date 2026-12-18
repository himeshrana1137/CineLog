package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Pure Kotlin utilities for storing, editing, and formatting per-episode watch timestamps.
 */
object EpisodeWatchDateUtils {
    private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun epochMillisToIsoDate(
        epochMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            this.timeZone = timeZone
        }
        return fmt.format(Date(epochMillis))
    }

    fun formatShortEpochDate(
        epochMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val fmt = SimpleDateFormat("MMM d, yyyy", Locale.US).apply {
            this.timeZone = timeZone
        }
        return fmt.format(Date(epochMillis))
    }

    fun isoDateToEpochMillis(
        isoDate: String,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long? {
        val clean = isoDate.trim().take(10)
        if (!ISO_DATE_REGEX.matches(clean)) return null
        val parts = clean.split('-')
        val year = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val month = parts.getOrNull(1)?.toIntOrNull() ?: return null
        val day = parts.getOrNull(2)?.toIntOrNull() ?: return null
        return Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Material 3 DatePicker returns UTC midnight millis for the picked calendar date.
     * Convert that calendar date to local noon so timezone offsets never shift the date by 1 day.
     */
    fun utcPickerMillisToLocalEpochMillis(
        utcMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun localEpochMillisToUtcPickerMillis(
        localMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val localCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = localMillis
        }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, localCal.get(Calendar.YEAR))
            set(Calendar.MONTH, localCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, localCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun sanitizeEpisodeWatchDates(
        raw: Map<String, List<Long>>,
    ): Map<String, List<Long>> {
        if (raw.isEmpty()) return emptyMap()
        val result = linkedMapOf<String, List<Long>>()
        raw.entries
            .mapNotNull { (key, values) ->
                val epNum = key.trim().toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
                val cleanList = values.filter { it > 0L }.sorted().takeLast(100)
                if (cleanList.isEmpty()) null else epNum to cleanList
            }
            .sortedBy { it.first }
            .forEach { (epNum, cleanList) ->
                result[epNum.toString()] = cleanList
            }
        return result
    }

    fun addEpisodeWatchDate(
        dates: Map<String, List<Long>>,
        episodeNumber: Int,
        epochMillis: Long,
    ): Map<String, List<Long>> {
        if (episodeNumber <= 0 || epochMillis <= 0L) return sanitizeEpisodeWatchDates(dates)
        val key = episodeNumber.toString()
        val updated = dates.toMutableMap()
        val existing = updated[key].orEmpty()
        updated[key] = (existing + epochMillis).sorted().takeLast(100)
        return sanitizeEpisodeWatchDates(updated)
    }

    /**
     * Removes the single most recent watch timestamp for [episodeNumber] (supporting rewatches).
     * Removes the key altogether when no timestamps remain.
     */
    fun removeLatestEpisodeWatchDate(
        dates: Map<String, List<Long>>,
        episodeNumber: Int,
    ): Map<String, List<Long>> {
        if (episodeNumber <= 0) return sanitizeEpisodeWatchDates(dates)
        val key = episodeNumber.toString()
        val existing = dates[key]?.filter { it > 0L }.orEmpty()
        if (existing.isEmpty()) {
            val updated = dates.toMutableMap().apply { remove(key) }
            return sanitizeEpisodeWatchDates(updated)
        }
        val maxVal = existing.maxOrNull() ?: return sanitizeEpisodeWatchDates(dates)
        val removeIdx = existing.lastIndexOf(maxVal)
        val remaining = existing.toMutableList().apply {
            if (removeIdx >= 0) removeAt(removeIdx)
        }
        val updated = dates.toMutableMap()
        if (remaining.isEmpty()) {
            updated.remove(key)
        } else {
            updated[key] = remaining
        }
        return sanitizeEpisodeWatchDates(updated)
    }

    /**
     * Replaces the most recent watch timestamp for [episodeNumber], or inserts [epochMillis]
     * if [episodeNumber] did not yet have a recorded watch date.
     */
    fun replaceLatestEpisodeWatchDate(
        dates: Map<String, List<Long>>,
        episodeNumber: Int,
        epochMillis: Long,
    ): Map<String, List<Long>> {
        if (episodeNumber <= 0 || epochMillis <= 0L) return sanitizeEpisodeWatchDates(dates)
        val key = episodeNumber.toString()
        val existing = dates[key]?.filter { it > 0L }.orEmpty()
        val nextList = if (existing.isEmpty()) {
            listOf(epochMillis)
        } else {
            val maxVal = existing.maxOrNull()
            val replaceIdx = if (maxVal != null) existing.lastIndexOf(maxVal) else existing.lastIndex
            existing.toMutableList().apply {
                if (replaceIdx >= 0) {
                    set(replaceIdx, epochMillis)
                } else {
                    add(epochMillis)
                }
            }
        }
        val updated = dates.toMutableMap()
        updated[key] = nextList
        return sanitizeEpisodeWatchDates(updated)
    }

    /**
     * Collects all per-episode watch ISO dates and non-overlapping legacy series-level dates
     * for [item], avoiding double-counting any legacy entry on a date already represented by episodes.
     */
    fun collectTvWatchEventDates(
        item: WatchedMovie,
        seasons: List<WatchedSeason>,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Pair<List<String>, List<String>> {
        val episodeDates = mutableListOf<String>()
        seasons.forEach { season ->
            season.episodeWatchDates.forEach { (epKey, timestamps) ->
                val epNum = epKey.trim().toIntOrNull()
                if (epNum != null && epNum > 0) {
                    timestamps.filter { it > 0L }.forEach { millis ->
                        episodeDates.add(epochMillisToIsoDate(millis, timeZone))
                    }
                }
            }
        }
        val episodeDateSet = episodeDates.toSet()
        val nonOverlappingLegacyDates = item.resolvedWatchDates.filterNot { it in episodeDateSet }
        return episodeDates to nonOverlappingLegacyDates
    }
}

sealed interface WatchDiaryEntry {
    val entryKey: String
    val watchedMovie: WatchedMovie
    val isoDate: String

    data class MovieEntry(
        override val entryKey: String,
        override val watchedMovie: WatchedMovie,
        override val isoDate: String,
    ) : WatchDiaryEntry

    data class EpisodeEntry(
        override val entryKey: String,
        override val watchedMovie: WatchedMovie,
        override val isoDate: String,
        val seasonNumber: Int,
        val episodeNumber: Int,
        val episodeTitle: String? = null,
        val watchedAtMillis: Long,
        val episodeRuntimeMinutes: Int = 0,
    ) : WatchDiaryEntry {
        val displayTitle: String
            get() = "${watchedMovie.title} • S$seasonNumber E$episodeNumber"
    }

    data class LegacyTvEntry(
        override val entryKey: String,
        override val watchedMovie: WatchedMovie,
        override val isoDate: String,
    ) : WatchDiaryEntry
}

object WatchDiaryBuilder {
    fun buildDiaryByDate(
        watched: List<WatchedMovie>,
        seasonsByShowId: Map<Long, List<WatchedSeason>> = emptyMap(),
        episodeDetailsByShowAndSeason: Map<Pair<Long, Int>, TvSeasonDetail> = emptyMap(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Map<String, List<WatchDiaryEntry>> {
        val map = linkedMapOf<String, MutableList<WatchDiaryEntry>>()

        watched.forEach { item ->
            if (!item.isTv) {
                item.resolvedWatchDates.distinct().forEach { date ->
                    map.getOrPut(date) { mutableListOf() }.add(
                        WatchDiaryEntry.MovieEntry(
                            entryKey = "${item.uniqueKey}_$date",
                            watchedMovie = item,
                            isoDate = date,
                        )
                    )
                }
            } else {
                val seasons = seasonsByShowId[item.movieId].orEmpty().sortedBy { it.seasonNumber }
                val episodeDatesSet = hashSetOf<String>()

                seasons.forEach { season ->
                    val seasonDetail = episodeDetailsByShowAndSeason[item.movieId to season.seasonNumber]
                    val episodesByNum = seasonDetail?.episodes?.associateBy { it.episodeNumber }.orEmpty()

                    season.episodeWatchDates.entries
                        .mapNotNull { (epKey, timestamps) ->
                            val epNum = epKey.trim().toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
                            epNum to timestamps.filter { it > 0L }.sorted()
                        }
                        .sortedBy { it.first }
                        .forEach { (epNum, timestamps) ->
                            val epDetail = episodesByNum[epNum]
                            val epTitle = epDetail?.name?.takeIf { it.isNotBlank() }
                            val epRuntime = epDetail?.runtime?.takeIf { it > 0 } ?: item.runtime

                            timestamps.forEachIndexed { occurrenceIdx, millis ->
                                val isoDate = EpisodeWatchDateUtils.epochMillisToIsoDate(millis, timeZone)
                                episodeDatesSet.add(isoDate)
                                map.getOrPut(isoDate) { mutableListOf() }.add(
                                    WatchDiaryEntry.EpisodeEntry(
                                        entryKey = "${item.uniqueKey}_s${season.seasonNumber}_e${epNum}_${millis}_$occurrenceIdx",
                                        watchedMovie = item,
                                        isoDate = isoDate,
                                        seasonNumber = season.seasonNumber,
                                        episodeNumber = epNum,
                                        episodeTitle = epTitle,
                                        watchedAtMillis = millis,
                                        episodeRuntimeMinutes = epRuntime,
                                    )
                                )
                            }
                        }
                }

                // Keep legacy series-level diary entries visible when not already represented by episode dates on that date
                item.resolvedWatchDates
                    .distinct()
                    .filterNot { it in episodeDatesSet }
                    .forEach { date ->
                        map.getOrPut(date) { mutableListOf() }.add(
                            WatchDiaryEntry.LegacyTvEntry(
                                entryKey = "${item.uniqueKey}_legacy_$date",
                                watchedMovie = item,
                                isoDate = date,
                            )
                        )
                    }
            }
        }

        return map.mapValues { (_, entries) ->
            entries.sortedWith(
                compareBy<WatchDiaryEntry>(
                    { it.watchedMovie.title.lowercase(Locale.US) },
                    { (it as? WatchDiaryEntry.EpisodeEntry)?.seasonNumber ?: Int.MAX_VALUE },
                    { (it as? WatchDiaryEntry.EpisodeEntry)?.episodeNumber ?: Int.MAX_VALUE },
                    { (it as? WatchDiaryEntry.EpisodeEntry)?.watchedAtMillis ?: Long.MAX_VALUE },
                )
            )
        }
    }
}
