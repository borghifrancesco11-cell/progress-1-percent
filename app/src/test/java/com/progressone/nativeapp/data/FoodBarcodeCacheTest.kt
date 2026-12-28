package com.progressone.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodBarcodeCacheTest {

    @Test
    fun parseAndToJsonRoundTripPreservesProductsAndOrder() {
        val initial = LinkedHashMap<String, ProductNutrition>()
        val p1 = ProductNutrition("Latte Parzialmente Scremato", "8000500310427", 46.0, 3.3, 4.9, 1.5)
        val p2 = ProductNutrition("Pasta di Semola", "8076800195057", 359.0, 12.5, 71.2, 2.0)
        FoodBarcodeCache.putLru(initial, p1)
        FoodBarcodeCache.putLru(initial, p2)

        val serialized = FoodBarcodeCache.toJson(initial)
        val restored = FoodBarcodeCache.parseJson(serialized)

        assertEquals(listOf("8000500310427", "8076800195057"), restored.keys.toList())
        assertEquals(p1, restored["8000500310427"])
        assertEquals(p2, restored["8076800195057"])
    }

    @Test
    fun parseJsonHandlesMalformedInputSafely() {
        assertTrue(FoodBarcodeCache.parseJson("").isEmpty())
        assertTrue(FoodBarcodeCache.parseJson("{not_an_array: true}").isEmpty())
        assertTrue(FoodBarcodeCache.parseJson("[invalid json").isEmpty())

        val mixed = """
            [
              "bad_entry",
              {"key": "", "barcode": "", "name": "No code", "kcal": 100, "protein": 5, "carbs": 10, "fat": 4},
              {"key": "8000000000001", "barcode": "8000000000001", "name": "Neg kcal", "kcal": -5, "protein": 5, "carbs": 10, "fat": 4},
              {"key": "8000000000002", "barcode": "8000000000002", "name": "Bad macro", "kcal": 100, "protein": 150, "carbs": 10, "fat": 4},
              {"key": "8000500310427", "barcode": "8000500310427", "name": "Yogurt Greco", "kcal": 59.0, "protein": 10.3, "carbs": 3.6, "fat": 0.4}
            ]
        """.trimIndent()

        val parsed = FoodBarcodeCache.parseJson(mixed)
        assertEquals(1, parsed.size)
        val yogurt = parsed["8000500310427"]
        assertEquals("Yogurt Greco", yogurt?.name)
        assertEquals(59.0, yogurt?.kcal ?: 0.0, 0.001)
    }

    @Test
    fun putLruEvictsLeastRecentlyUsedAtMaxEntries() {
        val map = LinkedHashMap<String, ProductNutrition>()
        val a = ProductNutrition("Item A", "8000000000001", 100.0, 5.0, 15.0, 2.0)
        val b = ProductNutrition("Item B", "8000000000002", 120.0, 6.0, 16.0, 3.0)
        val c = ProductNutrition("Item C", "8000000000003", 140.0, 7.0, 17.0, 4.0)
        val d = ProductNutrition("Item D", "8000000000004", 160.0, 8.0, 18.0, 5.0)
        val e = ProductNutrition("Item E", "8000000000005", 180.0, 9.0, 19.0, 6.0)

        FoodBarcodeCache.putLru(map, a, maxEntries = 3)
        FoodBarcodeCache.putLru(map, b, maxEntries = 3)
        FoodBarcodeCache.putLru(map, c, maxEntries = 3)
        assertEquals(listOf(a.barcode, b.barcode, c.barcode), map.keys.toList())

        // Re-inserting A refreshes its recency, so B becomes the eldest entry.
        val aUpdated = a.copy(name = "Item A Updated")
        FoodBarcodeCache.putLru(map, aUpdated, maxEntries = 3)
        assertEquals(listOf(b.barcode, c.barcode, a.barcode), map.keys.toList())
        assertEquals("Item A Updated", map[a.barcode]?.name)

        // Adding D evicts B (least recently used).
        FoodBarcodeCache.putLru(map, d, maxEntries = 3)
        assertEquals(listOf(c.barcode, a.barcode, d.barcode), map.keys.toList())

        // Adding E evicts C.
        FoodBarcodeCache.putLru(map, e, maxEntries = 3)
        assertEquals(listOf(a.barcode, d.barcode, e.barcode), map.keys.toList())
    }

    @Test
    fun putLruStripsFormattingFromBarcodeKey() {
        val map = LinkedHashMap<String, ProductNutrition>()
        val product = ProductNutrition("Fette Biscottate", "800-0500-310427", 410.0, 11.0, 73.0, 6.5)
        FoodBarcodeCache.putLru(map, product, maxEntries = 10)
        assertEquals(listOf("8000500310427"), map.keys.toList())
    }
}
