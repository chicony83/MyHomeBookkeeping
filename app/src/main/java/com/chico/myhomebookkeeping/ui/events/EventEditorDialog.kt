package com.chico.myhomebookkeeping.ui.events

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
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
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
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
            val layout = fragment.layoutInflater.inflate(R.layout.dialog_event_editor, null)
            val nameLayout = layout.findViewById<TextInputLayout>(R.id.eventNameInputLayout)
            val name = layout.findViewById<TextInputEditText>(R.id.eventNameEditText)
            val start = layout.findViewById<View>(R.id.eventStartButton)
            val end = layout.findViewById<View>(R.id.eventEndButton)
            val startValue = layout.findViewById<TextView>(R.id.eventStartValueTextView)
            val endValue = layout.findViewById<TextView>(R.id.eventEndValueTextView)
            val auto = layout.findViewById<SwitchCompat>(R.id.eventAutoAssignCheckBox)
            val datesHeader = layout.findViewById<View>(R.id.eventDatesHeader)
            val datesContent = layout.findViewById<LinearLayout>(R.id.eventDatesContent)
            val datesExpandIcon = layout.findViewById<ImageView>(R.id.eventDatesExpandIcon)
            val comment = layout.findViewById<TextInputEditText>(R.id.eventCommentEditText)
            val headerIcon = layout.findViewById<ImageView>(R.id.eventHeaderIconImageView)
            val nameIcon = layout.findViewById<ImageView>(R.id.eventNameIconImageView)
            val nameIconPicker = layout.findViewById<View>(R.id.eventNameIconPicker)
            val commentIcon = layout.findViewById<ImageView>(R.id.eventCommentIconImageView)
            val subtitle = layout.findViewById<TextView>(R.id.eventFormSubtitleTextView)

            nameLayout.hint = context.getString(R.string.event_name) + " *"
            subtitle.setText(if (existing == null) R.string.event_form_add else R.string.event_form_edit)
            name.setText(existing?.name.orEmpty())
            var iconKey = existing?.iconKey ?: "flight"
            var startTime = existing?.startTime
            var endTime = existing?.endTime
            auto.isChecked = existing?.autoAssign ?: false
            comment.setText(existing?.comment.orEmpty())

            fun updateIcon() {
                headerIcon.setCategoryIcon(iconKey)
                nameIcon.setCategoryIcon(iconKey)
            }
            updateIcon()
            commentIcon.setCategoryIcon("chat")
            startValue.text = formatDateValue(startTime)
            endValue.text = formatDateValue(endTime)

            fun setDatesExpanded(expanded: Boolean) {
                datesContent.visibility = if (expanded) View.VISIBLE else View.GONE
                datesExpandIcon.rotation = if (expanded) 180f else 0f
            }
            setDatesExpanded(false)
            datesHeader.setOnClickListener {
                setDatesExpanded(datesContent.visibility != View.VISIBLE)
            }

            val dialog = AlertDialog.Builder(context).setView(layout).create()
            fun showIconPicker() {
                val iconDialog = SelectIconDialog(icons, object : OnSelectIconCallBack {
                    override fun selectIcon(icon: IconsResource) {
                        iconKey = icon.iconName
                        updateIcon()
                    }
                })
                iconDialog.show(fragment.childFragmentManager, context.getString(R.string.tag_show_dialog))
            }

            nameIconPicker.setOnClickListener { showIconPicker() }
            headerIcon.setOnClickListener { showIconPicker() }
            layout.findViewById<View>(R.id.eventCloseButton).setOnClickListener { dialog.dismiss() }
            start.setOnClickListener {
                pickDateTime(fragment, startTime, 0, 0) {
                    startTime = it
                    startValue.text = formatDateValue(it)
                }
            }
            end.setOnClickListener {
                pickDateTime(fragment, endTime, 23, 59) {
                    endTime = it
                    endValue.text = formatDateValue(it)
                }
            }
            start.setOnLongClickListener {
                startTime = null
                startValue.text = formatDateValue(null)
                true
            }
            end.setOnLongClickListener {
                endTime = null
                endValue.text = formatDateValue(null)
                true
            }
            layout.findViewById<View>(R.id.eventCancelButton).setOnClickListener { dialog.dismiss() }
            layout.findViewById<View>(R.id.eventSaveButton).setOnClickListener {
                if (name.text.isNullOrBlank()) {
                    Toast.makeText(context, R.string.event_missing_name, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (startTime != null && endTime != null && startTime!! > endTime!!) {
                    Toast.makeText(context, R.string.event_invalid_period, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (auto.isChecked && endTime == null) {
                    Toast.makeText(context, R.string.event_open_end_notice, Toast.LENGTH_LONG).show()
                }
                fragment.lifecycleScope.launch {
                    val dao = dataBase.getDataBase(context).eventDao()
                    val normalizedName = name.text.toString().trim().replace(Regex("\\s+"), " ")
                    val currentEventId = existing?.eventId ?: 0L
                    val duplicateName = dao.getAll().any { event ->
                        event.eventId != currentEventId && event.name.trim().replace(Regex("\\s+"), " ")
                            .equals(normalizedName, ignoreCase = true)
                    }
                    if (duplicateName) {
                        Toast.makeText(context, R.string.event_duplicate_name, Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    val event = Event(
                        existing?.eventId ?: 0,
                        normalizedName,
                        iconKey,
                        startTime,
                        endTime,
                        auto.isChecked,
                        comment.text?.toString().orEmpty()
                    )
                    val saved = if (existing == null) event.copy(eventId = dao.insert(event)) else {
                        dao.update(event)
                        event
                    }
                    dialog.dismiss()
                    onSaved(saved)
                }
            }
            dialog.show()
        }
    }

    private fun pickDateTime(fragment: Fragment, initial: Long?, defaultHour: Int, defaultMinute: Int, onSelected: (Long) -> Unit) {
        val context = fragment.requireContext()
        val calendar = Calendar.getInstance().apply {
            if (initial != null) timeInMillis = initial else {
                set(Calendar.HOUR_OF_DAY, defaultHour)
                set(Calendar.MINUTE, defaultMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        DatePickerDialog(context, { _, year, month, day ->
            val selected = Calendar.getInstance().apply {
                set(year, month, day, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), 0)
                set(Calendar.MILLISECOND, 0)
            }
            TimePickerDialog(context, { _, hour, minute ->
                selected.set(Calendar.HOUR_OF_DAY, hour)
                selected.set(Calendar.MINUTE, minute)
                onSelected(selected.timeInMillis)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun formatDateValue(value: Long?): String = value?.let {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(it))
    } ?: "—"
}
