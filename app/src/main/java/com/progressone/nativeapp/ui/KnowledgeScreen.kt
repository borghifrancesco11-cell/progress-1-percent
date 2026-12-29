package com.progressone.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.progressone.nativeapp.data.*
import java.time.LocalDate

private enum class KnowledgeFilter { ALL, SAVED }

/**
 * Sophia-inspired Daily Knowledge Studio:
 * - Editorial hero with streak, completed lessons, quiz accuracy & 7-discipline mastery bars
 * - Today's featured micro-lesson
 * - Filterable catalog of 35 offline bilingual lessons
 * - Daily Wisdom & Quotes section
 */
@Composable
fun KnowledgeScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    onOpenLesson: (String) -> Unit
) {
    val lang = AppLocalization.currentLanguage
    val today = LocalDate.now()
    val todayIso = today.toString()
    val catalog = KnowledgeCatalog.all
    val summary = remember(snapshot.knowledgeProgress, todayIso) {
        KnowledgeEngine.summary(snapshot, todayIso, catalog)
    }
    val progressMap = remember(snapshot.knowledgeProgress) {
        KnowledgeEngine.progressByLessonId(snapshot.knowledgeProgress)
    }
    val featuredLesson = remember(today) {
        KnowledgeEngine.todayLesson(today, catalog)
    }
    val featuredProgress = progressMap[featuredLesson.id]

    var selectedDiscipline by remember { mutableStateOf<KnowledgeDiscipline?>(null) }
    var filterMode by remember { mutableStateOf(KnowledgeFilter.ALL) }

    val filteredLessons = remember(selectedDiscipline, filterMode, progressMap, catalog) {
        catalog.filter { lesson ->
            when {
                selectedDiscipline != null -> lesson.discipline == selectedDiscipline
                filterMode == KnowledgeFilter.SAVED -> progressMap[lesson.id]?.bookmarked == true
                else -> true
            }
        }
    }

    var quoteReroll by remember(store.revision, todayIso) {
        val savedDate = store.setting("quote_reroll_date", "")
        val savedCount = if (savedDate == todayIso) {
            store.setting("quote_reroll_count", "0").toIntOrNull()?.coerceIn(0, DailyQuoteSelector.MAX_DAILY_REROLLS) ?: 0
        } else 0
        mutableIntStateOf(savedCount)
    }
    val dailyQuote = remember(today, summary.streakDays, summary.todayBestScorePct, quoteReroll) {
        DailyQuoteSelector.selectQuote(today, summary.streakDays, summary.todayBestScorePct ?: 50, quoteReroll)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceSm),
        verticalArrangement = Arrangement.spacedBy(SpaceMd)
    ) {
        // 1. Editorial Knowledge Hero
        item {
            HeroSurface(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Eyebrow("DAILY KNOWLEDGE STUDIO", Ice)
                        Text(
                            tr("Five minutes a day"),
                            style = editorialSerifStyle(fontSize = 22.sp, lineHeight = 28.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Surface(
                        color = AccentWash,
                        shape = RoundedCornerShape(RadiusLg)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Ice, modifier = Modifier.size(15.dp))
                            Text(
                                "${summary.streakDays}${tr("d")}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Ice
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = SpaceXs),
                    horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                ) {
                    StatColumn(
                        label = tr("COMPLETED"),
                        value = "${summary.completedCount}/${summary.totalCount}",
                        modifier = Modifier.weight(1f)
                    )
                    StatColumn(
                        label = tr("QUIZ ACCURACY"),
                        value = summary.averageQuizAccuracyPct?.let { "$it%" } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    StatColumn(
                        label = tr("SAVED"),
                        value = "${summary.bookmarkedIds.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
                SectionDivider(modifier = Modifier.padding(vertical = SpaceXs))
                // Compact 7-discipline mastery bars (tappable to filter)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    KnowledgeDiscipline.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { discipline ->
                                val (done, total) = summary.disciplineMastery[discipline] ?: (0 to 5)
                                val frac = if (total > 0) done.toFloat() / total else 0f
                                val active = selectedDiscipline == discipline
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(RadiusSm))
                                        .clickable {
                                            filterMode = KnowledgeFilter.ALL
                                            selectedDiscipline = if (active) null else discipline
                                        }
                                        .padding(vertical = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            discipline.label(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Ice else Mist,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            "$done/$total",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done > 0) Mint else Mist
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(GlassLight)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(frac.coerceIn(0f, 1f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(if (active) BrandHighlight else Ice)
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 2. Today's Featured Lesson
        item {
            TodaySpotlightLessonCard(
                lesson = featuredLesson,
                progress = featuredProgress,
                lang = lang,
                onOpen = { onOpenLesson(featuredLesson.id) }
            )
        }

        // 3. Discipline Filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                item {
                    KnowledgeFilterPill(
                        label = tr("All"),
                        selected = selectedDiscipline == null && filterMode == KnowledgeFilter.ALL,
                        onClick = {
                            selectedDiscipline = null
                            filterMode = KnowledgeFilter.ALL
                        }
                    )
                }
                item {
                    KnowledgeFilterPill(
                        label = tr("Saved"),
                        selected = selectedDiscipline == null && filterMode == KnowledgeFilter.SAVED,
                        onClick = {
                            selectedDiscipline = null
                            filterMode = KnowledgeFilter.SAVED
                        }
                    )
                }
                items(KnowledgeDiscipline.entries) { discipline ->
                    KnowledgeFilterPill(
                        label = discipline.label(lang),
                        selected = selectedDiscipline == discipline,
                        onClick = {
                            filterMode = KnowledgeFilter.ALL
                            selectedDiscipline = if (selectedDiscipline == discipline) null else discipline
                        }
                    )
                }
            }
        }

        // 4. Lesson Library
        if (filteredLessons.isEmpty()) {
            item {
                EmptyPanel(
                    title = "No saved lessons yet",
                    subtitle = "Bookmark any lesson while reading to keep it handy here.",
                    icon = Icons.Rounded.BookmarkBorder,
                    actionLabel = "Show all lessons",
                    onAdd = {
                        selectedDiscipline = null
                        filterMode = KnowledgeFilter.ALL
                    }
                )
            }
        } else {
            items(filteredLessons, key = { it.id }) { lesson ->
                LessonRowCard(
                    lesson = lesson,
                    progress = progressMap[lesson.id],
                    lang = lang,
                    onClick = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { KnowledgeEngine.toggleBookmark(store, lesson.id) }
                )
            }
        }

        // 5. Integrated Daily Quote & Wisdom Browser
        item {
            val canReroll = quoteReroll < DailyQuoteSelector.MAX_DAILY_REROLLS
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Eyebrow("DAILY WISDOM", Ice)
                    if (canReroll) {
                        Text(
                            trf("%d left today", DailyQuoteSelector.MAX_DAILY_REROLLS - quoteReroll),
                            style = MaterialTheme.typography.labelSmall,
                            color = Mist
                        )
                    }
                }
                Text(
                    "“${dailyQuote.text(lang)}”",
                    style = editorialSerifStyle(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.Normal, fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("— ${dailyQuote.author}", style = MaterialTheme.typography.labelMedium, color = Mist)
                    if (canReroll) {
                        TextButton(
                            onClick = {
                                val next = (quoteReroll + 1).coerceAtMost(DailyQuoteSelector.MAX_DAILY_REROLLS)
                                quoteReroll = next
                                store.setSetting("quote_reroll_date", todayIso)
                                store.setSetting("quote_reroll_count", next.toString())
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Ice)
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Next quote"), color = Ice)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun StatColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Mist, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

@Composable
private fun KnowledgeFilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(RadiusLg)
    Box(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(if (selected) AccentWash else Glass)
            .border(1.dp, if (selected) Ice.copy(alpha = 0.55f) else OutlineSubtle, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Ice else Mist,
            maxLines = 1
        )
    }
}

@Composable
private fun TodaySpotlightLessonCard(
    lesson: KnowledgeLesson,
    progress: KnowledgeProgressRecord?,
    lang: String,
    onOpen: () -> Unit
) {
    val done = progress?.completed == true
    FrostCard(
        modifier = Modifier.fillMaxWidth(),
        highlighted = true,
        onClick = onOpen
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Pine)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Eyebrow("${tr("TODAY'S LESSON")} · ${lesson.discipline.label(lang).uppercase()} · ${lesson.readMinutes} ${tr("MIN")}", Ice)
                    if (done && progress != null) {
                        Surface(color = AccentWash, shape = RoundedCornerShape(RadiusSm)) {
                            Text(
                                "✓ ${progress.quizScore}/${progress.quizTotal}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Mint
                            )
                        }
                    }
                }
                Text(
                    lesson.title.resolve(lang),
                    style = editorialSerifStyle(fontSize = 21.sp, lineHeight = 27.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    lesson.hook.resolve(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                FilledTonalButton(
                    onClick = onOpen,
                    shape = RoundedCornerShape(RadiusSm),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = AccentWash, contentColor = Ice),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (done) tr("Review lesson") else tr("Read & Quiz"))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun LessonRowCard(
    lesson: KnowledgeLesson,
    progress: KnowledgeProgressRecord?,
    lang: String,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val done = progress?.completed == true
    val saved = progress?.bookmarked == true
    FrostCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${lesson.discipline.label(lang).uppercase()} · ${lesson.readMinutes} ${tr("MIN")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (done) Mint else Mist
                    )
                    if (done && progress != null) {
                        Text(
                            "· ${progress.quizScore}/${progress.quizTotal}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Ice
                        )
                    }
                }
                Text(
                    lesson.title.resolve(lang),
                    style = editorialSerifStyle(fontSize = 17.sp, lineHeight = 23.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (saved) tr("Remove bookmark") else tr("Bookmark lesson"),
                    tint = if (saved) Ice else Mist
                )
            }
        }
    }
}
