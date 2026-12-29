package com.progressone.nativeapp.ui.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.DailyQuoteSelector
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.ui.*
import java.time.LocalDate

/** Block 2 of Home: discreet daily quote below Hero score; tap cycles up to 3/day. */
@Composable
internal fun TodayQuoteSlot(
    visible: Boolean,
    streak: Int,
    dailyScore: Int,
    store: LocalStore? = null,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val today = LocalDate.now()
    val todayIso = today.toString()
    var rerollCount by remember(store?.revision, todayIso) {
        val savedDate = store?.setting("quote_reroll_date", "").orEmpty()
        val savedCount = if (savedDate == todayIso) {
            store?.setting("quote_reroll_count", "0")?.toIntOrNull()?.coerceIn(0, DailyQuoteSelector.MAX_DAILY_REROLLS) ?: 0
        } else 0
        mutableIntStateOf(savedCount)
    }
    val quote = remember(today, streak, dailyScore, rerollCount) {
        DailyQuoteSelector.selectQuote(today, streak, dailyScore, rerollCount)
    }
    val canReroll = rerollCount < DailyQuoteSelector.MAX_DAILY_REROLLS
    val quoteText = quote.text(AppLocalization.currentLanguage)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusSm))
            .then(
                if (canReroll) Modifier
                    .heightIn(min = 48.dp)
                    .clickable {
                        val next = (rerollCount + 1).coerceAtMost(DailyQuoteSelector.MAX_DAILY_REROLLS)
                        rerollCount = next
                        store?.setSetting("quote_reroll_date", todayIso)
                        store?.setSetting("quote_reroll_count", next.toString())
                    }
                else Modifier
            )
            .padding(horizontal = SpaceSm, vertical = SpaceSm),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "“$quoteText”",
            style = editorialSerifStyle(
                fontSize = androidx.compose.ui.unit.TextUnit(15f, androidx.compose.ui.unit.TextUnitType.Sp),
                lineHeight = androidx.compose.ui.unit.TextUnit(22f, androidx.compose.ui.unit.TextUnitType.Sp),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
                fontStyle = FontStyle.Italic
            ),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
        )
        Text(
            text = buildString {
                append("— ${quote.author}")
                if (canReroll) {
                    append(" · ")
                    append(trf("%d left today", DailyQuoteSelector.MAX_DAILY_REROLLS - rerollCount))
                }
            },
            style = MaterialTheme.typography.labelSmall,
            color = Mist
        )
    }
}
