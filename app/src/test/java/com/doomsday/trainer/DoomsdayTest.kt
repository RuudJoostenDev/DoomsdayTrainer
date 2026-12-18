package com.doomsday.trainer

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

class DoomsdayTest {

    /** java.time: Monday = 1 … Sunday = 7; Doomsday convention: Sunday = 0. */
    private fun expected(d: LocalDate) = d.dayOfWeek.value % 7

    @Test
    fun matchesJavaTimeForEveryDayInRange() {
        var d = LocalDate.of(MIN_YEAR, 1, 1)
        val end = LocalDate.of(3000, 12, 31)
        while (!d.isAfter(end)) {
            val sd = SimpleDate(d.year, d.monthValue, d.dayOfMonth)
            assertEquals(sd.label, expected(d), Doomsday.weekday(sd))
            assertEquals(sd.label, expected(d), Doomsday.explain(sd).answer)
            d = d.plusDays(1)
        }
    }

    @Test
    fun matchesJavaTimeForRandomFarFutureDates() {
        val rnd = Random(42)
        repeat(50_000) {
            val sd = Doomsday.randomDate(3000, MAX_YEAR, rnd)
            assertEquals(sd.label, expected(LocalDate.of(sd.year, sd.month, sd.day)), Doomsday.weekday(sd))
        }
    }

    @Test
    fun randomDateStaysInRange() {
        val rnd = Random(7)
        repeat(10_000) {
            val sd = Doomsday.randomDate(1999, 2000, rnd)
            assert(sd.year in 1999..2000)
        }
    }
}
