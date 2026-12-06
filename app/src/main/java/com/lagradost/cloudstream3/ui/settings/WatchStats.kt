package com.lagradost.cloudstream3.ui.settings

import com.lagradost.cloudstream3.ui.WatchType
import com.lagradost.cloudstream3.utils.DataStoreHelper
import com.lagradost.cloudstream3.utils.downloader.DownloadObjects
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min

data class StatCount(
    val label: String,
    val count: Int,
)

data class DayActivity(
    val label: String,
    val count: Int,
)

data class RecentWatch(
    val title: String,
    val posterUrl: String?,
    val apiName: String,
    val episode: Int?,
    val season: Int?,
    val updatedAt: Long,
    val progress: Float,
    val sourceName: String?,
    val dateLabel: String,
)

data class WatchStats(
    val totalWatchMs: Long = 0L,
    val titlesTracked: Int = 0,
    val episodesStarted: Int = 0,
    val sessions: Int = 0,
    val completedTitles: Int = 0,
    val inProgress: Int = 0,
    val planned: Int = 0,
    val onHold: Int = 0,
    val dropped: Int = 0,
    val averageProgress: Int = 0,
    val activeDays: Int = 0,
    val currentStreak: Int = 0,
    val watchByState: List<StatCount> = emptyList(),
    val topProviders: List<StatCount> = emptyList(),
    val topSources: List<StatCount> = emptyList(),
    val topGenres: List<StatCount> = emptyList(),
    val dailyActivity: List<DayActivity> = emptyList(),
    val recent: List<RecentWatch> = emptyList(),
)

object WatchStatsBuilder {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun build(): WatchStats {
        val history = DataStoreHelper.getAllWatchHistory()
        val bookmarks = DataStoreHelper.getAllBookmarkedData()
        val resumes = DataStoreHelper.getAllResumeStateIds()
            .orEmpty()
            .mapNotNull { DataStoreHelper.getLastWatched(it) }
        val positions = DataStoreHelper.getAllViewPos()

        val watchedMs = positions.values.sumOf { pos ->
            if (pos.duration <= 0) 0L else min(pos.position, pos.duration).coerceAtLeast(0L)
        }
        val episodesStarted = positions.count { it.value.position > 0L }
        val averageProgress = positions.values
            .filter { it.duration > 0 }
            .map { (it.position * 100L / it.duration).coerceIn(0L, 100L) }
            .average()
            .takeIf { !it.isNaN() }
            ?.toInt()
            ?: 0

        val stateCounts = WatchType.entries.associateWith { type ->
            bookmarks.count { DataStoreHelper.getResultWatchState(it.id ?: -1) == type }
        }

        val providerByTitle = HashMap<Int, String>()
        bookmarks.forEach { bookmark ->
            bookmark.id?.let { id -> providerByTitle[id] = bookmark.apiName }
        }
        history.forEach { entry ->
            providerByTitle.getOrPut(entry.parentId) { entry.apiName }
        }
        val providerCounts = providerByTitle.values
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        val genreCounts = bookmarks
            .flatMap { it.tags.orEmpty() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        val sourceCounts = history
            .mapNotNull { it.sourceName ?: it.source }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        val activityDays = history
            .map { dayKey(it.updatedAt) }
            .ifEmpty { resumes.map { dayKey(it.updateTime) } }
            .distinct()
            .sortedDescending()

        val daily = buildDailyActivity(history, resumes)
        val recent = buildRecent(history, resumes, bookmarks)
        val titles = (
            bookmarks.mapNotNull { it.id } +
                resumes.map { it.parentId } +
                history.map { it.parentId }
            ).distinct().size

        return WatchStats(
            totalWatchMs = watchedMs,
            titlesTracked = titles,
            episodesStarted = episodesStarted,
            sessions = history.size,
            completedTitles = stateCounts[WatchType.COMPLETED] ?: 0,
            inProgress = stateCounts[WatchType.WATCHING] ?: 0,
            planned = stateCounts[WatchType.PLANTOWATCH] ?: 0,
            onHold = stateCounts[WatchType.ONHOLD] ?: 0,
            dropped = stateCounts[WatchType.DROPPED] ?: 0,
            averageProgress = averageProgress,
            activeDays = activityDays.size,
            currentStreak = currentStreak(activityDays),
            watchByState = stateCounts.entries
                .filter { it.key != WatchType.NONE }
                .map { StatCount(it.key.name.lowercase().replaceFirstChar(Char::uppercase), it.value) },
            topProviders = providerCounts.toSortedCounts(5),
            topSources = sourceCounts.toSortedCounts(5),
            topGenres = genreCounts.toSortedCounts(10),
            dailyActivity = daily,
            recent = recent,
        )
    }

    private fun Map<String, Int>.toSortedCounts(max: Int): List<StatCount> =
        entries.sortedByDescending { it.value }.take(max).map { StatCount(it.key, it.value) }

    private fun dayKey(time: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = time
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun currentStreak(days: List<Long>): Int {
        if (days.isEmpty()) return 0
        val set = days.toHashSet()
        var cursor = dayKey(System.currentTimeMillis())
        if (!set.contains(cursor)) cursor -= DAY_MS
        var streak = 0
        while (set.contains(cursor)) {
            streak++
            cursor -= DAY_MS
        }
        return streak
    }

    private fun buildDailyActivity(
        history: List<DataStoreHelper.WatchHistoryEntry>,
        resumes: List<DownloadObjects.ResumeWatching>,
    ): List<DayActivity> {
        val counts = HashMap<Long, Int>()
        if (history.isNotEmpty()) {
            history.forEach { counts[dayKey(it.updatedAt)] = (counts[dayKey(it.updatedAt)] ?: 0) + 1 }
        } else {
            resumes.forEach { counts[dayKey(it.updateTime)] = (counts[dayKey(it.updateTime)] ?: 0) + 1 }
        }

        val format = SimpleDateFormat("EEE", Locale.getDefault())
        val cal = Calendar.getInstance()
        return (13 downTo 0).map { offset ->
            cal.timeInMillis = dayKey(System.currentTimeMillis()) - offset * DAY_MS
            DayActivity(
                label = format.format(Date(cal.timeInMillis)),
                count = counts[cal.timeInMillis] ?: 0,
            )
        }
    }

    private fun buildRecent(
        history: List<DataStoreHelper.WatchHistoryEntry>,
        resumes: List<DownloadObjects.ResumeWatching>,
        bookmarks: List<DataStoreHelper.BookmarkedData>,
    ): List<RecentWatch> {
        if (history.isNotEmpty()) {
            return history
                .distinctBy { it.parentId }
                .take(10)
                .map { entry ->
                    RecentWatch(
                        title = entry.title,
                        posterUrl = entry.posterUrl,
                        apiName = entry.apiName,
                        episode = entry.episode,
                        season = entry.season,
                        updatedAt = entry.updatedAt,
                        progress = if (entry.durationMs > 0) {
                            (entry.positionMs.toFloat() / entry.durationMs).coerceIn(0f, 1f)
                        } else 0f,
                        sourceName = entry.sourceName ?: entry.source,
                        dateLabel = SimpleDateFormat("d MMM", Locale.getDefault())
                            .format(Date(entry.updatedAt)),
                    )
                }
        }

        return resumes.sortedByDescending { it.updateTime }.take(10).map { resume ->
            val meta = bookmarks.firstOrNull { it.id == resume.parentId }
            val pos = DataStoreHelper.getViewPos(resume.episodeId)
            RecentWatch(
                title = meta?.name ?: "Unknown",
                posterUrl = meta?.posterUrl,
                apiName = meta?.apiName ?: "",
                episode = resume.episode,
                season = resume.season,
                updatedAt = resume.updateTime,
                progress = if (pos != null && pos.duration > 0) {
                    (pos.position.toFloat() / pos.duration).coerceIn(0f, 1f)
                } else 0f,
                sourceName = null,
                dateLabel = SimpleDateFormat("d MMM", Locale.getDefault())
                    .format(Date(resume.updateTime)),
            )
        }
    }
}
