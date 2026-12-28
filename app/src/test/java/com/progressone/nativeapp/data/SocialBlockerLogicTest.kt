package com.progressone.nativeapp.data

import org.junit.Assert.*
import org.junit.Test

class SocialBlockerLogicTest {
    @Test fun blocksWhenLimitReachedAndNotSnoozed() {
        val blocked = SocialBlockerLogic.findBlockedPackage(
            foregroundPkg = "com.instagram.android",
            usageMinutesByPkg = mapOf("com.instagram.android" to 30),
            limitsMinutesByPkg = mapOf("com.instagram.android" to 30),
            snoozeUntilMsByPkg = emptyMap(),
            nowMs = 100_000L
        )
        assertEquals("com.instagram.android", blocked)
    }

    @Test fun allowsWhenUnderLimitOrSnoozedOrUntracked() {
        assertNull(
            SocialBlockerLogic.findBlockedPackage(
                "com.instagram.android",
                mapOf("com.instagram.android" to 15),
                mapOf("com.instagram.android" to 30),
                emptyMap(),
                100_000L
            )
        )
        assertNull(
            SocialBlockerLogic.findBlockedPackage(
                "com.instagram.android",
                mapOf("com.instagram.android" to 45),
                mapOf("com.instagram.android" to 30),
                mapOf("com.instagram.android" to 200_000L),
                100_000L
            )
        )
        assertNull(
            SocialBlockerLogic.findBlockedPackage(
                "com.android.settings",
                mapOf("com.android.settings" to 999),
                mapOf("com.instagram.android" to 30),
                emptyMap(),
                100_000L
            )
        )
    }
}
