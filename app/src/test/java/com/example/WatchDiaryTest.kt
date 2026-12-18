package com.example

import com.example.data.model.EpisodeWatchDateUtils
import com.example.data.model.MediaType
import com.example.data.model.StatsCalculator
import com.example.data.model.StatsMediaFilter
import com.example.data.model.TvEpisode
import com.example.data.model.TvSeasonDetail
import com.example.data.model.TvWatchStatus
import com.example.data.model.WatchDiaryBuilder
import com.example.data.model.WatchDiaryEntry
import com.example.data.model.WatchedMovie
import com.example.data.model.WatchedSeason
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date
import java.util.TimeZone

class WatchDiaryTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun visionQuestShow(
        watchLog: List<String> = emptyList(),
        status: String = TvWatchStatus.WATCHING.key,
        watchedAt: Timestamp? = null,
    ) = WatchedMovie(
        id = "tv_9901",
        movieId = 9901L,
        mediaType = MediaType.TV.value,
        title = "VisionQuest",
        runtime = 48,
        status = status,
        watchedEpisodesCount = 2,
        watchLog = watchLog,
        watchedAt = watchedAt,
    )

    @Test
    fun buildDiaryByDate_recordsPerEpisodeEntriesAndTitlesFromEpisodeWatchDates() {
        val day1Millis = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-11", utc)!!
        val day2Millis = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-16", utc)!!

        val show = visionQuestShow()
        val season1 = WatchedSeason(
            id = "1",
            tvId = 9901L,
            seasonNumber = 1,
            episodeCount = 8,
            watched = false,
            watchedEpisodes = listOf(1, 2),
            episodeWatchDates = mapOf(
                "1" to listOf(day1Millis),
                "2" to listOf(day2Millis),
            ),
        )
        val cachedSeason = TvSeasonDetail(
            tvId = 9901L,
            seasonNumber = 1,
            name = "Season 1",
            episodes = listOf(
                TvEpisode(episodeNumber = 1, seasonNumber = 1, name = "Fragments", runtime = 52),
                TvEpisode(episodeNumber = 2, seasonNumber = 1, name = "White Vision", runtime = 45),
            ),
        )

        val diary = WatchDiaryBuilder.buildDiaryByDate(
            watched = listOf(show),
            seasonsByShowId = mapOf(9901L to listOf(season1)),
            episodeDetailsByShowAndSeason = mapOf((9901L to 1) to cachedSeason),
            timeZone = utc,
        )

        val day1Entries = diary["2026-12-11"].orEmpty()
        assertEquals(1, day1Entries.size)
        val ep1 = day1Entries.first() as WatchDiaryEntry.EpisodeEntry
        assertEquals("VisionQuest • S1 E1", ep1.displayTitle)
        assertEquals("Fragments", ep1.episodeTitle)
        assertEquals(52, ep1.episodeRuntimeMinutes)

        val day2Entries = diary["2026-12-16"].orEmpty()
        assertEquals(1, day2Entries.size)
        val ep2 = day2Entries.first() as WatchDiaryEntry.EpisodeEntry
        assertEquals("VisionQuest • S1 E2", ep2.displayTitle)
        assertEquals("White Vision", ep2.episodeTitle)
        assertEquals(45, ep2.episodeRuntimeMinutes)
    }

    @Test
    fun uncheckingEpisode_removesMostRecentDateAndDeletesEmptyKey() {
        val firstWatch = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-10", utc)!!
        val rewatch = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-15", utc)!!
        val ep2Watch = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-16", utc)!!

        val dates = mapOf(
            "1" to listOf(firstWatch, rewatch),
            "2" to listOf(ep2Watch),
        )

        // Removing latest date from ep 1 keeps earlier rewatch date
        val afterFirstUncheck = EpisodeWatchDateUtils.removeLatestEpisodeWatchDate(dates, episodeNumber = 1)
        assertEquals(listOf(firstWatch), afterFirstUncheck["1"])
        assertEquals(listOf(ep2Watch), afterFirstUncheck["2"])

        // Removing last remaining date from ep 1 deletes key "1"
        val afterSecondUncheck = EpisodeWatchDateUtils.removeLatestEpisodeWatchDate(afterFirstUncheck, episodeNumber = 1)
        assertFalse(afterSecondUncheck.containsKey("1"))
        assertEquals(listOf(ep2Watch), afterSecondUncheck["2"])
    }

    @Test
    fun replaceLatestEpisodeWatchDate_editsLatestTimestampWithoutLosingPriorRewatch() {
        val firstWatch = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-01", utc)!!
        val secondWatch = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-10", utc)!!
        val correctedSecondWatch = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-12", utc)!!

        val updated = EpisodeWatchDateUtils.replaceLatestEpisodeWatchDate(
            dates = mapOf("3" to listOf(firstWatch, secondWatch)),
            episodeNumber = 3,
            epochMillis = correctedSecondWatch,
        )

        assertEquals(listOf(firstWatch, correctedSecondWatch), updated["3"])
    }

    @Test
    fun buildDiaryAndStats_doNotDoubleCountLegacyEntryOnEpisodeDateAndKeepDistinctLegacyDates() {
        val ep1Millis = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-11", utc)!!
        val ep2Millis = EpisodeWatchDateUtils.isoDateToEpochMillis("2026-12-16", utc)!!

        // Legacy series had watchLog on 2026-12-01 (kept) AND 2026-12-11 (same day as ep 1 -> skipped)
        val showWithLegacyAndEpisodes = visionQuestShow(
            watchLog = listOf("2026-12-01", "2026-12-11"),
        )
        val season1 = WatchedSeason(
            id = "1",
            tvId = 9901L,
            seasonNumber = 1,
            episodeCount = 8,
            watchedEpisodes = listOf(1, 2),
            episodeWatchDates = mapOf(
                "1" to listOf(ep1Millis),
                "2" to listOf(ep2Millis),
            ),
        )

        // Show added via "Don't add" bulk toggle must NOT invent any diary entry from watchedAt
        val bulkNoDiaryShow = WatchedMovie(
            id = "tv_8802",
            movieId = 8802L,
            mediaType = MediaType.TV.value,
            title = "Severance",
            status = TvWatchStatus.COMPLETED.key,
            watchedEpisodesCount = 9,
            watchLog = emptyList(),
            watchedAt = Timestamp(Date(ep2Millis)),
        )

        val diary = WatchDiaryBuilder.buildDiaryByDate(
            watched = listOf(showWithLegacyAndEpisodes, bulkNoDiaryShow),
            seasonsByShowId = mapOf(9901L to listOf(season1)),
            timeZone = utc,
        )

        // 2026-12-01 keeps LegacyTvEntry
        val dec1 = diary["2026-12-01"].orEmpty()
        assertEquals(1, dec1.size)
        assertTrue(dec1.first() is WatchDiaryEntry.LegacyTvEntry)

        // 2026-12-11 has ONLY EpisodeEntry S1 E1 (no duplicate LegacyTvEntry)
        val dec11 = diary["2026-12-11"].orEmpty()
        assertEquals(1, dec11.size)
        assertTrue(dec11.first() is WatchDiaryEntry.EpisodeEntry)
        assertEquals(1, (dec11.first() as WatchDiaryEntry.EpisodeEntry).episodeNumber)

        // 2026-12-16 has ONLY EpisodeEntry S1 E2 (Severance did not invent a diary entry)
        val dec16 = diary["2026-12-16"].orEmpty()
        assertEquals(1, dec16.size)
        assertTrue(dec16.first() is WatchDiaryEntry.EpisodeEntry)
        assertEquals(2, (dec16.first() as WatchDiaryEntry.EpisodeEntry).episodeNumber)

        // Stats watch events count: 2 episodes + 1 non-overlapping legacy date = 3 (no double count, 0 for Severance)
        val stats = StatsCalculator.computeStats(
            watched = listOf(showWithLegacyAndEpisodes, bulkNoDiaryShow),
            filter = StatsMediaFilter.TV_SERIES,
            tvSeasonsByShowId = mapOf(9901L to listOf(season1)),
            timeZone = utc,
        )
        assertEquals(3, stats.totalWatchEvents)
    }
}
