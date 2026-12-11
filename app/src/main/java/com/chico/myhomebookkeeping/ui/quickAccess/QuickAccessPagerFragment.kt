package com.chico.myhomebookkeeping.ui.quickAccess

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.chico.myhomebookkeeping.MainActivity
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.obj.QuickAccessPanel
import com.chico.myhomebookkeeping.ui.categories.CategoriesFragment
import com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving.NewMoneyMovingFragment
import com.chico.myhomebookkeeping.ui.paymentPackage.newTransfer.NewTransferFragment
import com.chico.myhomebookkeeping.ui.paymentPackage.moneyMoving.MoneyMovingFragment
import com.chico.myhomebookkeeping.ui.reports.main.ReportsMainFragment
import com.chico.myhomebookkeeping.ui.fastPaymentsPackage.fastPayments.FastPaymentsFragment
import com.chico.myhomebookkeeping.ui.currencies.CurrenciesFragment
import com.chico.myhomebookkeeping.ui.cashAccount.CashAccountFragment
import com.chico.myhomebookkeeping.ui.settings.SettingsFragment
import com.chico.myhomebookkeeping.ui.events.EventsFragment

class QuickAccessPagerFragment : Fragment() {
    private var pager: ViewPager2? = null
    private var pageSpecs = emptyList<PageSpec>()
    private var adapter: PagesAdapter? = null
    private var refreshPosted = false
    private var refreshPending = false
    private var pendingDestinationId: Int? = null

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        pendingDestinationId = arguments?.getInt(ARG_START_DESTINATION_ID)
            ?.takeIf { it != 0 }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View =
        ViewPager2(requireContext()).apply {
            id = R.id.quick_access_pager
            layoutParams = ViewGroup.LayoutParams(-1, -1)
            orientation = ViewPager2.ORIENTATION_HORIZONTAL
            offscreenPageLimit = 1
            pager = this
            this@QuickAccessPagerFragment.adapter = PagesAdapter(this@QuickAccessPagerFragment)
            this.adapter = this@QuickAccessPagerFragment.adapter
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    pageSpecs.getOrNull(position)?.let { spec ->
                        (activity as? MainActivity)?.onQuickAccessPageSelected(spec.destinationId)
                    }
                }

                override fun onPageScrollStateChanged(state: Int) {
                    if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                        (activity as? MainActivity)?.onQuickAccessSwipeStarted()
                    }
                    if (state == ViewPager2.SCROLL_STATE_IDLE && refreshPending) {
                        refreshPages()
                    }
                }
            })
        }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        refreshPages()
    }

    fun refreshPages() {
        refreshPending = true
        if (refreshPosted) return
        val currentPager = pager ?: return
        refreshPosted = true
        currentPager.post {
            refreshPosted = false
            if (pager?.scrollState != ViewPager2.SCROLL_STATE_IDLE) return@post
            applyPendingPages()
        }
    }

    private fun applyPendingPages() {
        refreshPending = false
        val preferences = requireContext().getSharedPreferences(Constants.SP_NAME, 0)
        val items = QuickAccessPanel.getItems(preferences)
        val specs = items.map { PageSpec(it.key, it.destinationId) }.toMutableList()
        if (preferences.getBoolean(Constants.ARGS_NEW_PAYMENT_DRAFT_ACTIVE, false) &&
            specs.any { it.destinationId == R.id.nav_categories }
        ) {
            specs.removeAll { it.key == DRAFT_KEY }
            specs.add(specs.indexOfLast { it.destinationId == R.id.nav_categories } + 1,
                PageSpec(DRAFT_KEY, R.id.nav_new_money_moving))
        }
        if (specs == pageSpecs) {
            pendingDestinationId?.let(::showDestination)
            return
        }
        val selectedKey = pageSpecs.getOrNull(pager?.currentItem ?: 0)?.key
        pageSpecs = specs
        adapter?.notifyDataSetChanged()
        val targetDestination = pendingDestinationId ?: (activity as? MainActivity)?.currentQuickAccessDestination
        val index = specs.indexOfFirst { it.key == selectedKey }.takeIf { it >= 0 }
            ?: specs.indexOfFirst { it.destinationId == targetDestination }.takeIf { it >= 0 }
            ?: 0
        pendingDestinationId = null
        if (pager?.currentItem != index) pager?.setCurrentItem(index, false)
        specs.getOrNull(index)?.let { (activity as? MainActivity)?.onQuickAccessPageSelected(it.destinationId) }
    }

    fun showDestination(destinationId: Int) {
        val index = pageSpecs.indexOfFirst { it.destinationId == destinationId }
        if (index >= 0) {
            pager?.setCurrentItem(index, false)
        } else if (pageSpecs.isEmpty()) {
            pendingDestinationId = destinationId
            refreshPages()
        }
    }

    fun savePaymentDraft() {
        val fragment = childFragmentManager.fragments
            .filterIsInstance<NewMoneyMovingFragment>()
            .firstOrNull { it.isAdded }
        fragment?.saveDraftIfStarted()
    }

    private inner class PagesAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount() = pageSpecs.size
        override fun getItemId(position: Int): Long = pageSpecs[position].key.hashCode().toLong()
        override fun containsItem(itemId: Long): Boolean = pageSpecs.any { it.key.hashCode().toLong() == itemId }

        override fun createFragment(position: Int): Fragment {
            val spec = pageSpecs[position]
            return when (spec.destinationId) {
                R.id.nav_fast_payments_fragment -> FastPaymentsFragment()
                R.id.nav_new_money_moving -> NewMoneyMovingFragment()
                R.id.nav_new_transfer -> NewTransferFragment()
                R.id.nav_categories -> CategoriesFragment().apply {
                    arguments = CategoriesFragment.openModeArgs(CategoriesFragment.OPEN_MODE_STANDALONE)
                }
                R.id.nav_currencies -> CurrenciesFragment()
                R.id.nav_cash_account -> CashAccountFragment()
                R.id.nav_money_moving -> MoneyMovingFragment()
                R.id.nav_reports -> ReportsMainFragment()
                R.id.nav_setting -> SettingsFragment()
                R.id.nav_events -> EventsFragment()
                else -> FastPaymentsFragment()
            }
        }
    }

    private data class PageSpec(val key: String, val destinationId: Int)

    companion object {
        const val ARG_START_DESTINATION_ID = "quick_access_start_destination_id"
        private const val DRAFT_KEY = "__active_payment_draft__"
    }
}
