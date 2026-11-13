package com.chico.myhomebookkeeping.ui.events

import android.content.Context
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.db.entity.Event

/** Presents a single event choice in a dialog, with event creation as the final row. */
class EventDropdownSelection(
    private val context: Context,
    private val button: TextView,
    events: List<Event>,
    initialSelectedIds: Collection<Long>,
    private val noEventLabel: String,
    private val onAddEvent: () -> Unit
) {
    private val events = events.toMutableList()
    private var selectedEventId: Long? = initialSelectedIds.firstOrNull()
    var suppressAutomaticAssignment = initialSelectedIds.isNotEmpty()
        private set

    init {
        updateButtonLabel()
        button.setOnClickListener { showDialog() }
    }

    private fun showDialog() {
        val rows = listOf(noEventLabel) + events.map { it.name } + context.getString(R.string.event_add)
        AlertDialog.Builder(context)
            .setTitle(R.string.event_payment_label)
            .setItems(rows.toTypedArray()) { _, which ->
                if (which == 0) {
                    selectedEventId = null
                    suppressAutomaticAssignment = true
                    updateButtonLabel()
                } else if (which == events.size + 1) {
                    onAddEvent()
                } else {
                    selectedEventId = events[which - 1].eventId
                    suppressAutomaticAssignment = true
                    updateButtonLabel()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    fun addEvent(event: Event) {
        events.add(event)
        selectedEventId = event.eventId
        suppressAutomaticAssignment = true
        updateButtonLabel()
    }

    val selectedIds: Set<Long>
        get() = selectedEventId?.let { setOf(it) } ?: emptySet()

    private fun updateButtonLabel() {
        button.text = selectedEventId?.let { id -> events.firstOrNull { it.eventId == id }?.name } ?: noEventLabel
    }
}
