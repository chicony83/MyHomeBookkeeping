package com.chico.myhomebookkeeping

import com.chico.myhomebookkeeping.db.full.FullMoneyMoving
import com.chico.myhomebookkeeping.ui.reports.main.ReportCumulativeChartDataBuilder
import com.chico.myhomebookkeeping.ui.reports.main.ReportTimeGranularity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReportCumulativeChartDataBuilderTest {

    private val timeZone = TimeZone.getTimeZone("Europe/Warsaw")

    @Test
    fun dailyDataKeepsCumulativeValuesOnDaysWithoutTransactions() {
        val start = time(2026, Calendar.MARCH, 27, 0)
        val end = time(2026, Calendar.MARCH, 30, 23)
        val movements = listOf(
            movement(time(2026, Calendar.MARCH, 27, 12), 100.0, isIncome = true),
            movement(time(2026, Calendar.MARCH, 29, 12), 25.0, isIncome = false)
        )

        val result = ReportCumulativeChartDataBuilder.build(movements, start, end, timeZone)

        assertEquals(ReportTimeGranularity.DAY, result.granularity)
        assertEquals(4, result.points.size)
        assertEquals(listOf(100.0, 100.0, 100.0, 100.0), result.points.map { it.cumulativeIncome })
        assertEquals(listOf(0.0, 0.0, 25.0, 25.0), result.points.map { it.cumulativeSpending })
    }

    @Test
    fun rangeLongerThanMonthUsesMondayBasedWeeklyBuckets() {
        val start = time(2026, Calendar.JANUARY, 1, 0)
        val end = time(2026, Calendar.FEBRUARY, 15, 23)
        val movements = listOf(movement(start, 10.0, isIncome = true))

        val result = ReportCumulativeChartDataBuilder.build(movements, start, end, timeZone)

        assertEquals(ReportTimeGranularity.WEEK, result.granularity)
        val secondBucketStart = Calendar.getInstance(timeZone).apply {
            timeInMillis = result.points[1].periodStart
        }
        assertEquals(Calendar.MONDAY, secondBucketStart.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun allTimeUsesFirstAndLastTransactionDates() {
        val movements = listOf(
            movement(time(2025, Calendar.JANUARY, 15, 12), 50.0, isIncome = false),
            movement(time(2026, Calendar.OCTOBER, 1, 12), 80.0, isIncome = true)
        )

        val result = ReportCumulativeChartDataBuilder.build(movements, -1L, -1L, timeZone)

        assertEquals(ReportTimeGranularity.MONTH, result.granularity)
        assertEquals(80.0, result.points.last().cumulativeIncome, 0.0)
        assertEquals(50.0, result.points.last().cumulativeSpending, 0.0)
    }

    private fun movement(timeStamp: Long, amount: Double, isIncome: Boolean) = FullMoneyMoving(
        id = timeStamp,
        timeStamp = timeStamp,
        amount = amount,
        cashAccountNameValue = "Account",
        currencyNameValue = "Currency",
        currencyShortNameValue = "CUR",
        currencyIsoValue = "CUR",
        categoryNameValue = "Category",
        categoryIdValue = 1,
        categoryIconValue = null,
        categoryIconKeyValue = null,
        parentCategoryNameValue = null,
        parentCategoryIconValue = null,
        parentCategoryIconKeyValue = null,
        isIncome = isIncome,
        paymentTypeId = if (isIncome) 0 else 1,
        paymentTypeName = if (isIncome) "Income" else "Spending",
        transferGroupId = null,
        transferDirection = null,
        description = null
    )

    private fun time(year: Int, month: Int, day: Int, hour: Int): Long {
        return Calendar.getInstance(timeZone).apply {
            clear()
            set(year, month, day, hour, 0, 0)
        }.timeInMillis
    }
}
