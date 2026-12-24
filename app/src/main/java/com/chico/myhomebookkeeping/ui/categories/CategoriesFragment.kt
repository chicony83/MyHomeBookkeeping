package com.chico.myhomebookkeeping.ui.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.databinding.FragmentCategoriesBinding
import com.chico.myhomebookkeeping.db.dao.CategoryDao
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.db.entity.Categories
import com.chico.myhomebookkeeping.db.entity.ParentCategories
import com.chico.myhomebookkeeping.helpers.displayName
import com.chico.myhomebookkeeping.helpers.NavControlHelper
import com.chico.myhomebookkeeping.icons.setCategoryIcon
import com.chico.myhomebookkeeping.interfaces.OnItemSelectForChangeCallBack
import com.chico.myhomebookkeeping.interfaces.OnItemSelectForSelectCallBackInt
import com.chico.myhomebookkeeping.interfaces.OnItemViewClickListener
import com.chico.myhomebookkeeping.interfaces.OnClickCreateNewElementCallBack
import com.chico.myhomebookkeeping.interfaces.categories.OnAddNewCategoryCallBack
import com.chico.myhomebookkeeping.interfaces.categories.OnChangeCategoryCallBack
import com.chico.myhomebookkeeping.interfaces.parentCategories.OnAddNewParentCategoryCallBack
import com.chico.myhomebookkeeping.interfaces.parentCategories.OnChangeParentCategory
import com.chico.myhomebookkeeping.obj.AppLanguage
import com.chico.myhomebookkeeping.obj.AccountingMode
import com.chico.myhomebookkeeping.obj.CategoriesPanelsOrder
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.obj.FrequentCategoriesPanel
import com.chico.myhomebookkeeping.obj.RecentCategoriesPanel
import com.chico.myhomebookkeeping.ui.categories.categories.CategoryGroup
import com.chico.myhomebookkeeping.ui.categories.categories.CategoryGroupsAdapter
import com.chico.myhomebookkeeping.ui.categories.categories.CategoriesViewModel
import com.chico.myhomebookkeeping.ui.categories.categories.normalizeTopOrder
import com.chico.myhomebookkeeping.ui.categories.dialogs.category.ChangeCategoryDialog
import com.chico.myhomebookkeeping.ui.categories.dialogs.category.NewCategoryDialog
import com.chico.myhomebookkeeping.ui.categories.dialogs.category.SelectCategoryDialog
import com.chico.myhomebookkeeping.ui.categories.dialogs.parentCategory.NewParentCategoryDialog
import com.chico.myhomebookkeeping.ui.categories.dialogs.parentCategory.ChangeParentCategoryDialog
import com.chico.myhomebookkeeping.ui.categories.parentCategory.ParentCategoriesViewModel
import com.chico.myhomebookkeeping.utils.hideKeyboard
import com.chico.myhomebookkeeping.utils.launchIo
import com.chico.myhomebookkeeping.utils.launchUi
import java.util.*

class CategoriesFragment : Fragment() {
    companion object {
        private const val CATEGORY_GRID_SPAN_COUNT = 3
        const val ARG_ENABLE_ORDER_EDIT_MODE = "enableCategoryOrderEditMode"
        const val ARG_OPEN_MODE = "categoryOpenMode"

        // This mode is the source of truth for short-tap behavior on the Categories screen.
        // Do not infer user intent from the previous back stack entry here: Categories can be
        // opened as a normal app section right after Journal, and that must not turn the next
        // category tap into a journal filter selection.

        // Categories opened as a main app section; short tap starts a free payment.
        const val OPEN_MODE_STANDALONE = "standalone"

        // Categories opened from Journal filters; short tap applies the journal category filter.
        const val OPEN_MODE_JOURNAL_FILTER = "journal_filter"

        // Categories opened from New payment; short tap selects a category for the draft payment.
        const val OPEN_MODE_NEW_PAYMENT = "new_payment"

        // Categories opened from Edit payment; short tap replaces the edited payment category.
        const val OPEN_MODE_CHANGE_PAYMENT = "change_payment"

        // Categories opened from New fast payment; short tap selects its category.
        const val OPEN_MODE_NEW_FAST_PAYMENT = "new_fast_payment"

        // Categories opened from Edit fast payment; short tap replaces its category.
        const val OPEN_MODE_CHANGE_FAST_PAYMENT = "change_fast_payment"

        // Reports use ReportsSelectCategoriesFragment for multi-select, not this Categories screen.
        // If reports later need a single-category picker, add a separate reports-specific mode here.
        fun openModeArgs(openMode: String): Bundle {
            return Bundle().apply {
                putString(ARG_OPEN_MODE, openMode)
            }
        }
    }

    private val categoriesViewModel: CategoriesViewModel by viewModels()
    private val parentCategoriesViewModel: ParentCategoriesViewModel by viewModels()
    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: CategoryDao
    private lateinit var navControlHelper: NavControlHelper
    private lateinit var control: NavController

//    private val uiHelper = UiHelper()
    private var searchMode = false
    private var favoriteCategoriesMode = false
    private var categoryGroupsAdapter: CategoryGroupsAdapter? = null
    private var categoryOrderEditMode = false
    private var categoryTouchHelper: ItemTouchHelper? = null
    private var currentCategoriesList: List<Categories> = emptyList()
    private var currentParentCategoriesList: List<ParentCategories> = emptyList()
    private var showUsageCount = false
    private var categoriesDisplayMode = Constants.CATEGORIES_DISPLAY_MODE_GRID
    private var isSimpleAccountingMode = false
    private var recentCategoriesExpanded = true
    private var recentCategoriesShowLabels = false
    private var recentCategoriesShowTitle = true
    private var frequentCategoriesExpanded = true
    private var frequentCategoriesShowLabels = false
    private var frequentCategoriesShowTitle = true
    private var draftCategoryIds: Set<Int> = emptySet()
    private val searchMinLength = 4
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        db = dataBase.getDataBase(requireContext()).categoryDao()
        isSimpleAccountingMode = AccountingMode.get(requireContext()) == AccountingMode.SIMPLE
        showUsageCount = getShowUsageCountSetting()
        categoriesDisplayMode = if (isSimpleAccountingMode) {
            Constants.CATEGORIES_DISPLAY_MODE_GRID
        } else {
            getCategoriesDisplayModeSetting()
        }
        loadRecentCategoriesSettings()
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        setupCategoryLayoutManager()
        binding.lifecycleOwner = viewLifecycleOwner
        control = activity?.findNavController(R.id.nav_host_fragment)!!
        binding.onClear = {
            hideSearch()
        }
        binding.searchTil.setEndIconOnClickListener {
            hideSearch()
        }
        binding.recentCategoriesHeader.setOnClickListener {
            setRecentCategoriesExpanded(!recentCategoriesExpanded, animate = true, persist = true)
        }
        binding.frequentCategoriesHeader.setOnClickListener {
            setFrequentCategoriesExpanded(
                !frequentCategoriesExpanded,
                animate = true,
                persist = true
            )
        }
        with(parentCategoriesViewModel) {
            parentCategoriesList.observe(viewLifecycleOwner) {
                currentParentCategoriesList = it
                filterLists(binding.searchTil.editText?.text?.toString().orEmpty())
            }
        }
        with(categoriesViewModel) {
//            sortedByTextOnButton.observe(viewLifecycleOwner) {
//                binding.sortingButton.text = it
//            }
            categoriesList.observe(viewLifecycleOwner) {
                currentCategoriesList = it
                bindCategoriesPanels()
                filterLists(binding.searchTil.editText?.text?.toString().orEmpty())
            }
        }

        with(binding) {
            searchTil.editText?.doAfterTextChanged { char ->
                filterLists(char?.toString().orEmpty())
            }
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        refreshDraftIndicators()

        navControlHelper = NavControlHelper(control)

        view.hideKeyboard()
        binding.categoryOrderDoneButton.setOnClickListener {
            setCategoryOrderEditMode(false)
        }
        with(binding) {
            selectAllIncomeButton.setOnClickListener {
                categoriesViewModel.selectIncomeCategory(navControlHelper)
                navControlHelper.moveToMoneyMovingFragment()
            }
            selectAllSpendingButton.setOnClickListener {
                categoriesViewModel.selectSpendingCategory(navControlHelper)
                navControlHelper.moveToMoneyMovingFragment()
            }
            selectAllButton.setOnClickListener {
                categoriesViewModel.selectAllCategories(navControlHelper)
                navControlHelper.moveToMoneyMovingFragment()
            }
        }
        if (arguments?.getBoolean(ARG_ENABLE_ORDER_EDIT_MODE) == true) {
            setCategoryOrderEditMode(true)
        } else {
            updateCategoryOrderDoneButtonVisibility()
        }
    }

    fun toggleSearch() {
        if (searchMode) {
            hideSearch()
        } else {
            if (categoryOrderEditMode) toggleCategoryOrderEditMode()
            if (favoriteCategoriesMode) setFavoriteCategoriesMode(false)
            searchMode = true
            binding.searchTil.visibility = View.VISIBLE
            binding.searchTil.editText?.requestFocus()
        }
    }

    fun toggleFavoriteCategoriesFilter(): Boolean {
        if (searchMode) hideSearch()
        if (categoryOrderEditMode) setCategoryOrderEditMode(false)
        setFavoriteCategoriesMode(!favoriteCategoriesMode)
        return favoriteCategoriesMode
    }

    fun isShowingFavoriteCategories(): Boolean = favoriteCategoriesMode

    fun toggleCategoryOrderEditMode() {
        if (categoriesDisplayMode == Constants.CATEGORIES_DISPLAY_MODE_GRID) {
            setCategoryOrderEditMode(false)
            return
        }
        if (searchMode) hideSearch()
        if (!categoryOrderEditMode && favoriteCategoriesMode) setFavoriteCategoriesMode(false)
        setCategoryOrderEditMode(!categoryOrderEditMode)
    }

    private fun setCategoryOrderEditMode(isEnabled: Boolean) {
        val effectiveEnabled = isEnabled &&
            categoriesDisplayMode == Constants.CATEGORIES_DISPLAY_MODE_LIST
        if (isEnabled && searchMode) hideSearch()
        if (!effectiveEnabled) {
            arguments?.putBoolean(ARG_ENABLE_ORDER_EDIT_MODE, false)
        }
        categoryOrderEditMode = effectiveEnabled
        categoryGroupsAdapter?.setEditMode(categoryOrderEditMode)
        updateCategoryOrderDoneButtonVisibility()
    }

    private fun updateCategoryOrderDoneButtonVisibility() {
        binding.categoryOrderDoneButton.visibility = if (categoryOrderEditMode) {
            View.VISIBLE
        } else {
            View.GONE
        }
        binding.topButtonsHolder.visibility = if (!categoryOrderEditMode && isOpenedFromJournalFilter()) {
            View.VISIBLE
        } else {
            View.GONE
        }
        bindCategoriesPanels()
    }

    private fun hideSearch() {
        requireView().hideKeyboard()
        binding.searchTil.editText?.text?.clear()
        filterLists("")
        binding.searchTil.visibility = View.GONE
        searchMode = false
    }

    private fun setFavoriteCategoriesMode(enabled: Boolean) {
        if (favoriteCategoriesMode && !enabled) {
            categoryGroupsAdapter?.collapseAll()
        }
        favoriteCategoriesMode = enabled
        filterLists(binding.searchTil.editText?.text?.toString().orEmpty())
    }

    private fun filterLists(query: String) {
        val normalizedQuery = query.lowercase(Locale.getDefault())
        val sourceCategories = if (favoriteCategoriesMode) {
            currentCategoriesList.filter { it.isFavorite }
        } else {
            currentCategoriesList
        }
        if (normalizedQuery.length < searchMinLength) {
            val parentIds = sourceCategories.mapNotNull { it.parentCategoryId }.toSet()
            updateCategoryTree(
                parentCategories = if (favoriteCategoriesMode) {
                    currentParentCategoriesList.filter { it.id in parentIds }
                } else {
                    currentParentCategoriesList
                },
                categories = sourceCategories,
                expandAll = favoriteCategoriesMode
            )
            return
        }

        val categoryMatches = sourceCategories.filter { category ->
            category.categoryName.lowercase(Locale.getDefault()).contains(normalizedQuery)
        }
        val categoryMatchParentIds = categoryMatches.mapNotNull { it.parentCategoryId }.toSet()
        val parentNameMatches = currentParentCategoriesList.filter { parentCategory ->
            parentCategory.name.lowercase(Locale.getDefault()).contains(normalizedQuery)
        }
        val parentNameMatchIds = parentNameMatches.mapNotNull { it.id }.toSet()
        val filteredParentCategories = currentParentCategoriesList.filter { parentCategory ->
            parentCategory.id?.let {
                it in categoryMatchParentIds || it in parentNameMatchIds
            } == true
        }
        val filteredCategories = sourceCategories.filter { category ->
            category in categoryMatches || category.parentCategoryId?.let { it in parentNameMatchIds } == true
        }
        val filteredCategoryParentIds = filteredCategories.mapNotNull { it.parentCategoryId }.toSet()
        updateCategoryTree(
            parentCategories = filteredParentCategories.filter { it.id in filteredCategoryParentIds },
            categories = filteredCategories,
            expandAll = true
        )
    }

    private fun updateCategoryTree(
        parentCategories: List<ParentCategories>,
        categories: List<Categories>,
        expandAll: Boolean
    ) {
        val parentCategoriesById = parentCategories.mapNotNull { parentCategory ->
            parentCategory.id?.let { it to parentCategory }
        }.toMap()

        val parentGroups = parentCategories.map { parentCategory ->
            CategoryGroup(
                parentCategory = parentCategory,
                categories = categories.filter { it.parentCategoryId == parentCategory.id }
            )
        }

        val withoutParentCategories = categories.filter {
            val parentCategoryId = it.parentCategoryId
            parentCategoryId == null || parentCategoriesById[parentCategoryId] == null
        }
        val withoutParentGroup = CategoryGroup(
            parentCategory = null,
            categories = withoutParentCategories
        )

        val groups = if (favoriteCategoriesMode && withoutParentCategories.isEmpty()) {
            parentGroups
        } else {
            parentGroups + withoutParentGroup
        }
        val topOrder = getTopOrder(groups)
        val adapter = categoryGroupsAdapter
        if (adapter == null) {
            categoryGroupsAdapter = CategoryGroupsAdapter(
                groups,
                topOrder,
                object : OnItemViewClickListener {
                    override fun onShortClick(selectedId: Int) {
                        if (categoryOrderEditMode) return
                        selectCategory(selectedId)
                    }

                    override fun onLongClick(selectedId: Int) {
                        if (categoryOrderEditMode) return
                        showSelectCategoryDialog(selectedId)
                    }
                },
                { parentCategory, isIncome ->
                    showNewCategoryDialog(MutableLiveData(parentCategory), isIncome)
                },
                { category ->
                    toggleCategoryFavorite(category)
                },
                { parentCategory ->
                    showChangeParentCategoryDialog(parentCategory)
                },
                object : OnClickCreateNewElementCallBack {
                    override fun onPress() {
                        showNewParentCategoryDialog()
                    }
                },
                { newTopOrder, parentCategories ->
                    saveTopOrder(newTopOrder)
                    parentCategoriesViewModel.saveParentCategoriesOrder(parentCategories)
                },
                { categories ->
                    categoriesViewModel.saveCategoriesOrder(categories)
                },
                displayMode = categoriesDisplayMode,
                flatMode = isSimpleAccountingMode,
                showAddRows = !favoriteCategoriesMode,
                showUsageCount = showUsageCount,
                draftCategoryIds = draftCategoryIds
            )
            categoryGroupsAdapter?.setEditMode(categoryOrderEditMode)
            binding.categoryTreeHolder.adapter = categoryGroupsAdapter
            setupCategoryTouchHelper()
        } else {
            adapter.updateList(
                groups = groups,
                topOrder = topOrder,
                expandAll = expandAll,
                showAddRows = !favoriteCategoriesMode,
                showUsageCount = showUsageCount,
                draftCategoryIds = draftCategoryIds
            )
        }
    }

    private fun setupCategoryTouchHelper() {
        if (categoryTouchHelper != null) return
        val itemTouchHelper = ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP or ItemTouchHelper.DOWN,
                0
            ) {
                override fun isLongPressDragEnabled(): Boolean = false

                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    if (!categoryOrderEditMode) return false
                    val fromPosition = viewHolder.adapterPosition
                    val toPosition = target.adapterPosition
                    if (
                        fromPosition == RecyclerView.NO_POSITION ||
                        toPosition == RecyclerView.NO_POSITION
                    ) return false
                    return categoryGroupsAdapter?.moveItem(
                        fromPosition,
                        toPosition
                    ) == true
                }

                override fun clearView(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder
                ) {
                    super.clearView(recyclerView, viewHolder)
                    categoryGroupsAdapter?.commitPendingOrderChanges()
                }

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit
            }
        )
        categoryGroupsAdapter?.setDragStartListener { holder ->
            itemTouchHelper.startDrag(holder)
        }
        itemTouchHelper.attachToRecyclerView(binding.categoryTreeHolder)
        categoryTouchHelper = itemTouchHelper
    }

    private fun setupCategoryLayoutManager() {
        binding.categoryTreeHolder.layoutManager = GridLayoutManager(
            requireContext(),
            CATEGORY_GRID_SPAN_COUNT
        ).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return categoryGroupsAdapter?.getSpanSize(position)
                        ?: CATEGORY_GRID_SPAN_COUNT
                }
            }
        }
    }

    private fun getTopOrder(groups: List<CategoryGroup>): List<String> {
        val savedOrder = requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
            .getString(Constants.CATEGORIES_TOP_ORDER, "")
            .orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
        return normalizeTopOrder(savedOrder, groups)
    }

    private fun saveTopOrder(topOrder: List<String>) {
        requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
            .edit()
            .putString(Constants.CATEGORIES_TOP_ORDER, topOrder.joinToString(","))
            .apply()
    }

    private fun getShowUsageCountSetting(): Boolean {
        return requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
            .getBoolean(
                Constants.CATEGORIES_SHOW_USAGE_COUNT,
                AccountingMode.get(requireContext()).showCategoryUsageCountByDefault
            )
    }

    private fun getCategoriesDisplayModeSetting(): String {
        return requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
            .getString(
                Constants.CATEGORIES_DISPLAY_MODE,
                Constants.CATEGORIES_DISPLAY_MODE_LIST
            )?.takeIf {
                it == Constants.CATEGORIES_DISPLAY_MODE_LIST ||
                    it == Constants.CATEGORIES_DISPLAY_MODE_GRID
            } ?: Constants.CATEGORIES_DISPLAY_MODE_LIST
    }

    private fun loadRecentCategoriesSettings() {
        val sharedPreferences = requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
        recentCategoriesExpanded = RecentCategoriesPanel.isExpanded(sharedPreferences)
        recentCategoriesShowLabels = RecentCategoriesPanel.shouldShowLabels(sharedPreferences)
        recentCategoriesShowTitle = RecentCategoriesPanel.shouldShowTitle(sharedPreferences)
        frequentCategoriesExpanded = FrequentCategoriesPanel.isExpanded(sharedPreferences)
        frequentCategoriesShowLabels = FrequentCategoriesPanel.shouldShowLabels(sharedPreferences)
        frequentCategoriesShowTitle = FrequentCategoriesPanel.shouldShowTitle(sharedPreferences)
    }

    private fun bindCategoriesPanels() {
        if (_binding == null) return
        bindRecentCategoriesPanel()
        bindFrequentCategoriesPanel()
        orderCategoriesPanels()
        binding.categoriesPanelsContainer.visibility =
            if (binding.recentCategoriesPanel.visibility == View.VISIBLE ||
                binding.frequentCategoriesPanel.visibility == View.VISIBLE
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun bindRecentCategoriesPanel() {
        if (_binding == null) return
        val sharedPreferences = requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
        val recentIds = RecentCategoriesPanel.ids(sharedPreferences)
        val categoriesById = currentCategoriesList.mapNotNull { category ->
            category.categoriesId?.let { it to category }
        }.toMap()
        val recentCategories = recentIds.mapNotNull { categoriesById[it] }
        val isPanelVisible = RecentCategoriesPanel.isEnabled(sharedPreferences) &&
            !categoryOrderEditMode &&
            recentCategories.isNotEmpty()

        binding.recentCategoriesPanel.visibility = if (isPanelVisible) View.VISIBLE else View.GONE
        if (!isPanelVisible) return

        binding.recentCategoriesTitle.visibility =
            if (recentCategoriesShowTitle) View.VISIBLE else View.GONE
        binding.recentCategoriesRow.removeAllViews()
        val languageTag = AppLanguage.getSelectedTag(requireContext())
        recentCategories.forEach { category ->
            val item = layoutInflater.inflate(
                R.layout.view_recent_category_item,
                binding.recentCategoriesRow,
                false
            )
            val name = category.displayName(languageTag)
            item.contentDescription = name
            item.findViewById<ImageView>(R.id.recentCategoryIcon)
                .setCategoryIcon(category.iconKey)
            item.findViewById<TextView>(R.id.recentCategoryLabel).apply {
                text = name.lowercase(Locale.getDefault())
                visibility = if (recentCategoriesShowLabels) View.VISIBLE else View.GONE
            }
            item.setOnClickListener {
                category.categoriesId?.let(::selectCategory)
            }
            binding.recentCategoriesRow.addView(item)
        }
        setRecentCategoriesExpanded(recentCategoriesExpanded, animate = false, persist = false)
    }

    private fun bindFrequentCategoriesPanel() {
        if (_binding == null) return
        val sharedPreferences = requireContext()
            .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
        val frequentCategories = FrequentCategoriesPanel.categories(
            sourceCategories = currentCategoriesList,
            sharedPreferences = sharedPreferences
        )
        val isPanelVisible = FrequentCategoriesPanel.isEnabled(sharedPreferences) &&
            !categoryOrderEditMode &&
            frequentCategories.isNotEmpty()

        binding.frequentCategoriesPanel.visibility = if (isPanelVisible) View.VISIBLE else View.GONE
        if (!isPanelVisible) return

        binding.frequentCategoriesTitle.visibility =
            if (frequentCategoriesShowTitle) View.VISIBLE else View.GONE
        binding.frequentCategoriesRow.removeAllViews()
        val languageTag = AppLanguage.getSelectedTag(requireContext())
        frequentCategories.forEach { category ->
            val item = layoutInflater.inflate(
                R.layout.view_recent_category_item,
                binding.frequentCategoriesRow,
                false
            )
            val name = category.displayName(languageTag)
            item.contentDescription = name
            item.findViewById<ImageView>(R.id.recentCategoryIcon)
                .setCategoryIcon(category.iconKey)
            item.findViewById<TextView>(R.id.recentCategoryLabel).apply {
                text = name.lowercase(Locale.getDefault())
                visibility = if (frequentCategoriesShowLabels) View.VISIBLE else View.GONE
            }
            item.setOnClickListener {
                category.categoriesId?.let(::selectCategory)
            }
            binding.frequentCategoriesRow.addView(item)
        }
        setFrequentCategoriesExpanded(frequentCategoriesExpanded, animate = false, persist = false)
    }

    private fun orderCategoriesPanels() {
        val container = binding.categoriesPanelsContainer
        val panels = mapOf(
            Constants.CATEGORIES_PANEL_RECENT to binding.recentCategoriesPanel,
            Constants.CATEGORIES_PANEL_FREQUENT to binding.frequentCategoriesPanel
        )
        val visiblePanelKeys = CategoriesPanelsOrder.get(
            requireContext().getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
        ).filter { panels[it]?.visibility == View.VISIBLE }
        val panelGap = resources.getDimensionPixelSize(R.dimen.margin_half_normal)
        CategoriesPanelsOrder.get(
            requireContext().getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
        ).forEach { panelKey ->
            panels[panelKey]?.let { panel ->
                container.removeView(panel)
                panel.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = if (visiblePanelKeys.firstOrNull() == panelKey) 0 else panelGap
                }
                container.addView(panel)
            }
        }
    }

    private fun setRecentCategoriesExpanded(
        expanded: Boolean,
        animate: Boolean,
        persist: Boolean
    ) {
        recentCategoriesExpanded = expanded
        binding.recentCategoriesExpandButton.setImageResource(
            if (expanded) R.drawable.category_arrow_drop_up else R.drawable.category_arrow_drop_down
        )
        val targetHeight = if (expanded) requireContext().dpToPx(52) else 0
        val scroll = binding.recentCategoriesScroll
        if (animate) {
            val startHeight = scroll.height
            android.animation.ValueAnimator.ofInt(startHeight, targetHeight).apply {
                duration = 250L
                addUpdateListener { animator ->
                    scroll.layoutParams = scroll.layoutParams.apply {
                        height = animator.animatedValue as Int
                    }
                }
                start()
            }
        } else {
            scroll.layoutParams = scroll.layoutParams.apply {
                height = targetHeight
            }
        }
        if (persist) {
            requireContext()
                .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.RECENT_CATEGORIES_PANEL_EXPANDED, expanded)
                .apply()
        }
    }

    private fun setFrequentCategoriesExpanded(
        expanded: Boolean,
        animate: Boolean,
        persist: Boolean
    ) {
        frequentCategoriesExpanded = expanded
        binding.frequentCategoriesExpandButton.setImageResource(
            if (expanded) R.drawable.category_arrow_drop_up else R.drawable.category_arrow_drop_down
        )
        val targetHeight = if (expanded) requireContext().dpToPx(52) else 0
        val scroll = binding.frequentCategoriesScroll
        if (animate) {
            val startHeight = scroll.height
            android.animation.ValueAnimator.ofInt(startHeight, targetHeight).apply {
                duration = 250L
                addUpdateListener { animator ->
                    scroll.layoutParams = scroll.layoutParams.apply {
                        height = animator.animatedValue as Int
                    }
                }
                start()
            }
        } else {
            scroll.layoutParams = scroll.layoutParams.apply {
                height = targetHeight
            }
        }
        if (persist) {
            requireContext()
                .getSharedPreferences(Constants.SP_NAME, android.content.Context.MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.FREQUENT_CATEGORIES_PANEL_EXPANDED, expanded)
                .apply()
        }
    }

    private fun showSelectCategoryDialog(selectedId: Int) {
        launchIo {
            val category: Categories? = categoriesViewModel.getSelectedCategory(selectedId)
            val parentCategoriesList: List<ParentCategories> =
                parentCategoriesViewModel.parentCategoriesList.value!!.toList().sortedBy { it.name }
            launchUi {
                val dialog = SelectCategoryDialog(category, parentCategoriesList,
                    object : OnItemSelectForChangeCallBack {
                        override fun onSelect(id: Int) {
                            showChangeCategoryDialog(category)
                        }
                    },
                    object : OnItemSelectForSelectCallBackInt {
                        override fun onSelect(id: Int) {
                            selectCategory(id)
                        }
                    })
                dialog.show(childFragmentManager, getString(R.string.tag_show_dialog))
            }
        }
    }

    private fun selectCategory(selectedId: Int) {
        if (isOpenedForCategorySelection()) {
            categoriesViewModel.saveData(navControlHelper, selectedId)
            navControlHelper.moveToPreviousFragment()
        } else {
            categoriesViewModel.saveCategoryForNewMoneyMoving(selectedId)
            navControlHelper.toSelectedFragment(R.id.nav_new_money_moving)
        }
    }

    private fun toggleCategoryFavorite(category: Categories) {
        val categoryId = category.categoriesId ?: return
        val nextFavoriteValue = !category.isFavorite
        categoriesViewModel.updateCategoryFavorite(categoryId, nextFavoriteValue)
        showMessage(
            getString(
                if (nextFavoriteValue) R.string.message_category_added_to_favorites
                else R.string.message_category_removed_from_favorites
            )
        )
    }

    private fun isOpenedForCategorySelection(): Boolean {
        return when (arguments?.getString(ARG_OPEN_MODE)) {
            OPEN_MODE_JOURNAL_FILTER,
            OPEN_MODE_NEW_PAYMENT,
            OPEN_MODE_CHANGE_PAYMENT,
            OPEN_MODE_NEW_FAST_PAYMENT,
            OPEN_MODE_CHANGE_FAST_PAYMENT -> true
            else -> false
        }
    }

    private fun isOpenedFromJournalFilter(): Boolean {
        return arguments?.getString(ARG_OPEN_MODE) == OPEN_MODE_JOURNAL_FILTER
    }

    private fun showChangeCategoryDialog(category: Categories?) {
        val parentCategoriesList = parentCategoriesViewModel.getParentCategoriesList()
        launchUi {
            val dialog = ChangeCategoryDialog(category,
                parentCategoriesList,
                !isSimpleAccountingMode,
                object : OnChangeCategoryCallBack {
//                override fun changeWithoutIcon(id: Int, name: String, isIncome: Boolean) {
//                    categoriesViewModel.saveChangedCategory(id,name,isIncome)
//                }

                    override fun changeCategoryWithoutParentCategory(
                        id: Int,
                        name: String,
                        isIncome: Boolean,
                        iconKey: String
                    ) {
                        categoriesViewModel.saveChangedCategoryWithoutParentCategory(
                            id,
                            name,
                            isIncome,
                            iconKey
                        )
                    }

                    override fun changeCategoryFull(
                        id: Int,
                        name: String,
                        isIncome: Boolean,
                        iconKey: String,
                        parentCategoryId: Int
                    ) {
                        categoriesViewModel.saveChangedCategoryFull(
                            id,
                            name,
                            isIncome,
                            iconKey,
                            parentCategoryId
                        )
                    }
                })
            dialog.show(childFragmentManager, getString(R.string.tag_show_dialog))
        }
    }

    private fun showNewCategoryDialog(
        parentCategoriesResult: MutableLiveData<ParentCategories?>,
        initialIsIncome: Boolean? = null
    ) {
        val result = categoriesViewModel.getNamesList()
        val parentCategoriesList = parentCategoriesViewModel.getParentCategoriesList()

        launchUi {
            val dialog = NewCategoryDialog(result,
                parentCategoriesResult,
                parentCategoriesList,
                !isSimpleAccountingMode,
                initialIsIncome,
                object : OnAddNewCategoryCallBack {

                    override fun addAndSelectWithoutParentCategory(
                        name: String,
                        isIncome: Boolean,
                        isSelect: Boolean,
                        iconKey: String
                    ) {
                        val category = Categories(
                            categoryName = name,
                            isIncome = isIncome,
                            icon = R.drawable.no_image,
                            parentCategoryId = null,
                            iconKey = iconKey
                        )
                        val result: Long = categoriesViewModel.addNewCategory(category)
                        if (isSelect) {
                            selectCategory(result.toInt())
                        }
                    }

                    override fun addAndSelectFull(
                        name: String,
                        parentCategoryId: Int,
                        isIncome: Boolean,
                        isSelect: Boolean,
                        iconKey: String
                    ) {
                        val category = Categories(
                            categoryName = name,
                            isIncome = isIncome,
                            icon = R.drawable.no_image,
                            parentCategoryId = parentCategoryId,
                            iconKey = iconKey
                        )
                        val result: Long = categoriesViewModel.addNewCategory(category)
                        if (isSelect) {
                            selectCategory(result.toInt())
                        }
                    }
                })
            dialog.show(childFragmentManager, getString(R.string.tag_show_dialog))
        }
    }

    private fun showNewParentCategoryDialog() {
        launchUi {
            val dialog = NewParentCategoryDialog(
                object : OnAddNewParentCategoryCallBack {
                    override fun add(name: String, iconKey: String) {
                        val parentCategory = ParentCategories(
                            name = name,
                            icon = R.drawable.no_image,
                            iconKey = iconKey
                        )
                        parentCategoriesViewModel.addNewParentCategory(parentCategory)
                    }

                }

            )
            dialog.show(childFragmentManager, getString(R.string.tag_show_dialog))
        }
    }

    private fun showChangeParentCategoryDialog(parentCategory: ParentCategories) {
        launchUi {
            ChangeParentCategoryDialog(
                parentCategory,
                object : OnChangeParentCategory {
                    override fun onChange(id: Int, name: String, iconKey: String) {
                        parentCategoriesViewModel.saveChangedParentCategory(id, name, iconKey)
                    }
                }
            ).show(childFragmentManager, getString(R.string.tag_show_dialog))
        }
    }

    private fun showMessage(s: String) {
        Toast.makeText(context, s, Toast.LENGTH_LONG).show()
    }

    override fun onResume() {
        super.onResume()
        showUsageCount = getShowUsageCountSetting()
        val nextDisplayMode = if (isSimpleAccountingMode) {
            Constants.CATEGORIES_DISPLAY_MODE_GRID
        } else {
            getCategoriesDisplayModeSetting()
        }
        if (nextDisplayMode != categoriesDisplayMode) {
            categoriesDisplayMode = nextDisplayMode
            setCategoryOrderEditMode(false)
            categoryTouchHelper?.attachToRecyclerView(null)
            categoryTouchHelper = null
            binding.categoryTreeHolder.adapter = null
            categoryGroupsAdapter = null
            setupCategoryLayoutManager()
            filterLists(binding.searchTil.editText?.text?.toString().orEmpty())
        }
        loadRecentCategoriesSettings()
        categoriesViewModel.reloadCategories()
        refreshDraftIndicators()
    }

    private fun refreshDraftIndicators() {
        viewLifecycleOwner.lifecycleScope.launch {
            val ids = dataBase.getDataBase(requireContext()).paymentDraftDao()
                .getCategoryIdsWithDrafts()
                .toSet()
            draftCategoryIds = ids
            categoryGroupsAdapter?.setDraftCategoryIds(ids)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        categoryTouchHelper?.attachToRecyclerView(null)
        categoryTouchHelper = null
        categoryGroupsAdapter = null
        _binding = null
    }
}

private fun android.content.Context.dpToPx(value: Int): Int {
    return (resources.displayMetrics.density * value + 0.5f).toInt()
}
