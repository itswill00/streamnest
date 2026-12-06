package com.lagradost.cloudstream3.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lagradost.cloudstream3.R
import com.mihon.presentation.LocalBackPress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen() {
    val back = LocalBackPress.current ?: {}
    var stats by remember { mutableStateOf<WatchStats?>(null) }

    LaunchedEffect(Unit) {
        stats = withContext(Dispatchers.IO) { WatchStatsBuilder.build() }
    }

    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) {
                Icon(
                    painter = painterResource(R.drawable.ic_baseline_arrow_back_24),
                    contentDescription = "Back",
                    tint = scheme.onBackground,
                )
            }
            Column(modifier = Modifier.padding(start = 4.dp)) {
                Text(
                    text = "Your stats",
                    style = MaterialTheme.typography.headlineMedium,
                    color = scheme.onBackground,
                )
                Text(
                    text = "Watch time, sources and history",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        val data = stats
        if (data == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = scheme.primary)
            }
            return@Column
        }

        WatchTimeHero(data)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniStat("Titles", data.titlesTracked.toString(), Modifier.weight(1f))
            MiniStat("Episodes", data.episodesStarted.toString(), Modifier.weight(1f))
            MiniStat("Completion", "${data.averageProgress}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))

        SectionTitle("Watch state")
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = scheme.surfaceVariant,
            border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                StateRow("Completed", data.completedTitles, data.titlesTracked, scheme.primary)
                StateRow("In progress", data.inProgress, data.titlesTracked, scheme.secondary)
                StateRow("Plan to watch", data.planned, data.titlesTracked, scheme.onSurfaceVariant)
                StateRow("On hold", data.onHold, data.titlesTracked, scheme.onSurfaceVariant)
                StateRow("Dropped", data.dropped, data.titlesTracked, scheme.error)
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("Last 14 days")
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = scheme.surfaceVariant,
            border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
        ) {
            DailyChart(data.dailyActivity, Modifier.padding(16.dp))
        }

        if (data.topSources.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Sources you keep coming back to")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = scheme.surfaceVariant,
                border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val max = data.topSources.maxOf { it.count }.coerceAtLeast(1)
                    data.topSources.forEach { CountBar(it, max) }
                }
            }
        }

        if (data.topProviders.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Providers")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = scheme.surfaceVariant,
                border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val max = data.topProviders.maxOf { it.count }.coerceAtLeast(1)
                    data.topProviders.forEach { CountBar(it, max) }
                }
            }
        }

        if (data.topGenres.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Genres in your library")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data.topGenres.take(3).forEach { genre ->
                    GenrePill(genre.label, genre.count, Modifier.weight(1f))
                }
            }
        }

        if (data.recent.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Recently watched")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                data.recent.forEach { RecentRow(it) }
            }
        }

    }
}

@Composable
private fun WatchTimeHero(stats: WatchStats) {
    val scheme = MaterialTheme.colorScheme
    val hours = stats.totalWatchMs / 3_600_000L
    val minutes = (stats.totalWatchMs / 60_000L) % 60
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.primary,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m",
                style = MaterialTheme.typography.displaySmall,
                color = scheme.onPrimary,
            )
            Text(
                text = if (stats.sessions > 0) {
                    "watched across ${stats.sessions} sessions"
                } else {
                    "watched from saved progress"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onPrimary.copy(alpha = 0.78f),
            )
            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                LabelValue("Active days", stats.activeDays.toString(), scheme.onPrimary)
                LabelValue("Day streak", stats.currentStreak.toString(), scheme.onPrimary)
            }
        }
    }
}

@Composable
private fun LabelValue(label: String, value: String, color: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceVariant,
        border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onBackground,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 10.dp),
    )
}

@Composable
private fun StateRow(label: String, value: Int, total: Int, color: Color) {
    val scheme = MaterialTheme.colorScheme
    val fraction = if (total > 0) value.toFloat() / total else 0f
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                value.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onBackground,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(scheme.onSurface.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@Composable
private fun DailyChart(days: List<DayActivity>, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val max = days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEach { day ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .fillMaxHeight(
                                if (day.count == 0) 0.04f
                                else day.count.toFloat() / max
                            )
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(
                                if (day.count == 0) scheme.onSurface.copy(alpha = 0.08f)
                                else scheme.primary
                            )
                    )
                }
                Text(
                    day.label.take(1),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun CountBar(item: StatCount, max: Int) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                item.label,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                item.count.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onBackground,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(scheme.onSurface.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((item.count.toFloat() / max).coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(scheme.primary)
            )
        }
    }
}

@Composable
private fun GenrePill(label: String, count: Int, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(100.dp),
        color = scheme.surfaceVariant,
        border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RecentRow(item: RecentWatch) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceVariant,
        border = BorderStroke(1.dp, scheme.onSurface.copy(alpha = 0.1f)),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 52.dp, height = 74.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.onSurface.copy(alpha = 0.08f)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = buildList {
                    add(item.apiName)
                    if (item.season != null || item.episode != null) {
                        add("S${item.season ?: 1}E${item.episode ?: 1}")
                    }
                    item.sourceName?.let { add(it) }
                }.filter { it.isNotBlank() }.joinToString("  ")
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(item.updatedAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 7.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(scheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(scheme.primary)
                    )
                }
            }
        }
    }
}
