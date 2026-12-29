package com.progressone.nativeapp

import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.WorkoutPlanOcrParser
import com.progressone.nativeapp.data.WorkoutPlanValidator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/** Instrumented verification of offline PDF workout sheet extraction and active template application. */
@RunWith(AndroidJUnit4::class)
class PdfWorkoutPlanInstrumentedTest {

    @Test
    fun extractsMultiDayWorkoutPdfAndAppliesActiveTemplates() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pdfFile = File.createTempFile("workout_sheet_", ".pdf", context.cacheDir)
        val store = LocalStore(context)
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 18f
            }
            val lines = listOf(
                "Giorno 1 - Upper",
                "Bench Press 4x8 rec 90s",
                "Barbell Row 4x10 rec 90s",
                "Overhead Press 3x12 rec 60s",
                "",
                "Giorno 2 - Lower",
                "Back Squat 4x6 rec 120s",
                "Romanian Deadlift 3x10 rec 90s",
            )
            var y = 80f
            lines.forEach { line ->
                if (line.isNotEmpty()) canvas.drawText(line, 48f, y, paint)
                y += 34f
            }
            doc.finishPage(page)
            FileOutputStream(pdfFile).use { doc.writeTo(it) }
            doc.close()

            val parsed = runBlocking {
                WorkoutPlanOcrParser.extractFromPdf(context, Uri.fromFile(pdfFile), "Scheda_Palestra.pdf").getOrThrow()
            }
            assertNotNull("Expected PDF parser to extract workout plan", parsed)
            assertEquals("pdf", parsed!!.source)
            assertEquals("Scheda Palestra", parsed.name)
            assertEquals(2, parsed.days.size)
            assertTrue(parsed.days[0].exercises.size >= 3)

            assertTrue(store.put("workout_plan", WorkoutPlanValidator.toJson(parsed)))
            val applied = WorkoutPlanValidator.applyPlanAsTemplates(store, parsed)
            assertEquals(2, applied)
            assertEquals(parsed.id, store.setting("active_workout_plan_id", ""))
            assertEquals(2, store.all("gym_template").size)
        } finally {
            store.close()
            pdfFile.delete()
        }
    }
}
