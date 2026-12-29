package com.progressone.nativeapp.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.progressone.nativeapp.data.KnowledgeLesson
import com.progressone.nativeapp.data.KnowledgeProgressRecord
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.ui.*

/** State for an active Culture PDF TTS audiobook pill inside TodayKnowledgeCard. */
data class CultureResumeState(
    val title: String,
    val pageIndex: Int,
    val totalPages: Int,
    val isPlaying: Boolean
)

/**
 * Block 4 of Today Cockpit: Sophia-inspired Daily Knowledge + integrated Daily Quote + PDF resume pill.
 */
@Composable
internal fun TodayKnowledgeCard(
    showKnowledge: Boolean,
    showQuote: Boolean,
    lesson: KnowledgeLesson,
    lessonProgress: KnowledgeProgressRecord?,
    knowledgeStreak: Int,
    dailyScore: Int,
    store: LocalStore,
    cultureResume: CultureResumeState?,
    onReadLesson: (String) -> Unit,
    onOpenMind: () -> Unit,
    onOpenLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!showKnowledge && !showQuote && cultureResume == null) return
    val lang = AppLocalization.currentLanguage
    val done = lessonProgress?.completed == true

    FrostCard(modifier = modifier.fillMaxWidth()) {
        if (showKnowledge) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Pine)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Eyebrow(
                            "${tr("DAILY KNOWLEDGE")} · ${lesson.discipline.label(lang).uppercase()} · ${lesson.readMinutes} ${tr("MIN")}",
                            Ice
                        )
                        if (done && lessonProgress != null) {
                            Surface(color = AccentWash, shape = RoundedCornerShape(RadiusSm)) {
                                Text(
                                    "✓ ${lessonProgress.quizScore}/${lessonProgress.quizTotal}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Mint
                                )
                            }
                        } else if (knowledgeStreak > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Ice, modifier = Modifier.size(13.dp))
                                Text("${knowledgeStreak}${tr("d")}", style = MaterialTheme.typography.labelSmall, color = Ice)
                            }
                        }
                    }
                    Text(
                        lesson.title.resolve(lang),
                        style = editorialSerifStyle(fontSize = 20.sp, lineHeight = 26.sp),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        lesson.hook.resolve(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpaceSm)
                    ) {
                        FilledTonalButton(
                            onClick = { onReadLesson(lesson.id) },
                            shape = RoundedCornerShape(RadiusSm),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = AccentWash,
                                contentColor = Ice
                            ),
                            modifier = Modifier.heightIn(min = 44.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(if (done) tr("Review lesson") else tr("Read & Quiz"))
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                        TextButton(
                            onClick = onOpenMind,
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(tr("Mind"), color = Mist)
                        }
                    }
                }
            }
        }

        if (cultureResume != null && cultureResume.title.isNotBlank()) {
            if (showKnowledge) SectionDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(RadiusSm))
                    .background(GlassLight)
                    .clickable(onClick = onOpenLibrary)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Headphones, contentDescription = null, tint = Ice, modifier = Modifier.size(16.dp))
                Text(
                    trf("Continue PDF: %s · p.%d", cultureResume.title, cultureResume.pageIndex + 1),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showQuote) {
            if (showKnowledge || cultureResume != null) SectionDivider()
            TodayQuoteSlot(
                visible = true,
                streak = knowledgeStreak,
                dailyScore = dailyScore,
                store = store
            )
        }
    }
}
