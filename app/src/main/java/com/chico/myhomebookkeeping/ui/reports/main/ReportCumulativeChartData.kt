package com.chico.myhomebookkeeping.ui.reports.main

import com.chico.myhomebookkeeping.db.full.FullMoneyMoving
import java.util.Calendar
import java.util.TimeZone

enum class ReportTimeGranularity {
    DAY,
    WEEK,
    MONTH
}

data class ReportCumulativePoint(
    val periodStart: Long,
    val periodEnd: Long,
    val cumulativeIncome: Double,
    val cumulativeSpending: Double
)

data class ReportCumulativeChartData(
    val points: List<ReportCumulativePoint>,
    val granularity: ReportTimeGranularity
)

object ReportCumulativeChartDataBuilder {

    fun build(
        movements: List<FullMoneyMoving>,
        selectedStartTime: Long,
        selectedEndTime: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): ReportCumulativeChartData {
        if (movements.isEmpty()) {
            return ReportCumulativeChartData(emptyList(), ReportTimeGranularity.DAY)
        }

        val startTime = if (selectedStartTime > 0) {
            dayStart(selectedStartTime, timeZone)
        } else {
            dayStart(movements.minOf { it.timeStamp }, timeZone)
        }
        val endTime = if (selectedEndTime > 0) {
            dayEnd(selectedEndTime, timeZone)
        } else {
            dayEnd(movements.maxOf { it.timeStamp }, timeZone)
        }
        if (startTime > endTime) {
            return ReportCumulativeChartData(emptyList(), ReportTimeGranularity.DAY)
        }

        val numberOfDays = countDaysInclusive(startTime, endTime, timeZone)
        val granularity = when {
            numberOfDays <= DAILY_MAX_DAYS -> ReportTimeGranularity.DAY
            numberOfDays <= WEEKLY_MAX_DAYS -> ReportTimeGranularity.WEEK
            else -> ReportTimeGranularity.MONTH
        }
        val sortedMovements = movements
            .asSequence()
            .filter { it.timeStamp in startTime..endTime }
            .sortedBy { it.timeStamp }
            .toList()

        var movementIndex = 0
        var cumulativeIncome = 0.0
        var cumulativeSpending = 0.0
        var bucketStart = startTime
        val points = mutableListOf<ReportCumulativePoint>()

        while (bucketStart <= endTime) {
            val nextBucketStart = nextBucketStart(bucketStart, granularity, timeZone)
            val bucketEnd = minOf(nextBucketStart - 1L, endTime)

            while (
                movementIndex < sortedMovements.size &&
                sortedMovements[movementIndex].timeStamp <= bucketEnd
            ) {
                val movement = sortedMovements[movementIndex]
                if (movement.isIncome) {
                    cumulativeIncome += movement.amount
                } else {
                    cumulativeSpending += movement.amount
                }
                movementIndex++
            }

            points += ReportCumulativePoint(
                periodStart = bucketStart,
                periodEnd = bucketEnd,
                cumulativeIncome = cumulativeIncome,
                cumulativeSpending = cumulativeSpending
            )
            bucketStart = nextBucketStart
        }

        return ReportCumulativeChartData(points, granularity)
    }

    private fun nextBucketStart(
        currentStart: Long,
        granularity: ReportTimeGranularity,
        timeZone: TimeZone
    ): Long {
        return calendar(currentStart, timeZone).apply {
            when (granularity) {
                ReportTimeGranularity.DAY -> add(Calendar.DAY_OF_YEAR, 1)
                ReportTimeGranularity.WEEK -> {
                    val daysUntilMonday = (Calendar.MONDAY - get(Calendar.DAY_OF_WEEK) + 7) % 7
                    add(Calendar.DAY_OF_YEAR, if (daysUntilMonday == 0) 7 else daysUntilMonday)
                }
                ReportTimeGranularity.MONTH -> {
                    set(Calendar.DAY_OF_MONTH, 1)
                    add(Calendar.MONTH, 1)
                }
            }
        }.timeInMillis
    }

    private fun countDaysInclusive(startTime: Long, endTime: Long, timeZone: TimeZone): Int {
        val cursor = calendar(startTime, timeZone)
        val end = calendar(endTime, timeZone)
        var days = 0
        while (!cursor.after(end)) {
            days++
            cursor.add(Calendar.DAY_OF_YEAR, 1)
        }
        return days
    }

    private fun dayStart(time: Long, timeZone: TimeZone): Long {
        return calendar(time, timeZone).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun dayEnd(time: Long, timeZone: TimeZone): Long {
        return calendar(time, timeZone).apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    private fun calendar(time: Long, timeZone: TimeZone): Calendar {
        return Calendar.getInstance(timeZone).apply { timeInMillis = time }
    }

    private const val DAILY_MAX_DAYS = 31
    private const val WEEKLY_MAX_DAYS = 180
}
