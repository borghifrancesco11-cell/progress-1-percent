package com.progressone.nativeapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Offline LRU cache of scanned/looked-up barcode products persisted separately
 * at `File(context.filesDir, "barcode_cache.json")` (outside SQLite and user backups).
 */
object FoodBarcodeCache {
    const val MAX_ENTRIES = 250
    const val FILE_NAME = "barcode_cache.json"

    private val lock = Any()
    private var loadedPath: String? = null
    private var memoryCache: LinkedHashMap<String, ProductNutrition>? = null

    /**
     * Parses a persisted JSON cache array into an insertion-ordered (oldest -> newest)
     * [LinkedHashMap]. Malformed JSON or invalid rows are skipped safely.
     */
    fun parseJson(raw: String): LinkedHashMap<String, ProductNutrition> {
        val result = LinkedHashMap<String, ProductNutrition>()
        if (raw.isBlank()) return result
        val array = try {
            JSONArray(raw)
        } catch (_: Exception) {
            return result
        }
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawBarcode = obj.optString("barcode").trim()
            val rawKey = obj.optString("key").trim().ifBlank { rawBarcode }
            val name = obj.optString("name").trim()
            if (rawKey.isBlank() || name.isBlank()) continue

            val kcal = obj.optDouble("kcal", Double.NaN)
            val protein = obj.optDouble("protein", Double.NaN)
            val carbs = obj.optDouble("carbs", Double.NaN)
            val fat = obj.optDouble("fat", Double.NaN)
            if (!kcal.isFinite() || kcal !in 0.0..1000.0) continue
            if (!NutritionMath.checkedMacroPer100g(protein)) continue
            if (!NutritionMath.checkedMacroPer100g(carbs)) continue
            if (!NutritionMath.checkedMacroPer100g(fat)) continue

            val canonicalKey = FoodProductLookup.canonicalBarcode(rawKey)
            val product = ProductNutrition(
                name = name,
                barcode = rawBarcode.ifBlank { canonicalKey },
                kcal = kcal,
                protein = protein,
                carbs = carbs,
                fat = fat,
            )
            result.remove(canonicalKey)
            result[canonicalKey] = product
        }
        while (result.size > MAX_ENTRIES) {
            val eldest = result.entries.iterator().next().key
            result.remove(eldest)
        }
        return result
    }

    /**
     * Serializes cache entries into a JSON array preserving exact LRU order (oldest -> newest).
     */
    fun toJson(entries: Map<String, ProductNutrition>): String {
        val array = JSONArray()
        for ((key, product) in entries) {
            if (key.isBlank()) continue
            val obj = JSONObject()
                .put("key", key)
                .put("name", product.name)
                .put("barcode", product.barcode)
                .put("kcal", product.kcal)
                .put("protein", product.protein)
                .put("carbs", product.carbs)
                .put("fat", product.fat)
            array.put(obj)
        }
        return array.toString()
    }

    /**
     * Inserts or updates [product] as the most-recently-used entry and evicts oldest entries
     * whenever the map exceeds [maxEntries].
     */
    fun putLru(
        map: LinkedHashMap<String, ProductNutrition>,
        product: ProductNutrition,
        maxEntries: Int = MAX_ENTRIES,
    ) {
        if (maxEntries <= 0) {
            map.clear()
            return
        }
        val key = FoodProductLookup.canonicalBarcode(
            product.barcode.filterNot { it == ' ' || it == '-' }.trim()
        )
        if (key.isBlank()) return
        map.remove(key)
        map[key] = product
        while (map.size > maxEntries) {
            val eldestKey = map.entries.iterator().next().key
            map.remove(eldestKey)
        }
    }

    /**
     * Thread-safe offline lookup keyed by canonical barcode.
     * Refreshes LRU recency on hit.
     */
    fun get(context: Context, barcode: String, upcE: Boolean = false): ProductNutrition? {
        val cleaned = barcode.filterNot { it == ' ' || it == '-' }.trim()
        if (cleaned.isBlank()) return null
        val primaryKey = FoodProductLookup.canonicalBarcode(cleaned, upcE)
        val fallbackKey = if (!upcE && cleaned.length == 8 && FoodProductLookup.validBarcode(cleaned, upcE = true)) {
            FoodProductLookup.canonicalBarcode(cleaned, upcE = true).takeIf { it != primaryKey }
        } else {
            null
        }
        val file = File(context.filesDir, FILE_NAME)
        return synchronized(lock) {
            val map = loadLocked(file)
            val hitKey = when {
                map.containsKey(primaryKey) -> primaryKey
                fallbackKey != null && map.containsKey(fallbackKey) -> fallbackKey
                else -> return@synchronized null
            }
            val hit = map[hitKey] ?: return@synchronized null
            val lastKey = map.keys.lastOrNull()
            if (lastKey != hitKey) {
                map.remove(hitKey)
                map[hitKey] = hit
                saveLocked(file, map)
            }
            hit
        }
    }

    /**
     * Thread-safe insert/update persisted atomically to `barcode_cache.json`.
     */
    fun put(context: Context, product: ProductNutrition, upcE: Boolean = false) {
        val cleaned = product.barcode.filterNot { it == ' ' || it == '-' }.trim()
        if (cleaned.isBlank()) return
        val key = FoodProductLookup.canonicalBarcode(cleaned, upcE)
        if (key.isBlank()) return
        val canonicalProduct = if (product.barcode == key) product else product.copy(barcode = key)
        val file = File(context.filesDir, FILE_NAME)
        synchronized(lock) {
            val map = loadLocked(file)
            putLru(map, canonicalProduct, MAX_ENTRIES)
            saveLocked(file, map)
        }
    }

    private fun loadLocked(file: File): LinkedHashMap<String, ProductNutrition> {
        val path = file.absolutePath
        memoryCache?.let { existing ->
            if (loadedPath == path) return existing
        }
        val parsed = if (file.isFile) {
            runCatching { parseJson(file.readText(Charsets.UTF_8)) }.getOrElse { LinkedHashMap() }
        } else {
            LinkedHashMap()
        }
        loadedPath = path
        memoryCache = parsed
        return parsed
    }

    private fun saveLocked(file: File, map: LinkedHashMap<String, ProductNutrition>) {
        runCatching {
            file.parentFile?.mkdirs()
            val payload = toJson(map)
            val temp = File(file.parentFile, ".$FILE_NAME.tmp")
            try {
                temp.writeText(payload, Charsets.UTF_8)
                if (!temp.renameTo(file)) {
                    file.writeText(payload, Charsets.UTF_8)
                }
            } finally {
                if (temp.exists()) temp.delete()
            }
        }
    }
}
