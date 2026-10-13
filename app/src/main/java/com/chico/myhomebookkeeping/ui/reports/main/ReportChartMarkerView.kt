package com.chico.myhomebookkeeping.ui.reports.main

import android.content.Context
import android.widget.TextView
import com.chico.myhomebookkeeping.R
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.utils.MPPointF
import java.text.DateFormat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Date
import java.util.Locale

class ReportChartMarkerView(
    context: Context,
    private val points: List<ReportCumulativePoint>,
    private val granularity: ReportTimeGranularity,
    private val currencyShortName: String?
) : MarkerView(context, R.layout.view_report_chart_marker) {

    private val periodTextView = findViewById<TextView>(R.id.markerPeriodTextView)
    private val incomeTextView = findViewById<TextView>(R.id.markerIncomeTextView)
    private val spendingTextView = findViewById<TextView>(R.id.markerSpendingTextView)
    private val amountFormatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.getDefault()))
    private val dateFormatter = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())

    override fun refreshContent(entry: Entry?, highlight: Highlight?) {
        val point = entry?.x?.toInt()?.let(points::getOrNull) ?: return
        periodTextView.text = periodTitle(point)
        incomeTextView.text = context.getString(
            R.string.report_chart_marker_income,
            formatAmount(point.cumulativeIncome)
        )
        spendingTextView.text = context.getString(
            R.string.report_chart_marker_spending,
            formatAmount(point.cumulativeSpending)
        )
        super.refreshContent(entry, highlight)
    }

    override fun getOffset(): MPPointF = MPPointF(-(width / 2f), -height.toFloat())

    private fun periodTitle(point: ReportCumulativePoint): String {
        val end = dateFormatter.format(Date(point.periodEnd))
        if (granularity == ReportTimeGranularity.DAY) return end
        val start = dateFormatter.format(Date(point.periodStart))
        return context.getString(R.string.report_chart_marker_period, start, end)
    }

    private fun formatAmount(amount: Double): String {
        val value = amountFormatter.format(amount)
        return if (currencyShortName.isNullOrBlank()) value else "$value $currencyShortName"
    }
}
