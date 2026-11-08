package com.chico.myhomebookkeeping.ui.events

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.db.entity.Event
import com.chico.myhomebookkeeping.icons.setCategoryIcon

class EventDropdownSelection(
    private val context: Context,
    private val spinner: Spinner,
    events: List<Event>,
    initialSelectedIds: Collection<Long>,
    private val noEventLabel: String,
    private val onAddEvent: () -> Unit
) {
    val events = events.toMutableList()
    val selectedIds = initialSelectedIds.toMutableSet()
    var suppressAutomaticAssignment = false
        private set

    private val labels = mutableListOf<String>()
    private val adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, labels) {
        init { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
            (super.getView(position, convertView, parent) as TextView).apply { text = selectedSummary() }

        override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
            if (position in 1..events.size) {
                val event = events[position - 1]
                return LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    val padding = (12 * resources.displayMetrics.density).toInt()
                    setPadding(padding, padding / 2, padding, padding / 2)
                    addView(ImageView(context).apply {
                        val size = (32 * resources.displayMetrics.density).toInt()
                        layoutParams = LinearLayout.LayoutParams(size, size)
                        setCategoryIcon(event.iconKey)
                    })
                    addView(TextView(context).apply {
                        setPadding(padding, 0, 0, 0)
                        text = (if (event.eventId in selectedIds) "✓  " else "") + event.name
                    })
                }
            }
            return super.getDropDownView(position, convertView, parent).also {
                if (position == events.size + 1) (it as? TextView)?.text = context.getString(R.string.event_add)
            }
        }
    }

    private val selectionListener = object : AdapterView.OnItemSelectedListener {
        override fun onNothingSelected(parent: AdapterView<*>?) = Unit

        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            when {
                position == 0 -> {
                    selectedIds.clear()
                    suppressAutomaticAssignment = true
                }
                position in 1..events.size -> {
                    val eventId = events[position - 1].eventId
                    if (!selectedIds.add(eventId)) selectedIds.remove(eventId)
                    suppressAutomaticAssignment = false
                }
                position == events.size + 1 -> onAddEvent()
            }
            (spinner.selectedView as? TextView)?.text = selectedSummary()
        }
    }

    init {
        labels.add(noEventLabel)
        events.forEach { labels.add(it.name) }
        labels.add(context.getString(R.string.event_add))
        spinner.adapter = adapter
        // Keep the spinner on the harmless first row; the closed view renders a summary.
        // This ensures opening the form never invokes the Add Event listener.
        spinner.setSelection(0, false)
        spinner.onItemSelectedListener = null
        spinner.post { spinner.onItemSelectedListener = selectionListener }
    }

    fun addEvent(event: Event) {
        events.add(event)
        selectedIds.add(event.eventId)
        suppressAutomaticAssignment = false
        spinner.onItemSelectedListener = null
        labels.add(labels.lastIndex, event.name)
        adapter.notifyDataSetChanged()
        spinner.setSelection(0, false)
        (spinner.selectedView as? TextView)?.text = selectedSummary()
        spinner.post { spinner.onItemSelectedListener = selectionListener }
    }

    private fun selectedSummary(): String = if (selectedIds.isEmpty()) {
        noEventLabel
    } else {
        context.getString(R.string.event_selected_count, selectedIds.size)
    }
}
