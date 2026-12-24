package com.chico.myhomebookkeeping.ui.cashAccount.dialogs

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
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.db.entity.IconsResource
import com.chico.myhomebookkeeping.domain.IconResourcesUseCase
import com.chico.myhomebookkeeping.helpers.CheckString
import com.chico.myhomebookkeeping.icons.CashAccountIconCatalog
import com.chico.myhomebookkeeping.icons.setCategoryIcon
import com.chico.myhomebookkeeping.interfaces.OnSelectIconCallBack
import com.chico.myhomebookkeeping.interfaces.cashAccounts.OnChangeCashAccountCallBack
import com.chico.myhomebookkeeping.ui.dialogs.SelectIconDialog
import com.chico.myhomebookkeeping.utils.launchIo
import com.chico.myhomebookkeeping.utils.launchUi
//import kotlinx.android.synthetic.main.dialog_change_cash_account.view.cash_account_name_editText
import java.lang.IllegalStateException

class ChangeCashAccountDialog(
    private val cashAccount: CashAccount? = null,
    private val onChangeCashAccountCallBack: OnChangeCashAccountCallBack =
        NoOpChangeCashAccountCallBack
) : DialogFragment() {
    private var selectedIconKey: String = CashAccountIconCatalog.DEFAULT_KEY
    private lateinit var iconImg: ImageView

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            val inflater = requireActivity().layoutInflater
            val layout = inflater.inflate(R.layout.dialog_change_cash_account, null)

            val nameEditText = layout.findViewById<EditText>(R.id.cash_account_name_editText)
            val numberEditText = layout.findViewById<EditText>(R.id.number)
            iconImg = layout.findViewById(R.id.iconImg)

            val saveButton = layout.findViewById<Button>(R.id.saveButton)
            val cancelButton = layout.findViewById<Button>(R.id.cancelButton)

            cashAccount?.let { it1 -> nameEditText.setText(it1.accountName) }
            selectedIconKey = cashAccount?.iconKey
                ?.takeIf { it in CashAccountIconCatalog.keys }
                ?: CashAccountIconCatalog.keyForLegacyDrawable(cashAccount?.icon)
                ?: CashAccountIconCatalog.DEFAULT_KEY
            iconImg.setCategoryIcon(selectedIconKey)
            iconImg.setOnClickListener { showSelectIconDialog() }

            if (CheckString.isLengthMoThan(cashAccount?.bankAccountNumber.toString(), 0)) {
                cashAccount?.let { it1 -> numberEditText.setText(it1.bankAccountNumber) }
            }

            saveButton.setOnClickListener {
                if (nameEditText.text.isNotEmpty()){
                    onChangeCashAccountCallBack.change(
                        id =  cashAccount?.cashAccountId?:0,
                        name = nameEditText.text.toString(),
                        number = numberEditText.text.toString(),
                        iconKey = selectedIconKey
                    )
                    dialogCancel()
                }else if(nameEditText.text.isEmpty()){
                    showMessage(getString(R.string.message_too_short_name))
                }
            }

            cancelButton.setOnClickListener {
                dialogCancel()
            }

            builder.setView(layout)
            builder.create()
        } ?: throw IllegalStateException(getString(R.string.exceptions_activity_cant_be_null))
    }

    private fun dialogCancel() {
        dialog?.cancel()
    }

    private fun showSelectIconDialog() {
        launchIo {
            val db = dataBase.getDataBase(requireContext()).iconResourcesDao()
            val iconsList = IconResourcesUseCase.getIconsList(db)
                .filter { it.iconName in CashAccountIconCatalog.keys }
            launchUi {
                val dialog = SelectIconDialog(iconsList, object : OnSelectIconCallBack {
                    override fun selectIcon(icon: IconsResource) {
                        selectedIconKey = icon.iconName
                        iconImg.setCategoryIcon(selectedIconKey)
                    }
                })
                dialog.show(childFragmentManager, getString(R.string.tag_show_dialog))
            }
        }
    }

    private fun showMessage(s: String) {
        Toast.makeText(context, s, Toast.LENGTH_LONG).show()
    }

    private object NoOpChangeCashAccountCallBack : OnChangeCashAccountCallBack {
        override fun change(id: Int, name: String, number: String, iconKey: String) = Unit
    }
}
