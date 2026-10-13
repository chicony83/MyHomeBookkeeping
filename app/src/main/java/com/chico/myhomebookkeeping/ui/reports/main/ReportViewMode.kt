package com.chico.myhomebookkeeping.ui.reports.main

import androidx.annotation.StringRes
import com.chico.myhomebookkeeping.R

enum class ReportViewMode(
    val persistedValue: String,
    @get:StringRes val titleRes: Int,
    @get:StringRes val buttonTitleRes: Int
) {
    BY_CATEGORY(
        persistedValue = "categories",
        titleRes = R.string.report_view_categories,
        buttonTitleRes = R.string.report_view_button_categories
    ),
    CUMULATIVE(
        persistedValue = "cumulative",
        titleRes = R.string.report_view_cumulative,
        buttonTitleRes = R.string.report_view_button_cumulative
    );

    companion object {
        fun fromPersistedValue(value: String?): ReportViewMode {
            return entries.firstOrNull { it.persistedValue == value } ?: BY_CATEGORY
        }
    }
}
