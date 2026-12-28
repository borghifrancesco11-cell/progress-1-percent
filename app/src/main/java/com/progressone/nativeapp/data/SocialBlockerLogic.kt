package com.progressone.nativeapp.data

/** Pure JVM decision logic for the opt-in real-time social blocker (no AccessibilityService). */
object SocialBlockerLogic {
    const val SNOOZE_DURATION_MS: Long = 5L * 60L * 1000L

    fun findBlockedPackage(
        foregroundPkg: String?,
        usageMinutesByPkg: Map<String, Int>,
        limitsMinutesByPkg: Map<String, Int>,
        snoozeUntilMsByPkg: Map<String, Long>,
        nowMs: Long
    ): String? {
        val pkg = foregroundPkg?.trim().orEmpty()
        if (pkg.isEmpty()) return null
        val limit = limitsMinutesByPkg[pkg] ?: return null
        if (limit <= 0) return null
        val used = usageMinutesByPkg[pkg] ?: 0
        if (used < limit) return null
        val snoozeUntil = snoozeUntilMsByPkg[pkg] ?: 0L
        if (snoozeUntil > nowMs) return null
        return pkg
    }
}
