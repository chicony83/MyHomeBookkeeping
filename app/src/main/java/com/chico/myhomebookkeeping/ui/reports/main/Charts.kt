package com.chico.myhomebookkeeping.ui.reports.main

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.animation.AccelerateDecelerateInterpolator
import com.chico.myhomebookkeeping.R
import androidx.core.content.ContextCompat
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class Charts {
    private var donutAnimator: ValueAnimator? = null

    fun showDonutChart(
        context: Context,
        chartView: PieChart,
        items: List<ReportCategoryItem>,
        centerAmountText: String,
        centerLabelText: String,
        onSliceSelected: (List<Int>) -> Unit
    ) {
        val label = context.getString(R.string.chart_label_report)
        val indexedItems = items.withIndex().toList()
        val incomeItems = indexedItems.filter { it.value.isIncome }
        val expenseItems = indexedItems.filterNot { it.value.isIncome }
        val visibleIncomeItems = incomeItems
            .filter { it.value.percentage >= MIN_VISIBLE_PERCENT }
            .sortedByDescending { it.value.amount }
        val smallIncomeItems = incomeItems.filter { it.value.percentage < MIN_VISIBLE_PERCENT }
        val visibleExpenseItems = expenseItems
            .filter { it.value.percentage >= MIN_VISIBLE_PERCENT }
            .sortedBy { it.value.amount }
        val smallExpenseItems = expenseItems.filter { it.value.percentage < MIN_VISIBLE_PERCENT }

        // Both flows share the top origin. Income runs clockwise in descending order;
        // expense entries are appended in ascending order so they read as descending
        // when followed counter-clockwise from the same origin.
        val slices = buildList {
            visibleIncomeItems.forEach { (index, item) ->
                add(item.toDonutSlice(index))
            }
            addGroupedSmallSlice(smallIncomeItems, INCOME_OTHER_COLOR, isIncome = true)?.let(::add)
            addGroupedSmallSlice(smallExpenseItems, EXPENSE_OTHER_COLOR, isIncome = false)?.let(::add)
            visibleExpenseItems.forEach { (index, item) ->
                add(item.toDonutSlice(index))
            }
        }

        val legend = chartView.legend
        legend.isEnabled = false
        chartView.description.isEnabled = false
        chartView.isDrawHoleEnabled = true
        chartView.holeRadius = 58f
        chartView.setHoleColor(ContextCompat.getColor(context, R.color.categoryScreenBackground))
        chartView.transparentCircleRadius = 58f
        chartView.setTransparentCircleAlpha(0)
        chartView.setDrawEntryLabels(false)
        chartView.setUsePercentValues(true)
        chartView.rotationAngle = TOP_START_ANGLE
        chartView.isRotationEnabled = false
        chartView.centerText = createCenterText(context, centerAmountText, centerLabelText)
        chartView.setCenterTextSize(if (centerAmountText.length > 14) 19f else 20f)
        chartView.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                val target = (e as? PieEntry)?.data as? DonutSliceTarget ?: return
                onSliceSelected(target.breakdownIndices)
            }

            override fun onNothingSelected() = Unit
        })

        startBidirectionalAnimation(chartView, slices, label)
    }

    private fun createCenterText(
        context: Context,
        centerAmountText: String,
        centerLabelText: String
    ): SpannableString {
        val centerText = "$centerAmountText\n$centerLabelText"
        val spannable = SpannableString(centerText)
        val labelStart = centerAmountText.length + 1
        spannable.setSpan(
            RelativeSizeSpan(1f),
            0,
            centerAmountText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            RelativeSizeSpan(0.52f),
            labelStart,
            centerText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_color)),
            0,
            centerAmountText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.text_second_color)),
            labelStart,
            centerText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }

    private class SmallSliceValueFormatter : ValueFormatter() {
        private val percentFormatter = DecimalFormat("0.#", DecimalFormatSymbols(Locale.getDefault()))

        override fun getPieLabel(value: Float, pieEntry: PieEntry?): String {
            val target = pieEntry?.data as? DonutSliceTarget
            // The grouped tiny-slice sector is intentionally unlabeled.
            if (target?.showLabel == false || value < MIN_VISIBLE_PERCENT) return ""
            return "${percentFormatter.format(value)} %"
        }
    }

    private data class DonutSliceTarget(
        val breakdownIndices: List<Int>,
        val showLabel: Boolean
    )

    private data class DonutSlice(
        val amount: Float,
        val label: String,
        val target: DonutSliceTarget,
        val color: Int,
        val isIncome: Boolean
    )

    private data class AnimatedDonutSlice(
        val slice: DonutSlice,
        val visibleEntry: PieEntry,
        val remainingEntry: PieEntry
    )

    private fun ReportCategoryItem.toDonutSlice(index: Int) = DonutSlice(
        amount = amount.toFloat(),
        label = displayName,
        target = DonutSliceTarget(listOf(index), showLabel = true),
        color = color,
        isIncome = isIncome
    )

    private fun addGroupedSmallSlice(
        items: List<IndexedValue<ReportCategoryItem>>,
        color: Int,
        isIncome: Boolean
    ): DonutSlice? {
        if (items.isEmpty()) return null
        return DonutSlice(
            amount = items.sumOf { it.value.amount }.toFloat(),
            label = "",
            target = DonutSliceTarget(
                breakdownIndices = items.map { it.index },
                showLabel = false
            ),
            color = color,
            isIncome = isIncome
        )
    }

    private fun startBidirectionalAnimation(
        chartView: PieChart,
        slices: List<DonutSlice>,
        label: String
    ) {
        donutAnimator?.removeAllUpdateListeners()
        donutAnimator?.removeAllListeners()
        donutAnimator?.cancel()

        val finalData = createPieData(slices, label, drawValues = true, sliceSpace = 2f)
        val animatedSlices = ArrayList<AnimatedDonutSlice>(slices.size)
        val animatedEntries = ArrayList<PieEntry>(slices.size * 2)
        val animatedColors = ArrayList<Int>(slices.size * 2)

        slices.forEach { slice ->
            val visibleEntry = PieEntry(0f, "")
            val remainingEntry = PieEntry(slice.amount, "")
            animatedSlices.add(AnimatedDonutSlice(slice, visibleEntry, remainingEntry))
            if (slice.isIncome) {
                animatedEntries.add(visibleEntry)
                animatedColors.add(slice.color)
                animatedEntries.add(remainingEntry)
                animatedColors.add(Color.TRANSPARENT)
            } else {
                animatedEntries.add(remainingEntry)
                animatedColors.add(Color.TRANSPARENT)
                animatedEntries.add(visibleEntry)
                animatedColors.add(slice.color)
            }
        }

        val animatedDataSet = PieDataSet(animatedEntries, label).apply {
            colors = animatedColors
            sliceSpace = 0f
            setDrawValues(false)
        }
        val animatedData = PieData(animatedDataSet).apply { setDrawValues(false) }
        chartView.setData(animatedData)
        chartView.setTouchEnabled(false)
        chartView.invalidate()

        donutAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = DONUT_ANIMATION_DURATION_MS
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { animator ->
                val progress = animator.animatedValue as Float
                updateAnimatedFlow(animatedSlices, isIncome = true, progress)
                updateAnimatedFlow(animatedSlices, isIncome = false, progress)
                chartView.notifyDataSetChanged()
                chartView.invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                private var wasCancelled = false

                override fun onAnimationCancel(animation: Animator) {
                    wasCancelled = true
                }

                override fun onAnimationEnd(animation: Animator) {
                    if (wasCancelled) return
                    chartView.setData(finalData)
                    chartView.setTouchEnabled(true)
                    chartView.invalidate()
                    donutAnimator = null
                }
            })
            start()
        }
    }

    private fun updateAnimatedFlow(
        animatedSlices: List<AnimatedDonutSlice>,
        isIncome: Boolean,
        progress: Float
    ) {
        val flowSlices = animatedSlices.filter { it.slice.isIncome == isIncome }
        var amountToReveal = flowSlices.sumOf { it.slice.amount.toDouble() }.toFloat() * progress
        val revealOrder = if (isIncome) flowSlices else flowSlices.asReversed()

        revealOrder.forEach { animatedSlice ->
            val visibleAmount = amountToReveal.coerceIn(0f, animatedSlice.slice.amount)
            animatedSlice.visibleEntry.y = visibleAmount
            animatedSlice.remainingEntry.y = animatedSlice.slice.amount - visibleAmount
            amountToReveal -= visibleAmount
        }
    }

    private fun createPieData(
        slices: List<DonutSlice>,
        label: String,
        drawValues: Boolean,
        sliceSpace: Float
    ): PieData {
        val entries = slices.mapTo(ArrayList(slices.size)) { slice ->
            PieEntry(slice.amount, slice.label, slice.target)
        }
        val colors = slices.map { it.color }
        val dataSet = PieDataSet(entries, label).apply {
            valueTextSize = 10f
            this.colors = colors
            setValueTextColors(colors.map { readableTextColor(it) })
            this.sliceSpace = sliceSpace
            valueFormatter = SmallSliceValueFormatter()
            setDrawValues(drawValues)
        }
        return PieData(dataSet).apply { setDrawValues(drawValues) }
    }

    private fun readableTextColor(backgroundColor: Int): Int {
        val red = Color.red(backgroundColor)
        val green = Color.green(backgroundColor)
        val blue = Color.blue(backgroundColor)
        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255
        return if (luminance > 0.62) Color.rgb(23, 35, 38) else Color.WHITE
    }

    companion object {
        private const val MIN_VISIBLE_PERCENT = 4f
        private const val TOP_START_ANGLE = 270f
        private const val DONUT_ANIMATION_DURATION_MS = 1000L
        private val INCOME_OTHER_COLOR = 0xFF8CEB94.toInt()
        private val EXPENSE_OTHER_COLOR = 0xFFFFA0A0.toInt()
    }
}
