package com.progressone.nativeapp.foodvision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Food101ClassifierTest {

    @Test
    fun modelConstantsArePinnedToImmutableRevision() {
        assertTrue(Food101Classifier.MODEL_URL.startsWith("https://huggingface.co/"))
        assertTrue(Food101Classifier.MODEL_URL.contains("e5e50bfc6425aa546f3b4421ca8bd79d0dd610b8"))
        assertEquals(352_389_545L, Food101Classifier.MODEL_SIZE_BYTES)
        assertEquals(64, Food101Classifier.MODEL_SHA256.length)
    }

    @Test
    fun modelNotDownloadedExceptionHasActionableMessage() {
        val ex = Food101Classifier.ModelNotDownloadedException()
        assertTrue(ex.message.orEmpty().contains("336 MB"))
        assertTrue(ex.message.orEmpty().contains("Download", ignoreCase = true))
    }
}
