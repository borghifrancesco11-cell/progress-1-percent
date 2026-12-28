package com.progressone.nativeapp.foodvision

import android.content.Context
import org.json.JSONArray
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Offline Italian food entry backed by `assets/italian_foods.json`.
 * Nutritional values are per 100g (cooked/as-served for prepared dishes).
 */
data class ItalianFoodItem(
    val id: String,
    val nameIt: String,
    val nameEn: String,
    val aliases: List<String>,
    val category: String,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val defaultServingGrams: Double,
    val servingLabelIt: String,
    val servingLabelEn: String,
    val healthScore: Int,
)

object ItalianFoodCatalog {
    const val ASSET_NAME = "italian_foods.json"

    private val COMBINING_MARKS = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val NON_ALNUM = Regex("[^a-z0-9]+")

    private val lock = Any()

    @Volatile
    private var cached: List<ItalianFoodItem>? = null

    /**
     * Parses a JSON array of Italian food entries, skipping any malformed items safely.
     * Pure JVM helper with no Android dependencies.
     */
    fun parseJson(rawJson: String): List<ItalianFoodItem> {
        if (rawJson.isBlank()) return emptyList()
        val array = try {
            JSONArray(rawJson)
        } catch (_: Exception) {
            return emptyList()
        }
        val result = ArrayList<ItalianFoodItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val nameIt = obj.optString("nameIt").trim()
            val nameEn = obj.optString("nameEn").trim()
            val category = obj.optString("category").trim()
            if (id.isBlank() || (nameIt.isBlank() && nameEn.isBlank())) continue

            val kcal = obj.optDouble("kcalPer100g", Double.NaN)
            val protein = obj.optDouble("proteinPer100g", Double.NaN)
            val carbs = obj.optDouble("carbsPer100g", Double.NaN)
            val fat = obj.optDouble("fatPer100g", Double.NaN)
            val servingGrams = obj.optDouble("defaultServingGrams", Double.NaN)
            if (!kcal.isFinite() || kcal !in 0.0..1000.0) continue
            if (!protein.isFinite() || protein !in 0.0..100.0) continue
            if (!carbs.isFinite() || carbs !in 0.0..100.0) continue
            if (!fat.isFinite() || fat !in 0.0..100.0) continue
            if (!servingGrams.isFinite() || servingGrams <= 0.0 || servingGrams > 10_000.0) continue

            val aliasesJson = obj.optJSONArray("aliases")
            val aliases = if (aliasesJson != null) {
                buildList(aliasesJson.length()) {
                    for (j in 0 until aliasesJson.length()) {
                        val alias = aliasesJson.optString(j).trim()
                        if (alias.isNotBlank()) add(alias)
                    }
                }
            } else {
                emptyList()
            }

            val servingLabelIt = obj.optString("servingLabelIt").trim()
            val servingLabelEn = obj.optString("servingLabelEn").trim()
            val healthScore = obj.optInt("healthScore", 65).coerceIn(0, 100)

            result.add(
                ItalianFoodItem(
                    id = id,
                    nameIt = nameIt,
                    nameEn = nameEn,
                    aliases = aliases,
                    category = category,
                    kcalPer100g = kcal,
                    proteinPer100g = protein,
                    carbsPer100g = carbs,
                    fatPer100g = fat,
                    defaultServingGrams = servingGrams,
                    servingLabelIt = servingLabelIt,
                    servingLabelEn = servingLabelEn,
                    healthScore = healthScore,
                )
            )
        }
        return result
    }

    /**
     * Normalizes text for accent- and punctuation-insensitive matching:
     * lowercases, strips Unicode combining diacritics, and collapses non-alphanumeric separators.
     */
    fun normalize(text: String): String {
        if (text.isBlank()) return ""
        val decomposed = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        val ascii = COMBINING_MARKS.replace(decomposed, "")
        return NON_ALNUM.replace(ascii, " ").trim()
    }

    /**
     * Accent-insensitive ranked search across `nameIt`, `nameEn`, `aliases`, and `category`.
     * Ranking order: exact match > prefix match > word-start match > substring match.
     * Returns an empty list for blank queries so callers display suggestions only on active input.
     */
    fun search(
        items: List<ItalianFoodItem>,
        query: String,
        limit: Int = 12,
    ): List<ItalianFoodItem> {
        if (limit <= 0 || items.isEmpty()) return emptyList()
        val q = normalize(query)
        if (q.isEmpty()) return emptyList()
        val qTokens = q.split(' ').filter { it.isNotEmpty() }

        return items
            .mapNotNull { item ->
                val score = scoreItalianItem(item, q, qTokens)
                if (score > 0) item to score else null
            }
            .sortedWith(
                compareByDescending<Pair<ItalianFoodItem, Int>> { it.second }
                    .thenBy { it.first.nameIt.length }
                    .thenBy { it.first.nameIt }
            )
            .take(limit)
            .map { it.first }
    }

    /**
     * Accent-insensitive ranked search over global [FoodDishInfo] entries (e.g. `FoodDatabase.allDishes()`).
     */
    fun searchGlobalDishes(
        dishes: List<FoodDishInfo>,
        query: String,
        limit: Int = 8,
    ): List<FoodDishInfo> {
        if (limit <= 0 || dishes.isEmpty()) return emptyList()
        val q = normalize(query)
        if (q.isEmpty()) return emptyList()
        val qTokens = q.split(' ').filter { it.isNotEmpty() }

        return dishes
            .mapNotNull { dish ->
                val nameScore = scoreField(dish.displayName, q, qTokens, priorityBonus = 6)
                val idScore = scoreField(dish.id, q, qTokens, priorityBonus = 4)
                val categoryScore = scoreField(dish.category, q, qTokens, priorityBonus = 0)
                val best = maxOf(nameScore, idScore, categoryScore)
                if (best > 0) dish to best else null
            }
            .sortedWith(
                compareByDescending<Pair<FoodDishInfo, Int>> { it.second }
                    .thenBy { it.first.displayName.length }
                    .thenBy { it.first.displayName }
            )
            .take(limit)
            .map { it.first }
    }

    /** Finds an item by exact ID (trimmed, case-insensitive). */
    fun findById(items: List<ItalianFoodItem>, id: String): ItalianFoodItem? {
        val clean = id.trim()
        if (clean.isEmpty()) return null
        return items.firstOrNull { it.id.equals(clean, ignoreCase = true) }
    }

    /**
     * Converts an [ItalianFoodItem] into a [FoodDishInfo] localized for `"it"` or `"en"`.
     */
    fun toFoodDishInfo(item: ItalianFoodItem, language: String = "en"): FoodDishInfo {
        val isItalian = language.equals("it", ignoreCase = true)
        val displayName = if (isItalian) {
            item.nameIt.ifBlank { item.nameEn }
        } else {
            item.nameEn.ifBlank { item.nameIt }
        }
        val servingLabel = if (isItalian) {
            item.servingLabelIt.ifBlank { item.servingLabelEn }
        } else {
            item.servingLabelEn.ifBlank { item.servingLabelIt }
        }
        val grams = item.defaultServingGrams.roundToInt()
        val tip = if (servingLabel.isNotBlank()) {
            if (isItalian) "Porzione tipica: $servingLabel ($grams g)"
            else "Typical serving: $servingLabel ($grams g)"
        } else {
            if (isItalian) "Porzione standard: $grams g"
            else "Standard serving: $grams g"
        }
        return FoodDishInfo(
            id = item.id,
            displayName = displayName,
            defaultServingGrams = item.defaultServingGrams,
            kcalPer100g = item.kcalPer100g,
            proteinPer100g = item.proteinPer100g,
            carbsPer100g = item.carbsPer100g,
            fatPer100g = item.fatPer100g,
            category = item.category,
            healthScore = item.healthScore,
            tip = tip,
        )
    }

    /**
     * Thread-safe lazy loader reading `assets/italian_foods.json` once.
     * Returns an empty list safely if the asset is missing or unreadable.
     */
    fun load(context: Context): List<ItalianFoodItem> {
        cached?.let { return it }
        return synchronized(lock) {
            cached?.let { return@synchronized it }
            val loaded = try {
                context.assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { reader ->
                    parseJson(reader.readText())
                }
            } catch (_: Exception) {
                emptyList()
            }
            cached = loaded
            loaded
        }
    }

    private fun scoreItalianItem(item: ItalianFoodItem, q: String, qTokens: List<String>): Int {
        var best = maxOf(
            scoreField(item.nameIt, q, qTokens, priorityBonus = 6),
            scoreField(item.nameEn, q, qTokens, priorityBonus = 6),
            scoreField(item.category, q, qTokens, priorityBonus = 0),
        )
        for (alias in item.aliases) {
            val s = scoreField(alias, q, qTokens, priorityBonus = 4)
            if (s > best) best = s
        }
        if (best == 0 && qTokens.size > 1) {
            val combined = normalize(
                buildString {
                    append(item.nameIt).append(' ')
                    append(item.nameEn).append(' ')
                    for (alias in item.aliases) {
                        append(alias).append(' ')
                    }
                    append(item.category)
                }
            )
            if (qTokens.all { combined.contains(it) }) {
                best = 15
            }
        }
        return best
    }

    private fun scoreField(raw: String, q: String, qTokens: List<String>, priorityBonus: Int): Int {
        val field = normalize(raw)
        if (field.isEmpty()) return 0
        val base = when {
            field == q -> 100
            field.startsWith(q) -> 80
            field.contains(" $q") -> 60
            field.contains(q) -> 40
            qTokens.size > 1 -> {
                val words = field.split(' ')
                when {
                    qTokens.all { token -> words.any { it.startsWith(token) } } -> 30
                    qTokens.all { token -> field.contains(token) } -> 20
                    else -> 0
                }
            }
            else -> 0
        }
        return if (base > 0) base + priorityBonus else 0
    }
}
