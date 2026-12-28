package com.progressone.nativeapp.data

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DailyQuoteSelectorTest {
    @Test fun catalogHasAtLeast100UniqueBilingualQuotes() {
        val all = DailyQuotesCatalog.all
        assertTrue("Expected >= 100 quotes, got ${all.size}", all.size >= 100)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.textEn.lowercase() }.toSet().size)
        assertEquals(all.size, all.map { it.textIt.lowercase() }.toSet().size)
        assertTrue(all.all { it.textEn.isNotBlank() && it.textIt.isNotBlank() && it.author.isNotBlank() })
    }

    @Test fun selectionIsDeterministicAndContextAware() {
        val date = LocalDate.of(2026, 12, 28)
        assertEquals(QuoteCategory.CONSISTENCY, DailyQuoteSelector.preferredCategory(streak = 10, dailyScore = 80, date = date))
        assertEquals(QuoteCategory.RESTART, DailyQuoteSelector.preferredCategory(streak = 0, dailyScore = 20, date = date))
        assertEquals(
            DailyQuoteSelector.selectQuote(date, 7, 80, 0),
            DailyQuoteSelector.selectQuote(date, 7, 80, 0)
        )
    }

    @Test fun rerollIsCappedAtThreeQuotesPerDayAndDistinct() {
        val date = LocalDate.of(2026, 12, 28)
        val q0 = DailyQuoteSelector.selectQuote(date, 10, 80, 0)
        val q1 = DailyQuoteSelector.selectQuote(date, 10, 80, 1)
        val q2 = DailyQuoteSelector.selectQuote(date, 10, 80, 2)
        val q3 = DailyQuoteSelector.selectQuote(date, 10, 80, 9)
        assertEquals(q2, q3)
        assertEquals(3, setOf(q0.id, q1.id, q2.id).size)
    }
}
