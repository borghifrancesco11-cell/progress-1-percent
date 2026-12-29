package com.progressone.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.progressone.nativeapp.ai.AiClient
import com.progressone.nativeapp.ai.AiSettings
import com.progressone.nativeapp.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Full-screen distraction-free editorial reader + interactive 3-question retention quiz.
 * Steps:
 * 0: Hook + 3 crisp insight cards
 * 1: Cross-discipline connection + quote + clickable related lesson
 * 2..4: 3 interactive quiz questions with instant feedback & explanation
 * 5: Summary, personal takeaway note & optional AI Socratic deep-dive (strictly OFF by default)
 */
@Composable
fun KnowledgeReaderScreen(
    store: LocalStore,
    lessonId: String,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val lang = AppLocalization.currentLanguage
    val lesson = remember(lessonId) { KnowledgeCatalog.byId(lessonId) ?: KnowledgeEngine.todayLesson() }
    val todayIso = LocalDate.now().toString()
    val existing = remember(store.revision, lesson.id) { store.find("knowledge_progress", lesson.id) }
    val isBookmarked = existing?.optBoolean("bookmarked", false) == true

    var step by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedAnswers by remember(lesson.id) { mutableStateOf(mapOf<Int, Int>()) }
    var noteText by remember(lesson.id) { mutableStateOf(existing?.optString("note").orEmpty()) }
    var noteSaved by remember(lesson.id) { mutableStateOf(false) }
    var aiBusy by remember(lesson.id) { mutableStateOf(false) }
    var aiReply by remember(lesson.id) { mutableStateOf<String?>(null) }

    val aiSettings = remember(store.revision) { AiSettings.load(store) }
    val aiHost = remember(aiSettings.endpoint) {
        AiClient.validateEndpoint(aiSettings.endpoint).getOrNull()?.host.orEmpty()
    }
    val scope = rememberCoroutineScope()

    val quizCount = lesson.quiz.size
    val totalSteps = 2 + quizCount + 1 // 0: cards, 1: connection, 2..4: quiz, 5: summary
    val progressFrac = ((step + 1).toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
    val correctCount = remember(selectedAnswers, lesson.id) {
        lesson.quiz.indices.count { idx -> selectedAnswers[idx] == lesson.quiz[idx].correctIndex }
    }
    val relatedLesson = remember(lesson.relatedLessonId) { KnowledgeCatalog.byId(lesson.relatedLessonId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Night)
    ) {
        // Slim reading progress bar + bookmark row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = SpaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GlassLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFrac)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(Ice)
                )
            }
            Text(
                "${step + 1}/$totalSteps",
                style = MaterialTheme.typography.labelSmall,
                color = Mist
            )
            IconButton(
                onClick = { KnowledgeEngine.toggleBookmark(store, lesson.id) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) tr("Remove bookmark") else tr("Bookmark lesson"),
                    tint = if (isBookmarked) Ice else Mist
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = SpaceSm),
            verticalArrangement = Arrangement.spacedBy(SpaceMd)
        ) {
            Eyebrow("${lesson.discipline.label(lang).uppercase()} · ${lesson.readMinutes} ${tr("MIN")}", Ice)

            when {
                // Step 0: Hook + 3 Insight Cards
                step == 0 -> {
                    Text(
                        lesson.title.resolve(lang),
                        style = editorialSerifStyle(fontSize = 26.sp, lineHeight = 33.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        lesson.hook.resolve(lang),
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                        color = Mist
                    )
                    SectionDivider()
                    lesson.cards.forEachIndexed { idx, card ->
                        FrostCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "0${idx + 1} · ${card.heading.resolve(lang)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Ice
                            )
                            Text(
                                card.body.resolve(lang),
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Step 1: Cross-discipline Connection + Quote
                step == 1 -> {
                    Text(
                        tr("The deeper connection"),
                        style = editorialSerifStyle(fontSize = 24.sp, lineHeight = 30.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    HeroSurface(modifier = Modifier.fillMaxWidth()) {
                        Eyebrow("CONNECTING IDEAS", Ice)
                        Text(
                            lesson.connection.resolve(lang),
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (relatedLesson != null) {
                            Spacer(Modifier.height(SpaceXs))
                            Surface(
                                color = AccentWash,
                                shape = RoundedCornerShape(RadiusSm),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSm))
                                    .clickable { onOpenLesson(relatedLesson.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "${tr("Related")}: ${relatedLesson.title.resolve(lang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Ice,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Ice, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = SpaceSm),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Pine)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "“${lesson.quoteText.resolve(lang)}”",
                                style = editorialSerifStyle(fontSize = 19.sp, lineHeight = 27.sp, fontWeight = FontWeight.Normal, fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text("— ${lesson.quoteAuthor}", style = MaterialTheme.typography.labelMedium, color = Mist)
                        }
                    }
                }

                // Steps 2..4: Interactive Retention Quiz
                step in 2 until (2 + quizCount) -> {
                    val qIdx = step - 2
                    val question = lesson.quiz[qIdx]
                    val chosen = selectedAnswers[qIdx]
                    Eyebrow("${tr("RETENTION CHECK")} · ${qIdx + 1}/$quizCount", Mint)
                    Text(
                        question.prompt.resolve(lang),
                        style = editorialSerifStyle(fontSize = 22.sp, lineHeight = 30.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(SpaceXs))
                    question.options.forEachIndexed { optIdx, opt ->
                        val isChosen = chosen == optIdx
                        val isCorrect = optIdx == question.correctIndex
                        val bg = when {
                            chosen == null -> Glass
                            isCorrect -> AccentWash
                            isChosen -> Danger.copy(alpha = 0.16f)
                            else -> Glass
                        }
                        val border = when {
                            chosen == null -> OutlineSubtle
                            isCorrect -> Mint
                            isChosen -> Danger
                            else -> OutlineSubtle
                        }
                        val fg = when {
                            chosen == null -> MaterialTheme.colorScheme.onBackground
                            isCorrect -> Ice
                            isChosen -> Danger
                            else -> Mist
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .clip(RoundedCornerShape(RadiusMd))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(RadiusMd))
                                .clickable(enabled = chosen == null) {
                                    selectedAnswers = selectedAnswers + (qIdx to optIdx)
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                opt.resolve(lang),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isChosen || (chosen != null && isCorrect)) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = fg,
                                modifier = Modifier.weight(1f)
                            )
                            if (chosen != null && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Mint, modifier = Modifier.size(20.dp))
                            } else if (chosen != null && isChosen) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = Danger, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    if (chosen != null) {
                        val right = chosen == question.correctIndex
                        FrostCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
                            Eyebrow(if (right) "CORRECT" else "NOT QUITE", if (right) Mint else Warning)
                            Text(
                                question.explanation.resolve(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Final Step: Summary + Takeaway Note + Optional AI Socratic Deep-Dive
                else -> {
                    HeroSurface(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                        ) {
                            ProgressRing(
                                progress = if (quizCount > 0) correctCount.toFloat() / quizCount else 1f,
                                sizeDp = 82.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Eyebrow("LESSON COMPLETE", Mint)
                                Text(
                                    lesson.title.resolve(lang),
                                    style = editorialSerifStyle(fontSize = 19.sp, lineHeight = 25.sp),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    trf("Quiz score: %d/%d", correctCount, quizCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Mist
                                )
                            }
                        }
                    }

                    // Personal Takeaway Note
                    FrostCard(modifier = Modifier.fillMaxWidth()) {
                        Eyebrow("YOUR TAKEAWAY", Ice)
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = {
                                noteText = it.take(500)
                                noteSaved = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(tr("One line to remember this idea…")) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(RadiusSm)
                        )
                        TextButton(
                            onClick = {
                                KnowledgeEngine.saveNote(store, lesson.id, noteText)
                                noteSaved = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (noteSaved) tr("Saved ✓") else tr("Save note"), color = Ice)
                        }
                    }

                    // Optional External AI Socratic Deep-Dive (strictly hidden unless AI is configured)
                    if (aiSettings.isConfigured) {
                        FrostCard(modifier = Modifier.fillMaxWidth()) {
                            Eyebrow("SOCRATIC DEEP-DIVE · OPTIONAL AI", Ice)
                            Text(
                                if (aiHost.isNotBlank()) trf("Sends only the lesson title & discipline to %s.", aiHost)
                                else tr("Sends only the lesson title & discipline to your configured endpoint."),
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist
                            )
                            if (!aiReply.isNullOrBlank()) {
                                Text(
                                    aiReply.orEmpty(),
                                    style = editorialSerifStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, fontStyle = FontStyle.Italic),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!aiBusy) {
                                        scope.launch {
                                            aiBusy = true
                                            val res = AiClient.askSocraticDeepDive(
                                                settings = aiSettings,
                                                lessonTitle = lesson.title.resolve(lang),
                                                discipline = lesson.discipline.label(lang),
                                                language = lang
                                            )
                                            aiBusy = false
                                            aiReply = res.text.takeIf { res.isAi && it.isNotBlank() }
                                        }
                                    }
                                },
                                enabled = !aiBusy,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(RadiusSm)
                            ) {
                                Text(if (aiBusy) tr("Thinking…") else tr("Ask a Socratic question"))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(SpaceLg))
        }

        // Bottom Navigation Bar for Reading Flow
        Surface(color = Glass, tonalElevation = 0.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0 && step < totalSteps - 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(RadiusSm)
                    ) {
                        Text(tr("Back"))
                    }
                }
                val isQuizStep = step in 2 until (2 + quizCount)
                val canAdvance = !isQuizStep || selectedAnswers.containsKey(step - 2)
                Button(
                    onClick = {
                        when {
                            step < totalSteps - 2 -> step++
                            step == totalSteps - 2 -> {
                                KnowledgeEngine.saveLessonResult(
                                    store = store,
                                    lessonId = lesson.id,
                                    date = todayIso,
                                    quizScore = correctCount,
                                    quizTotal = quizCount,
                                    note = noteText.takeIf { it.isNotBlank() }
                                )
                                step++
                            }
                            else -> onBack()
                        }
                    },
                    enabled = canAdvance,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(RadiusSm),
                    colors = ButtonDefaults.buttonColors(containerColor = Ice, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text(
                        when {
                            step == 0 -> tr("Key connection")
                            step == 1 -> tr("Start quiz")
                            step == totalSteps - 2 -> tr("Finish lesson")
                            step == totalSteps - 1 -> tr("Done")
                            else -> tr("Next question")
                        }
                    )
                }
            }
        }
    }
}
