
package com.aminyaseri21.karshomar.core.common

import com.github.mfathi91.time.PersianDate
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object JalaliDateUtils {

    private val formatter =
        DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.US)

    fun toPersianDate(date: LocalDate): PersianDate {
        return PersianDate.fromGregorian(date)
    }

    fun toGregorianDate(date: PersianDate): LocalDate {
        return date.toGregorian()
    }

    fun format(date: LocalDate): String {
        return formatter.format(toPersianDate(date))
    }

    fun formatPersian(date: PersianDate): String {
        return formatter.format(date)
    }

    fun getYear(date: LocalDate): Int {
        return toPersianDate(date).year
    }

    fun getMonth(date: LocalDate): Int {
        return toPersianDate(date).monthValue
    }

    fun getDay(date: LocalDate): Int {
        return toPersianDate(date).dayOfMonth
    }

    fun getMonthStart(year: Int, month: Int): LocalDate {
        return PersianDate.of(year, month, 1).toGregorian()
    }

    fun getNextMonthStart(year: Int, month: Int): LocalDate {
        return PersianDate.of(year, month, 1)
            .plusMonths(1)
            .toGregorian()
    }

    fun getMonthLength(year: Int, month: Int): Int {
        return PersianDate.of(year, month, 1)
            .lengthOfMonth()
    }
}
