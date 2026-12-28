package com.progressone.nativeapp.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DateTimePickersTest {
    @Test
    fun `isoDateToEpochMillis and epochMillisToIsoDate round-trip in UTC`() {
        val dates = listOf("2028-02-29", "2026-01-01", "2026-12-31", "2026-06-15")
        for (iso in dates) {
            val millis = DateTimePickerMath.isoDateToEpochMillis(iso)
            assertNotNull("Expected valid epoch millis for $iso", millis)
            assertEquals(iso, DateTimePickerMath.epochMillisToIsoDate(millis!!))
        }
    }

    @Test
    fun `isoDateToEpochMillis returns null for blank or invalid dates`() {
        assertNull(DateTimePickerMath.isoDateToEpochMillis(""))
        assertNull(DateTimePickerMath.isoDateToEpochMillis("   "))
        assertNull(DateTimePickerMath.isoDateToEpochMillis("2026-02-29"))
        assertNull(DateTimePickerMath.isoDateToEpochMillis("2026-13-01"))
        assertNull(DateTimePickerMath.isoDateToEpochMillis("2026-6-5"))
        assertNull(DateTimePickerMath.isoDateToEpochMillis("not-a-date"))
    }

    @Test
    fun `parseHourMinute validates exact HH_mm bounds`() {
        assertEquals(0 to 0, DateTimePickerMath.parseHourMinute("00:00"))
        assertEquals(23 to 59, DateTimePickerMath.parseHourMinute("23:59"))
        assertEquals(9 to 5, DateTimePickerMath.parseHourMinute("09:05"))

        assertNull(DateTimePickerMath.parseHourMinute("24:00"))
        assertNull(DateTimePickerMath.parseHourMinute("12:60"))
        assertNull(DateTimePickerMath.parseHourMinute("7:30"))
        assertNull(DateTimePickerMath.parseHourMinute(""))
        assertNull(DateTimePickerMath.parseHourMinute("ab:cd"))
    }

    @Test
    fun `formatHourMinute zero-pads single digits`() {
        assertEquals("00:00", DateTimePickerMath.formatHourMinute(0, 0))
        assertEquals("07:05", DateTimePickerMath.formatHourMinute(7, 5))
        assertEquals("23:59", DateTimePickerMath.formatHourMinute(23, 59))
    }
}
