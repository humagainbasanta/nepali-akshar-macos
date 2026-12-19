/*
 * Copyright (C) 2026 The Akshar Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.akshar.linguistics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BikramSambatCalendarTest {

    private val cal = BikramSambatCalendar

    private fun assertPair(bs: BsDate, ad: AdDate) {
        assertEquals(ad, cal.bsToAd(bs), "BS $bs -> AD")
        assertEquals(bs, cal.adToBs(ad), "AD $ad -> BS")
    }

    @Test
    fun verifiedAnchorDates() {
        assertPair(BsDate(1970, 1, 1), AdDate(1913, 4, 13)) // epoch
        assertPair(BsDate(2000, 1, 1), AdDate(1943, 4, 14))
        // All four reference datasets agree that Baisakh 1, 2050 fell on Tuesday 13 April 1993
        // (not the 14th): every source has the same year lengths for 1970-2049.
        assertPair(BsDate(2050, 1, 1), AdDate(1993, 4, 13))
        assertPair(BsDate(2072, 1, 12), AdDate(2015, 4, 25)) // Gorkha earthquake
        assertPair(BsDate(2080, 1, 1), AdDate(2023, 4, 14))
        assertPair(BsDate(2081, 1, 1), AdDate(2024, 4, 13))
        assertPair(BsDate(2082, 1, 1), AdDate(2025, 4, 14))
        assertPair(BsDate(2083, 1, 1), AdDate(2026, 4, 14))
        assertPair(BsDate(2083, 9, 4), AdDate(2026, 12, 19)) // today
    }

    @Test
    fun weekdaysOfAnchorDates() {
        assertEquals("शनिबार", cal.weekdayNepali(BsDate(2083, 9, 4)))
        assertEquals("Saturday", cal.weekdayEnglish(BsDate(2083, 9, 4)))
        assertEquals(6, cal.dayOfWeek(BsDate(2072, 1, 12))) // Saturday 25 April 2015
        assertEquals(2, cal.dayOfWeek(BsDate(2083, 1, 1))) // Tuesday 14 April 2026
        assertEquals(0, cal.dayOfWeek(BsDate(1970, 1, 1))) // Sunday 13 April 1913
        assertEquals(4, cal.dayOfWeek(AdDate(1970, 1, 1))) // Thursday
    }

    @Test
    fun formatting() {
        val today = BsDate(2083, 9, 4)
        assertEquals("२०८३ पुस ४", cal.formatNepali(today))
        assertEquals("२०८३/०९/०४", cal.formatNepaliNumeric(today))
        assertEquals("2083 Poush 4", cal.formatEnglish(today))
        assertEquals("शनिबार, २०८३ पुस ४", cal.formatNepaliWithWeekday(today))
        assertEquals("2083-09-04", today.toString())
        assertEquals(12, cal.MONTH_NAMES_NEPALI.size)
        assertEquals(7, cal.WEEKDAY_NAMES_NEPALI.size)
        assertEquals("आइतबार", cal.WEEKDAY_NAMES_NEPALI.first())
        assertEquals("बैशाख", cal.MONTH_NAMES_NEPALI.first())
        assertEquals("चैत", cal.MONTH_NAMES_NEPALI.last())
    }

    @Test
    fun supportedRangeAndValidation() {
        assertEquals(1970..2100, cal.SUPPORTED_RANGE)
        assertEquals(AdDate(1913, 4, 13), cal.SUPPORTED_AD_RANGE.start)
        assertEquals(cal.SUPPORTED_AD_RANGE.endInclusive, cal.bsToAd(BsDate(2100, 12, cal.daysInMonth(2100, 12))))
        assertFalse(cal.isValid(BsDate(1969, 12, 30)))
        assertFalse(cal.isValid(BsDate(2101, 1, 1)))
        assertFalse(cal.isValid(BsDate(2083, 13, 1)))
        assertFalse(cal.isValid(BsDate(2083, 1, 0)))
        assertFalse(cal.isValid(BsDate(2083, 1, cal.daysInMonth(2083, 1) + 1)))
        assertTrue(cal.isValid(BsDate(2083, 9, 4)))
        assertFailsWith<IllegalArgumentException> { cal.bsToAd(BsDate(2101, 1, 1)) }
        assertFailsWith<IllegalArgumentException> { cal.adToBs(AdDate(1913, 4, 12)) }
        assertFailsWith<IllegalArgumentException> { cal.adToBs(AdDate(2045, 1, 1)) }
    }

    @Test
    fun monthAndYearLengthsArePlausible() {
        for (year in cal.SUPPORTED_RANGE) {
            for (month in 1..12) assertTrue(cal.daysInMonth(year, month) in 29..32, "$year-$month")
            val days = cal.daysInYear(year)
            // Official years are 365/366 days; post-2090 entries are projections.
            if (year <= 2090) assertTrue(days in 365..366, "$year has $days days") else assertTrue(days in 364..367)
            assertEquals((1..12).sumOf { cal.daysInMonth(year, it) }, days)
        }
    }

    @Test
    fun everyDayRoundTripsAndIsConsecutive() {
        var previousEpochDay = cal.epochDayOf(cal.EPOCH_AD) - 1
        var count = 0
        for (year in cal.SUPPORTED_RANGE) {
            for (month in 1..12) {
                for (day in 1..cal.daysInMonth(year, month)) {
                    val bs = BsDate(year, month, day)
                    val ad = cal.bsToAd(bs)
                    val epochDay = cal.epochDayOf(ad)
                    assertEquals(previousEpochDay + 1, epochDay, "gap before $bs")
                    previousEpochDay = epochDay
                    assertEquals(bs, cal.adToBs(ad), "round trip $bs")
                    assertEquals(bs, cal.bsFromEpochDay(epochDay))
                    count++
                }
            }
        }
        assertTrue(count > 47_000, "covered $count days")
    }

    @Test
    fun gregorianArithmetic() {
        assertEquals(0L, cal.epochDayOf(AdDate(1970, 1, 1)))
        assertEquals(AdDate(2000, 2, 29), cal.adFromEpochDay(cal.epochDayOf(AdDate(2000, 2, 29))))
        assertEquals(AdDate(1900, 3, 1), cal.adFromEpochDay(cal.epochDayOf(AdDate(1900, 2, 28)) + 1))
        assertTrue(cal.isGregorianLeapYear(2024))
        assertFalse(cal.isGregorianLeapYear(2100))
        assertEquals(20806L, cal.epochDayOf(AdDate(2026, 12, 19)))
        assertEquals(BsDate(2083, 9, 4), cal.bsFromEpochDay(20806L))
    }
}
