package com.chico.myhomebookkeeping.ui.reports.main

import android.content.Context
import androidx.core.content.ContextCompat
import com.chico.myhomebookkeeping.R
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class CumulativeChartRenderer {

    fun show(
        context: Context,
        chartView: LineChart,
        chartData: ReportCumulativeChartData,
        currencyShortName: String?
    ) {
        val points = chartData.points
        if (points.isEmpty()) {
            chartView.clear()
            return
        }

        val incomeColor = ContextCompat.getColor(context, R.color.incomeTextColor)
        val spendingColor = ContextCompat.getColor(context, R.color.spendingTextColor)
        val textColor = ContextCompat.getColor(context, R.color.text_second_color)
        val gridColor = ContextCompat.getColor(context, R.color.categoryDivider)
        val drawSinglePoint = points.size == 1

        val incomeDataSet = createDataSet(
            points = points,
            label = context.getString(R.string.report_title_income),
            color = incomeColor,
            drawSinglePoint = drawSinglePoint,
            value = ReportCumulativePoint::cumulativeIncome
        )
        val spendingDataSet = createDataSet(
            points = points,
            label = context.getString(R.string.report_title_spending),
            color = spendingColor,
            drawSinglePoint = drawSinglePoint,
            value = ReportCumulativePoint::cumulativeSpending
        )

        chartView.apply {
            description.isEnabled = false
            axisRight.isEnabled = false
            axisLeft.apply {
                axisMinimum = 0f
                this.textColor = textColor
                this.gridColor = gridColor
                axisLineColor = gridColor
                valueFormatter = CompactAmountFormatter()
            }
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setAvoidFirstLastClipping(true)
                this.textColor = textColor
                this.gridColor = gridColor
                axisLineColor = gridColor
                labelCount = minOf(MAX_X_LABELS, points.size)
                valueFormatter = CumulativeDateFormatter(points, chartData.granularity)
            }
            legend.apply {
                isEnabled = true
                this.textColor = textColor
            }
            setScaleEnabled(false)
            isDoubleTapToZoomEnabled = false
            setPinchZoom(false)
            setNoDataText(context.getString(R.string.report_empty_title))
            marker = ReportChartMarkerView(
                context = context,
                points = points,
                granularity = chartData.granularity,
                currencyShortName = currencyShortName
            )
            data = LineData(incomeDataSet, spendingDataSet)
            animateX(ANIMATION_DURATION_MS)
            invalidate()
        }
    }

    private fun createDataSet(
        points: List<ReportCumulativePoint>,
        label: String,
        color: Int,
        drawSinglePoint: Boolean,
        value: (ReportCumulativePoint) -> Double
    ): LineDataSet {
        return LineDataSet(
            points.mapIndexed { index, point -> Entry(index.toFloat(), value(point).toFloat()) },
            label
        ).apply {
            this.color = color
            lineWidth = 2.5f
            setDrawCircles(drawSinglePoint)
            setCircleColor(color)
            circleRadius = 4f
            setDrawValues(false)
            setDrawFilled(true)
            fillColor = color
            fillAlpha = FILL_ALPHA
            mode = LineDataSet.Mode.LINEAR
            highLightColor = color
            setDrawHorizontalHighlightIndicator(false)
        }
    }

    private class CumulativeDateFormatter(
        private val points: List<ReportCumulativePoint>,
        granularity: ReportTimeGranularity
    ) : ValueFormatter() {
        private val formatter = SimpleDateFormat(
            when (granularity) {
                ReportTimeGranularity.DAY,
                ReportTimeGranularity.WEEK -> "d MMM"
                ReportTimeGranularity.MONTH -> "MMM yy"
            },
            Locale.getDefault()
        )

        override fun getFormattedValue(value: Float): String {
            val index = value.roundToInt()
            return points.getOrNull(index)?.let { formatter.format(it.periodEnd) }.orEmpty()
        }
    }

    private class CompactAmountFormatter : ValueFormatter() {
        private val formatter = DecimalFormat("0.#", DecimalFormatSymbols(Locale.getDefault()))

        override fun getFormattedValue(value: Float): String {
            return when {
                abs(value) >= 1_000_000f -> "${formatter.format(value / 1_000_000f)}M"
                abs(value) >= 1_000f -> "${formatter.format(value / 1_000f)}K"
                else -> formatter.format(value)
            }
        }
    }

    private companion object {
        const val ANIMATION_DURATION_MS = 650
        const val FILL_ALPHA = 42
        const val MAX_X_LABELS = 5
    }
}
