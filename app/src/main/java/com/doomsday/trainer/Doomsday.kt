package com.doomsday.trainer

import java.time.LocalDate
import kotlin.random.Random

/** Day indices follow the Doomsday convention: 0 = Sunday … 6 = Saturday. */
val DAY_NAMES = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
val DAY_SHORT = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

/** Gregorian calendar only, so the trainer starts at the first full Gregorian year. */
const val MIN_YEAR = 1583
const val MAX_YEAR = 9999

data class SimpleDate(val year: Int, val month: Int, val day: Int) {
    val label: String get() = "$day ${MONTH_NAMES[month - 1]} $year"
}

/** One line in the explanation sheet. */
data class Step(val title: String, val body: String, val result: String)

data class Explanation(val steps: List<Step>, val answer: Int)

object Doomsday {

    fun isLeap(y: Int) = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0

    /** Century anchor: Tue (1600s), Sun (1700s), Fri (1800s), Wed (1900s), repeating every 400 years. */
    fun centuryAnchor(y: Int): Int = (2 + 5 * ((y / 100) % 4)) % 7

    /** "Twelves" method: a = yy / 12, b = yy % 12, c = b / 4, offset = a + b + c. */
    fun yearOffset(y: Int): Int {
        val yy = y % 100
        return yy / 12 + yy % 12 + (yy % 12) / 4
    }

    fun doomsday(y: Int): Int = (centuryAnchor(y) + yearOffset(y)) % 7

    /** A date in the month that always falls on the year's doomsday. */
    fun monthDoomsday(m: Int, y: Int): Int = when (m) {
        1 -> if (isLeap(y)) 4 else 3
        2 -> if (isLeap(y)) 29 else 28
        3 -> 14
        4 -> 4
        5 -> 9
        6 -> 6
        7 -> 11
        8 -> 8
        9 -> 5
        10 -> 10
        11 -> 7
        12 -> 12
        else -> error("bad month $m")
    }

    fun weekday(date: SimpleDate): Int {
        val diff = Math.floorMod(date.day - monthDoomsday(date.month, date.year), 7)
        return (doomsday(date.year) + diff) % 7
    }

    fun randomDate(fromYear: Int, toYear: Int, random: Random = Random.Default): SimpleDate {
        val start = LocalDate.of(fromYear, 1, 1).toEpochDay()
        val end = LocalDate.of(toYear, 12, 31).toEpochDay()
        val d = LocalDate.ofEpochDay(random.nextLong(start, end + 1))
        return SimpleDate(d.year, d.monthValue, d.dayOfMonth)
    }

    private fun monthMnemonic(m: Int, leap: Boolean): String = when (m) {
        1 -> if (leap) "January: the 4th in leap years (the 3rd otherwise)." else "January: the 3rd in common years (the 4th in leap years)."
        2 -> if (leap) "February: the last day, the 29th in leap years." else "February: the last day, the 28th in common years."
        3 -> "March: the 14th (Pi Day, 3/14). The \"last day of February\" (0 March) works too."
        4, 6, 8, 10, 12 -> "${MONTH_NAMES[m - 1]}: even months fall on the doubles: 4/4, 6/6, 8/8, 10/10, 12/12."
        5, 9 -> "${MONTH_NAMES[m - 1]}: \"I work 9-to-5 at 7-Eleven\": 5/9 and 9/5."
        7, 11 -> "${MONTH_NAMES[m - 1]}: \"I work 9-to-5 at 7-Eleven\": 7/11 and 11/7."
        else -> ""
    }

    fun explain(date: SimpleDate): Explanation {
        val y = date.year
        val century = y / 100
        val anchor = centuryAnchor(y)
        val yy = y % 100
        val a = yy / 12
        val b = yy % 12
        val c = b / 4
        val offset = a + b + c
        val dd = (anchor + offset) % 7
        val leap = isLeap(y)
        val md = monthDoomsday(date.month, y)
        val rawDiff = date.day - md
        val diff = Math.floorMod(rawDiff, 7)
        val answer = (dd + diff) % 7

        val centuryLabel = "${century}00s"
        val steps = listOf(
            Step(
                title = "1 · Century anchor",
                body = "The $centuryLabel have anchor ${DAY_NAMES[anchor]}. Anchors repeat every 400 years: " +
                    "Tuesday (1600s), Sunday (1700s), Friday (1800s), Wednesday (1900s). " +
                    "$century mod 4 = ${century % 4}, which gives ${DAY_NAMES[anchor]}.",
                result = "${DAY_NAMES[anchor]} ($anchor)",
            ),
            Step(
                title = "2 · Year offset (the twelves method)",
                body = "Last two digits: ${yy.toString().padStart(2, '0')}.\n" +
                    "a = $yy ÷ 12 = $a\n" +
                    "b = remainder = $b\n" +
                    "c = $b ÷ 4 = $c\n" +
                    "a + b + c = $offset (mod 7 = ${offset % 7})",
                result = "+${offset % 7}",
            ),
            Step(
                title = "3 · Doomsday of $y",
                body = "Anchor $anchor + offset $offset = ${anchor + offset}, and mod 7 that is $dd. " +
                    "Every doomsday date in $y falls on a ${DAY_NAMES[dd]}.",
                result = DAY_NAMES[dd],
            ),
            Step(
                title = "4 · Doomsday in ${MONTH_NAMES[date.month - 1]}",
                body = monthMnemonic(date.month, leap) +
                    if (date.month <= 2) "\n$y is ${if (leap) "" else "not "}a leap year." else "",
                result = "${MONTH_NAMES[date.month - 1]} $md",
            ),
            Step(
                title = "5 · Count to the ${date.day}${ordinal(date.day)}",
                body = "${date.day} − $md = $rawDiff, and mod 7 that is $diff day${if (diff == 1) "" else "s"} " +
                    "after the doomsday.\n${DAY_NAMES[dd]} + $diff = ${DAY_NAMES[answer]}.",
                result = DAY_NAMES[answer],
            ),
        )
        return Explanation(steps, answer)
    }

    private fun ordinal(n: Int): String = when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }
}
