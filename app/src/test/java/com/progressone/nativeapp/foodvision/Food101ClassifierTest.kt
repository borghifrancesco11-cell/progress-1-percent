package com.progressone.nativeapp.foodvision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Food101ClassifierTest {

    @Test
    fun modelConstantsArePinnedToImmutableCompactQ4Revision() {
        assertTrue(Food101Classifier.MODEL_URL.startsWith("https://huggingface.co/"))
        assertTrue(Food101Classifier.MODEL_URL.contains("e5e50bfc6425aa546f3b4421ca8bd79d0dd610b8"))
        assertTrue(Food101Classifier.MODEL_URL.endsWith("/onnx/model_q4.onnx"))
        assertEquals(60_448_784L, Food101Classifier.MODEL_SIZE_BYTES)
        assertEquals("acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881", Food101Classifier.MODEL_SHA256)
    }

    @Test
    fun modelNotDownloadedExceptionHasActionableMessage() {
        val ex = Food101Classifier.ModelNotDownloadedException()
        assertTrue(ex.message.orEmpty().contains("58 MB"))
        assertTrue(ex.message.orEmpty().contains("Download", ignoreCase = true))
    }
}
