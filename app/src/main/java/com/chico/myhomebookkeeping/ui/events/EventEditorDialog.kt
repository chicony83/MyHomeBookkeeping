package com.chico.myhomebookkeeping.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.db.entity.Event
import com.chico.myhomebookkeeping.db.entity.IconsResource
import com.chico.myhomebookkeeping.domain.IconResourcesUseCase
import com.chico.myhomebookkeeping.icons.CategoryIconCatalog
import com.chico.myhomebookkeeping.icons.setCategoryIcon
import com.chico.myhomebookkeeping.interfaces.OnSelectIconCallBack
import com.chico.myhomebookkeeping.ui.dialogs.SelectIconDialog
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object EventEditorDialog {
    fun show(fragment: Fragment, existing: Event? = null, onSaved: (Event) -> Unit) {
        fragment.lifecycleScope.launch {
            val context = fragment.requireContext()
            val database = dataBase.getDataBase(context)
            val icons = IconResourcesUseCase.getIconsList(database.iconResourcesDao())
                .filter { it.iconName in CategoryIconCatalog.keys }
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 8, 24, 0)
            }
            val name = EditText(context).apply { hint = context.getString(R.string.event_name); setText(existing?.name.orEmpty()) }
            var iconKey = existing?.iconKey ?: "flight"
            val iconButton = ImageButton(context).apply {
                contentDescription = context.getString(R.string.event_icon)
                setCategoryIcon(iconKey)
                setOnClickListener {
                    val dialog = SelectIconDialog(icons, object : OnSelectIconCallBack {
                        override fun selectIcon(icon: IconsResource) {
                            iconKey = icon.iconName
                            setCategoryIcon(iconKey)
                        }
                    })
                    dialog.show(fragment.childFragmentManager, context.getString(R.string.tag_show_dialog))
                }
            }
            var startTime = existing?.startTime
            var endTime = existing?.endTime
            val start = Button(context).apply { text = formatDate(context, startTime, R.string.event_start) }
            val end = Button(context).apply { text = formatDate(context, endTime, R.string.event_end) }
            start.setOnClickListener { pickDateTime(fragment, startTime, 0, 0) { startTime = it; start.text = formatDate(context, it, R.string.event_start) } }
            end.setOnClickListener { pickDateTime(fragment, endTime, 23, 59) { endTime = it; end.text = formatDate(context, it, R.string.event_end) } }
            start.setOnLongClickListener { startTime = null; start.text = formatDate(context, null, R.string.event_start); true }
            end.setOnLongClickListener { endTime = null; end.text = formatDate(context, null, R.string.event_end); true }
            val auto = CheckBox(context).apply { text = context.getString(R.string.event_auto_assign); isChecked = existing?.autoAssign ?: false }
            val comment = EditText(context).apply { hint = context.getString(R.string.event_description); setText(existing?.comment.orEmpty()); minLines = 2 }
            box.addView(name)
            box.addView(iconButton, LinearLayout.LayoutParams(72, 56))
            box.addView(start)
            box.addView(end)
            box.addView(auto)
            box.addView(comment)

            AlertDialog.Builder(context).setTitle(existing?.name ?: context.getString(R.string.event_add)).setView(box)
                .setPositiveButton(R.string.event_save, null).setNegativeButton(R.string.event_cancel, null).create().also { dialog ->
                    dialog.setOnShowListener {
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                            if (name.text.toString().isBlank()) {
                                Toast.makeText(context, R.string.event_missing_name, Toast.LENGTH_SHORT).show(); return@setOnClickListener
                            }
                            if (startTime == null && endTime == null) {
                                Toast.makeText(context, R.string.event_missing_date, Toast.LENGTH_SHORT).show(); return@setOnClickListener
                            }
                            if (startTime != null && endTime != null && startTime!! > endTime!!) {
                                Toast.makeText(context, R.string.event_invalid_period, Toast.LENGTH_SHORT).show(); return@setOnClickListener
                            }
                            if (auto.isChecked && endTime == null) Toast.makeText(context, R.string.event_open_end_notice, Toast.LENGTH_LONG).show()
                            fragment.lifecycleScope.launch {
                                val dao = dataBase.getDataBase(context).eventDao()
                                val event = Event(existing?.eventId ?: 0, name.text.toString().trim(), iconKey, startTime, endTime, auto.isChecked, comment.text.toString())
                                val saved = if (existing == null) event.copy(eventId = dao.insert(event)) else {
                                    dao.update(event)
                                    event
                                }
                                dialog.dismiss()
                                onSaved(saved)
                            }
                        }
                    }
                    dialog.show()
                }
        }
    }

    private fun pickDateTime(fragment: Fragment, initial: Long?, defaultHour: Int, defaultMinute: Int, onSelected: (Long) -> Unit) {
        val context = fragment.requireContext()
        val calendar = Calendar.getInstance().apply {
            if (initial != null) timeInMillis = initial else {
                set(Calendar.HOUR_OF_DAY, defaultHour); set(Calendar.MINUTE, defaultMinute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
        }
        DatePickerDialog(context, { _, year, month, day ->
            val selected = Calendar.getInstance().apply {
                set(year, month, day, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), 0)
                set(Calendar.MILLISECOND, 0)
            }
            TimePickerDialog(context, { _, hour, minute ->
                selected.set(Calendar.HOUR_OF_DAY, hour); selected.set(Calendar.MINUTE, minute); onSelected(selected.timeInMillis)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun formatDate(context: android.content.Context, value: Long?, label: Int): String = value?.let {
        context.getString(label) + ": " + SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it))
    } ?: (context.getString(label) + " —")
}
