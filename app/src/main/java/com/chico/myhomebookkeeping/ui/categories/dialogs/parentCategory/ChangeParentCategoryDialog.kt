package com.chico.myhomebookkeeping.ui.categories.dialogs.parentCategory

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.db.entity.IconsResource
import com.chico.myhomebookkeeping.db.entity.ParentCategories
import com.chico.myhomebookkeeping.domain.IconResourcesUseCase
import com.chico.myhomebookkeeping.helpers.CheckString
import com.chico.myhomebookkeeping.icons.CategoryIconCatalog
import com.chico.myhomebookkeeping.icons.setCategoryIcon
import com.chico.myhomebookkeeping.interfaces.OnSelectIconCallBack
import com.chico.myhomebookkeeping.interfaces.parentCategories.OnChangeParentCategory
import com.chico.myhomebookkeeping.ui.dialogs.SelectIconDialog
import com.chico.myhomebookkeeping.utils.getString
import com.chico.myhomebookkeeping.utils.launchIo
import com.chico.myhomebookkeeping.utils.launchUi

class ChangeParentCategoryDialog(
    private val parentCategory: ParentCategories? = null,
    private val onChangeParentCategory: OnChangeParentCategory = NoOpChangeParentCategory
) : DialogFragment() {

    private lateinit var iconImg: ImageView
    private var selectedIconKey: String = CategoryIconCatalog.DEFAULT_KEY

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return activity?.let {
            val layout = requireActivity().layoutInflater
                .inflate(R.layout.dialog_new_parent_category, null)
            val nameEditText = layout.findViewById<EditText>(R.id.parent_category_name_editText)
            val saveButton = layout.findViewById<Button>(R.id.submit_button)
            val cancelButton = layout.findViewById<Button>(R.id.cancel_button)
            iconImg = layout.findViewById(R.id.iconImg)

            nameEditText.setText(parentCategory?.name.orEmpty())
            selectedIconKey = CategoryIconCatalog.canonicalKey(parentCategory?.iconKey)
                ?: CategoryIconCatalog.DEFAULT_KEY
            iconImg.setCategoryIcon(selectedIconKey)
            saveButton.setText(R.string.text_on_button_save)

            iconImg.setOnClickListener { showSelectIconDialog() }
            saveButton.setOnClickListener {
                val name = nameEditText.getString()
                if (CheckString.isLengthMoThan(name)) {
                    parentCategory?.id?.let { id ->
                        onChangeParentCategory.onChange(id, name, selectedIconKey)
                    }
                    dismiss()
                } else {
                    showMessage(getString(R.string.message_too_short_name))
                }
            }
            cancelButton.setOnClickListener { dismiss() }

            AlertDialog.Builder(it)
                .setView(layout)
                .create()
        } ?: throw IllegalStateException(getString(R.string.exceptions_activity_cant_be_null))
    }

    private fun showSelectIconDialog() {
        launchIo {
            val db = dataBase.getDataBase(requireContext()).iconResourcesDao()
            val iconsList = IconResourcesUseCase.getIconsList(db)
                .filter { it.iconName in CategoryIconCatalog.keys }
            launchUi {
                SelectIconDialog(iconsList, object : OnSelectIconCallBack {
                    override fun selectIcon(icon: IconsResource) {
                        selectedIconKey = icon.iconName
                        iconImg.setCategoryIcon(selectedIconKey)
                    }
                }).show(childFragmentManager, getString(R.string.tag_show_dialog))
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private object NoOpChangeParentCategory : OnChangeParentCategory {
        override fun onChange(id: Int, name: String, iconKey: String) = Unit
    }
}
