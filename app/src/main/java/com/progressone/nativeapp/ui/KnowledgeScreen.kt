package com.progressone.nativeapp.ui

import androidx.compose.animation.AnimatedVisibility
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
 * Calm Material 3 Daily Knowledge Studio:
 * 1. Featured Today's Lesson hero with streak chip
 * 2. Collapsible progress bar row (collapsed by default to avoid visual clutter)
 * 3. Standard M3 capsule FilterChips
 * 4. Minimal lesson rows
 * 5. Quiet Daily Wisdom card at bottom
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
    var showMastery by remember { mutableStateOf(false) }
    var showCatalog by remember { mutableStateOf(false) }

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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Featured Today's Lesson Hero
        item {
            val done = featuredProgress?.completed == true
            HeroSurface(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenLesson(featuredLesson.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${tr("TODAY'S LESSON")} · ${featuredLesson.discipline.label(lang).uppercase()} · ${featuredLesson.readMinutes} ${tr("MIN")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ice,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(SpaceSm))
                    Surface(
                        color = AccentWash,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Ice, modifier = Modifier.size(13.dp))
                            Text(
                                "${summary.streakDays}${tr("d")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Ice
                            )
                        }
                    }
                }
                Text(
                    featuredLesson.title.resolve(lang),
                    style = editorialSerifStyle(fontSize = 22.sp, lineHeight = 28.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    featuredLesson.hook.resolve(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = { onOpenLesson(featuredLesson.id) },
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text(if (done) tr("Review lesson") else tr("Read & Quiz"))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        // 2. Single Collapsible Progress Card (collapsed by default)
        item {
            FrostCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showMastery = !showMastery }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "${summary.completedCount}/${summary.totalCount}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ice
                        )
                        Text(
                            summary.averageQuizAccuracyPct?.let { "${tr("QUIZ ACCURACY")}: $it%" }
                                ?: tr("COMPLETED"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Mist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        if (showMastery) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = Mist
                    )
                }
                AnimatedVisibility(visible = showMastery) {
                    Column(
                        modifier = Modifier.padding(top = SpaceSm),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KnowledgeDiscipline.entries.forEach { discipline ->
                            val (done, total) = summary.disciplineMastery[discipline] ?: (0 to 5)
                            val frac = if (total > 0) done.toFloat() / total else 0f
                            val active = selectedDiscipline == discipline
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(RadiusSm))
                                    .clickable {
                                        filterMode = KnowledgeFilter.ALL
                                        selectedDiscipline = if (active) null else discipline
                                        showCatalog = true
                                    }
                                    .padding(vertical = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        discipline.label(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) Ice else MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        "$done/$total",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (done > 0) Mint else Mist
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { frac.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(4.dp),
                                    color = if (active) BrandHighlight else Ice,
                                    trackColor = GlassLight
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Collapsible Catalog Dropdown (filter chips + all lessons & quizzes)
        item {
            FrostCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showCatalog = !showCatalog }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            tr("All lessons & quizzes"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val subtitle = when {
                            selectedDiscipline != null -> "${selectedDiscipline!!.label(lang)} · ${trf("%d lessons", filteredLessons.size)}"
                            filterMode == KnowledgeFilter.SAVED -> "${tr("Saved")} · ${trf("%d lessons", filteredLessons.size)}"
                            else -> trf("%d lessons", filteredLessons.size)
                        }
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        if (showCatalog) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = Mist
                    )
                }
            }
        }

        if (showCatalog) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                    item {
                        FilterChip(
                            selected = selectedDiscipline == null && filterMode == KnowledgeFilter.ALL,
                            onClick = {
                                selectedDiscipline = null
                                filterMode = KnowledgeFilter.ALL
                            },
                            label = { Text(tr("All")) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedDiscipline == null && filterMode == KnowledgeFilter.SAVED,
                            onClick = {
                                selectedDiscipline = null
                                filterMode = KnowledgeFilter.SAVED
                            },
                            label = { Text(tr("Saved")) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                    items(KnowledgeDiscipline.entries) { discipline ->
                        FilterChip(
                            selected = selectedDiscipline == discipline,
                            onClick = {
                                filterMode = KnowledgeFilter.ALL
                                selectedDiscipline = if (selectedDiscipline == discipline) null else discipline
                            },
                            label = { Text(discipline.label(lang)) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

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
                    val done = progressMap[lesson.id]?.completed == true
                    val saved = progressMap[lesson.id]?.bookmarked == true
                    val score = progressMap[lesson.id]
                    FrostCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenLesson(lesson.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    lesson.title.resolve(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    buildString {
                                        append(lesson.discipline.label(lang))
                                        append(" · ${lesson.readMinutes} ${tr("min")}")
                                        if (done && score != null) {
                                            append(" · ✓ ${score.quizScore}/${score.quizTotal}")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (done) Mint else Mist,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { KnowledgeEngine.toggleBookmark(store, lesson.id) },
                                modifier = Modifier.size(44.dp)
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
            }
        }

        // 5. Quiet Daily Wisdom Card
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
                        TextButton(
                            onClick = {
                                val next = (quoteReroll + 1).coerceAtMost(DailyQuoteSelector.MAX_DAILY_REROLLS)
                                quoteReroll = next
                                store.setSetting("quote_reroll_date", todayIso)
                                store.setSetting("quote_reroll_count", next.toString())
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.heightIn(min = 36.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp), tint = Ice)
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Next quote"), style = MaterialTheme.typography.labelMedium, color = Ice)
                        }
                    }
                }
                Text(
                    "“${dailyQuote.text(lang)}”",
                    style = editorialSerifStyle(fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Normal, fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text("— ${dailyQuote.author}", style = MaterialTheme.typography.labelSmall, color = Mist)
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}
