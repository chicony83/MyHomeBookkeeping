package com.chico.myhomebookkeeping.ui.paymentPackage.queryMoneyMoving

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.databinding.FragmentMoneyMovingQueryBinding
import com.chico.myhomebookkeeping.ui.categories.CategoriesFragment
import com.chico.myhomebookkeeping.db.dataBase
import kotlinx.coroutines.launch

class QueryMoneyMovingFragment : Fragment() {

    private lateinit var queryMoneyMovingViewModel: QueryMoneyMovingViewModel
    private var _binding: FragmentMoneyMovingQueryBinding? = null
    private val binding get() = _binding!!

    private lateinit var textAll: String

    private lateinit var control: NavController
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoneyMovingQueryBinding.inflate(inflater, container, false)
        queryMoneyMovingViewModel =
            ViewModelProvider(this).get(QueryMoneyMovingViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        textAll = resources.getString(R.string.text_on_button_all_text)

        control = activity?.findNavController(R.id.nav_host_fragment)!!

        with(binding) {
            selectCurrency.setOnClickListener {
                pressSelectButton(R.id.nav_currencies)
            }
            selectCashAccount.setOnClickListener {
                pressSelectButton(R.id.nav_cash_account)
            }
            selectCategory.setOnClickListener {
                pressSelectButton(
                    R.id.nav_categories,
                    CategoriesFragment.openModeArgs(CategoriesFragment.OPEN_MODE_JOURNAL_FILTER)
                )
            }
            selectEvent.setOnClickListener { showEventFilter() }
            applyButton.setOnClickListener {
                pressApplyButton()
            }
            resetParams.setOnClickListener {
                queryMoneyMovingViewModel.reset()
            }
        }
        with(queryMoneyMovingViewModel) {
            selectedCashAccount.observe(viewLifecycleOwner, {
                binding.nameSelectedCashAccount.text = it?.accountName ?: textAll
            })
            selectedCurrency.observe(viewLifecycleOwner, {
                binding.nameSelectedCurrency.text = it?.currencyName ?: textAll
            })
            selectedCategory.observe(viewLifecycleOwner, {
                binding.nameSelectedCategory.text = it?.categoryName ?: textAll
            })
            selectedEvent.observe(viewLifecycleOwner) {
                binding.nameSelectedEvent.text = it?.let { event -> "${event.iconKey} ${event.name}" } ?: textAll
            }
        }

        queryMoneyMovingViewModel.checkArguments(arguments)

    }

    private fun showEventFilter() = viewLifecycleOwner.lifecycleScope.launch {
        val events = dataBase.getDataBase(requireContext()).eventDao().getAll()
        val labels = listOf(textAll) + events.map { "${it.iconKey}  ${it.name}" }
        val selected = events.indexOfFirst { it.eventId == queryMoneyMovingViewModel.eventSP } + 1
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.event_payment_label)
            .setSingleChoiceItems(labels.toTypedArray(), selected) { dialog, which ->
                queryMoneyMovingViewModel.selectEvent(events.getOrNull(which - 1))
                dialog.dismiss()
            }.setNegativeButton(R.string.event_cancel, null).show()
    }

    private fun pressApplyButton() {
        queryMoneyMovingViewModel.saveData()
        control.navigate(R.id.nav_money_moving)
    }

    private fun pressSelectButton(fragment: Int, args: Bundle? = null) {
        queryMoneyMovingViewModel.saveData()
        control.navigate(fragment, args)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
