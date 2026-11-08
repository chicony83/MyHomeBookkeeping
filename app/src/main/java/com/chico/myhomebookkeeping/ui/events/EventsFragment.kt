package com.chico.myhomebookkeeping.ui.events

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.db.dataBase
import kotlinx.coroutines.launch

class EventsFragment : Fragment() {
    private lateinit var list: LinearLayout

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: android.os.Bundle?): View {
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
        }
        val add = Button(requireContext()).apply {
            text = getString(R.string.event_add)
            setOnClickListener { EventEditorDialog.show(this@EventsFragment) { refresh() } }
        }
        list = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(requireContext()).apply { addView(list) }
        root.addView(add)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        return root
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        lifecycleScope.launch {
            list.removeAllViews()
            dataBase.getDataBase(requireContext()).eventDao().getAll().forEach { event ->
                val days = event.startTime?.let { ((System.currentTimeMillis() - it).coerceAtLeast(0) / 86_400_000L).toInt() }
                val subtitle = buildString {
                    append(event.name)
                    if (event.autoAssign && event.endTime == null && days != null) {
                        append("\n").append(getString(R.string.event_enabled_days, days))
                    }
                    if (event.comment.isNotBlank()) append("\n").append(event.comment)
                }
                val row = Button(requireContext()).apply {
                    text = "${event.iconKey}  $subtitle"
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    setOnClickListener { EventEditorDialog.show(this@EventsFragment, event) { refresh() } }
                    setOnLongClickListener {
                        AlertDialog.Builder(requireContext()).setMessage(getString(R.string.event_delete))
                            .setPositiveButton(R.string.event_delete) { _, _ -> lifecycleScope.launch {
                                dataBase.getDataBase(requireContext()).eventDao().delete(event.eventId)
                                refresh()
                            } }.setNegativeButton(R.string.event_cancel, null).show()
                        true
                    }
                }
                list.addView(row)
            }
        }
    }
}
