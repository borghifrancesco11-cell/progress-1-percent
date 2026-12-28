package com.progressone.nativeapp.foodvision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

class ItalianFoodCatalogTest {

    private fun loadAssetCatalog(): List<ItalianFoodItem> {
        val userDir = File(System.getProperty("user.dir") ?: ".")
        val candidates = listOf(
            File(userDir, "src/main/assets/${ItalianFoodCatalog.ASSET_NAME}"),
            File(userDir, "app/src/main/assets/${ItalianFoodCatalog.ASSET_NAME}"),
            File(userDir, "../app/src/main/assets/${ItalianFoodCatalog.ASSET_NAME}"),
        )
        val file = candidates.firstOrNull { it.isFile }
            ?: error("Could not locate ${ItalianFoodCatalog.ASSET_NAME} from user.dir=${userDir.absolutePath}")
        return ItalianFoodCatalog.parseJson(file.readText(Charsets.UTF_8))
    }

    @Test
    fun catalogAssetHasAtLeast200UniqueValidItems() {
        val items = loadAssetCatalog()
        assertTrue("Expected at least 200 items, got ${items.size}", items.size >= 200)

        val duplicateIds = items.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        assertTrue("Duplicate IDs found: $duplicateIds", duplicateIds.isEmpty())

        for (item in items) {
            assertTrue("Blank id", item.id.isNotBlank())
            assertTrue("Blank nameIt for ${item.id}", item.nameIt.isNotBlank())
            assertTrue("Blank nameEn for ${item.id}", item.nameEn.isNotBlank())
            assertTrue("Blank category for ${item.id}", item.category.isNotBlank())
            assertTrue("Invalid kcal for ${item.id}", item.kcalPer100g.isFinite() && item.kcalPer100g in 0.0..1000.0)
            assertTrue("Invalid protein for ${item.id}", item.proteinPer100g.isFinite() && item.proteinPer100g in 0.0..100.0)
            assertTrue("Invalid carbs for ${item.id}", item.carbsPer100g.isFinite() && item.carbsPer100g in 0.0..100.0)
            assertTrue("Invalid fat for ${item.id}", item.fatPer100g.isFinite() && item.fatPer100g in 0.0..100.0)
            assertTrue("Invalid defaultServingGrams for ${item.id}", item.defaultServingGrams.isFinite() && item.defaultServingGrams > 0.0)
            assertTrue("Invalid healthScore for ${item.id}", item.healthScore in 0..100)

            val macroKcal = 4.0 * item.proteinPer100g + 4.0 * item.carbsPer100g + 9.0 * item.fatPer100g
            if (item.category.equals("Bevande", ignoreCase = true)) {
                val diff = item.kcalPer100g - macroKcal
                assertTrue(
                    "Bevande calorie sanity failed for ${item.id}: kcal=${item.kcalPer100g}, macroKcal=$macroKcal",
                    diff in -25.0..350.0,
                )
            } else {
                val tol = maxOf(25.0, 0.20 * item.kcalPer100g)
                assertTrue(
                    "Calorie sanity failed for ${item.id}: kcal=${item.kcalPer100g}, macroKcal=$macroKcal, tol=$tol",
                    abs(item.kcalPer100g - macroKcal) <= tol,
                )
            }
        }
    }

    @Test
    fun accentInsensitiveSearchFindsCoreItalianStaples() {
        val items = loadAssetCatalog()

        assertTrue(ItalianFoodCatalog.search(items, "").isEmpty())
        assertTrue(ItalianFoodCatalog.search(items, "   ").isEmpty())

        val pastaHits = ItalianFoodCatalog.search(items, "pasta al pomodoro")
        assertTrue("Expected hits for 'pasta al pomodoro'", pastaHits.isNotEmpty())
        assertTrue(
            "Top hit should match pasta al pomodoro, got ${pastaHits.first().nameIt}",
            ItalianFoodCatalog.normalize(pastaHits.first().nameIt).contains("pomodoro"),
        )

        val caffeHits = ItalianFoodCatalog.search(items, "caffe")
        assertTrue("Expected hits for 'caffe'", caffeHits.isNotEmpty())
        assertTrue(
            "Top hit should match caffè accent-insensitively, got ${caffeHits.first().nameIt}",
            ItalianFoodCatalog.normalize(caffeHits.first().nameIt).contains("caffe") ||
                caffeHits.first().aliases.any { ItalianFoodCatalog.normalize(it).contains("caffe") },
        )

        val polloHits = ItalianFoodCatalog.search(items, "petto di pollo")
        assertTrue("Expected hits for 'petto di pollo'", polloHits.isNotEmpty())
        assertTrue(
            "Top hit should match petto di pollo, got ${polloHits.first().nameIt}",
            ItalianFoodCatalog.normalize(polloHits.first().nameIt).contains("petto di pollo") ||
                polloHits.first().aliases.any { ItalianFoodCatalog.normalize(it).contains("petto di pollo") },
        )

        val parmigianoHits = ItalianFoodCatalog.search(items, "parmigiano")
        assertTrue("Expected hits for 'parmigiano'", parmigianoHits.isNotEmpty())
        assertTrue(
            "Top hit should match parmigiano, got ${parmigianoHits.first().nameIt}",
            ItalianFoodCatalog.normalize(parmigianoHits.first().nameIt).contains("parmigiano"),
        )
    }

    @Test
    fun searchRankingOrdersExactPrefixWordStartAndSubstring() {
        val sample = listOf(
            ItalianFoodItem("sub", "Tiramisub", "Submatch", emptyList(), "Dolci", 200.0, 4.0, 25.0, 9.0, 100.0, "1 fetta", "1 slice", 50),
            ItalianFoodItem("word", "Torta al caffè", "Coffee cake", emptyList(), "Dolci", 300.0, 5.0, 40.0, 13.0, 100.0, "1 fetta", "1 slice", 45),
            ItalianFoodItem("prefix", "Caffè latte", "Cafe latte", emptyList(), "Bevande", 45.0, 2.5, 4.0, 2.0, 200.0, "1 tazza", "1 cup", 75),
            ItalianFoodItem("exact", "Caffè", "Coffee", emptyList(), "Bevande", 2.0, 0.1, 0.2, 0.0, 30.0, "1 tazzina", "1 cup", 90),
            ItalianFoodItem("contains", "Decaffeinato", "Decaf", emptyList(), "Bevande", 2.0, 0.1, 0.2, 0.0, 30.0, "1 tazzina", "1 cup", 90),
        )

        val hits = ItalianFoodCatalog.search(sample, "caffe", limit = 4)
        assertEquals(listOf("exact", "prefix", "word", "contains"), hits.map { it.id })
    }

    @Test
    fun parseJsonSkipsMalformedEntriesSafely() {
        assertTrue(ItalianFoodCatalog.parseJson("").isEmpty())
        assertTrue(ItalianFoodCatalog.parseJson("{not an array").isEmpty())

        val mixed = """
            [
              "not an object",
              {"id": "", "nameIt": "Missing id", "kcalPer100g": 100, "proteinPer100g": 5, "carbsPer100g": 10, "fatPer100g": 4, "defaultServingGrams": 100},
              {"id": "bad_kcal", "nameIt": "Negative", "kcalPer100g": -10, "proteinPer100g": 5, "carbsPer100g": 10, "fatPer100g": 4, "defaultServingGrams": 100},
              {"id": "bad_serving", "nameIt": "Zero serving", "kcalPer100g": 100, "proteinPer100g": 5, "carbsPer100g": 10, "fatPer100g": 4, "defaultServingGrams": 0},
              {
                "id": "mela",
                "nameIt": "Mela",
                "nameEn": "Apple",
                "aliases": ["mela fresca"],
                "category": "Frutta",
                "kcalPer100g": 52.0,
                "proteinPer100g": 0.3,
                "carbsPer100g": 13.8,
                "fatPer100g": 0.2,
                "defaultServingGrams": 180,
                "servingLabelIt": "1 mela media",
                "servingLabelEn": "1 medium apple",
                "healthScore": 92
              }
            ]
        """.trimIndent()

        val parsed = ItalianFoodCatalog.parseJson(mixed)
        assertEquals(1, parsed.size)
        assertEquals("mela", parsed.first().id)
        assertEquals(listOf("mela fresca"), parsed.first().aliases)
    }

    @Test
    fun toFoodDishInfoRespectsLanguage() {
        val item = ItalianFoodItem(
            id = "pasta_al_pomodoro",
            nameIt = "Pasta al pomodoro",
            nameEn = "Pasta with tomato sauce",
            aliases = listOf("spaghetti al pomodoro"),
            category = "Primi",
            kcalPer100g = 145.0,
            proteinPer100g = 4.8,
            carbsPer100g = 26.5,
            fatPer100g = 2.2,
            defaultServingGrams = 250.0,
            servingLabelIt = "1 piatto (80g cruda)",
            servingLabelEn = "1 plate (80g dry)",
            healthScore = 78,
        )

        val itDish = ItalianFoodCatalog.toFoodDishInfo(item, "it")
        assertEquals("Pasta al pomodoro", itDish.displayName)
        assertTrue(itDish.tip.contains("1 piatto (80g cruda)"))

        val enDish = ItalianFoodCatalog.toFoodDishInfo(item, "en")
        assertEquals("Pasta with tomato sauce", enDish.displayName)
        assertTrue(enDish.tip.contains("1 plate (80g dry)"))
    }
}
