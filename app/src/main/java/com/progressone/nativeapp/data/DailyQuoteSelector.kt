package com.progressone.nativeapp.data

import java.time.LocalDate
import kotlin.math.abs

/** Deterministic, context-aware offline quote selector (1 daily quote + up to 2 taps = 3/day). */
object DailyQuoteSelector {
    const val MAX_DAILY_REROLLS = 2

    fun preferredCategory(streak: Int, dailyScore: Int, date: LocalDate): QuoteCategory = when {
        streak >= 5 -> QuoteCategory.CONSISTENCY
        dailyScore in 0..39 || streak == 0 -> QuoteCategory.RESTART
        else -> when (abs(date.dayOfYear) % 3) {
            0 -> QuoteCategory.DISCIPLINE
            1 -> QuoteCategory.FOCUS
            else -> QuoteCategory.PATIENCE
        }
    }

    fun selectQuote(
        date: LocalDate,
        streak: Int,
        dailyScore: Int,
        rerollIndex: Int = 0,
        catalog: List<DailyQuote> = DailyQuotesCatalog.all
    ): DailyQuote {
        require(catalog.isNotEmpty()) { "Quote catalog must not be empty" }
        val boundedReroll = rerollIndex.coerceIn(0, MAX_DAILY_REROLLS)
        val category = preferredCategory(streak, dailyScore, date)
        val pool = catalog.filter { it.category == category }.ifEmpty { catalog }
        val baseIndex = Math.floorMod(date.toEpochDay().toInt() * 31 + category.ordinal * 17, pool.size)
        val step = if (pool.size > 1) 1 + (Math.floorMod(date.dayOfYear, pool.size - 1)) else 0
        val idx = (baseIndex + boundedReroll * step) % pool.size
        return pool[idx]
    }
}
