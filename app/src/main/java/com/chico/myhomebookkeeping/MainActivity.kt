package com.chico.myhomebookkeeping

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import com.google.android.material.navigation.NavigationView
import com.google.android.material.appbar.AppBarLayout
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.MenuItemCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.chico.myhomebookkeeping.checks.CheckNightMode
import com.chico.myhomebookkeeping.backup.DatabaseRestoreManager
import com.chico.myhomebookkeeping.helpers.Message
import com.chico.myhomebookkeeping.helpers.UiHelper
import com.chico.myhomebookkeeping.icons.IconResourceSynchronizer
import com.chico.myhomebookkeeping.obj.AppLanguage
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.obj.Colors
import com.chico.myhomebookkeeping.obj.DayNightMode
import com.chico.myhomebookkeeping.sp.EraseSP
import com.chico.myhomebookkeeping.obj.QuickAccessPanel
import com.chico.myhomebookkeeping.ui.categories.CategoriesFragment
import com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving.NewMoneyMovingFragment
import com.chico.myhomebookkeeping.ui.dialogs.WhatNewInLastVersionDialog
import com.chico.myhomebookkeeping.ui.fastPaymentsPackage.fastPayments.UpdateViewModel
import com.chico.myhomebookkeeping.ui.firstLaunch.FirstLaunchStateManager
import com.chico.myhomebookkeeping.ui.settings.SettingsFragment
import com.chico.myhomebookkeeping.ui.quickAccess.QuickAccessPagerFragment
import com.chico.myhomebookkeeping.update.CriticalStartupUpdates
import com.chico.myhomebookkeeping.utils.launchUi
import kotlinx.coroutines.runBlocking
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private val checkNightMode = CheckNightMode()
    private lateinit var eraseSP: EraseSP
    private var searchMenuItem: MenuItem? = null
    private var favoriteCategoriesMenuItem: MenuItem? = null
    private var categorySettingsMenuItem: MenuItem? = null
    private var quickPaymentSettingsMenuItem: MenuItem? = null

    private lateinit var spEditor: SharedPreferences.Editor

    private lateinit var navController: NavController
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var navHostView: View
    private lateinit var appBarLayout: AppBarLayout
    private lateinit var navView: NavigationView
    private var navHostInitialPadding = ViewPadding()
    private lateinit var sharedPreferences: SharedPreferences
    private var isQuickAccessDestinationListenerAdded = false
    private var isUpdatingQuickAccessSelection = false
    private var latestSystemBarInsets = InsetsState()
    private val quickAccessSettingsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Constants.QUICK_ACCESS_PANEL_ITEMS && ::bottomNavigationView.isInitialized) {
                setupQuickAccessPanel()
            } else if (key == Constants.ARGS_NEW_PAYMENT_DRAFT_ACTIVE && ::bottomNavigationView.isInitialized) {
                pagerFragment()?.refreshPages()
            } else if (key == Constants.PAGE_SWIPE_SPEED_LEVEL && ::bottomNavigationView.isInitialized) {
                updatePageSwipeSpeedThreshold()
            }
        }
    private val uiHelper = UiHelper()
    lateinit var mainActivityViewModel: MainActivityViewModel
    private var hasCheckedWhatsNewThisSession = false
    var currentQuickAccessDestination: Int? = null
        private set

    override fun attachBaseContext(newBase: Context) {
        // Apply the saved AppCompat locale before fragments are restored.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            AppLanguage.applySelectedLanguage(newBase)
        }
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            AppLanguage.applySelectedLanguage(this)
        }
        FirstLaunchStateManager.prepareForLaunch(
            applicationContext,
            isColdStart = savedInstanceState == null
        )
        DatabaseRestoreManager.applyPendingRestore(applicationContext)
        IconResourceSynchronizer.synchronize(applicationContext)
        CriticalStartupUpdates.run(application)
        setContentView(R.layout.activity_main)

        mainActivityViewModel = ViewModelProvider(this).get(MainActivityViewModel::class.java)
        sharedPreferences = getSharedPreferences(Constants.SP_NAME, MODE_PRIVATE)
        sharedPreferences.registerOnSharedPreferenceChangeListener(quickAccessSettingsListener)

        uiMode()
        setupSystemBarIconAppearance()
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        appBarLayout = findViewById(R.id.app_bar_layout)
        bottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigationView.isSaveEnabled = false

        val drawerLayout: DrawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)
        navHostView = findViewById(R.id.nav_host_fragment)
        setupWindowInsets(drawerLayout)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        navController = navHostFragment.navController
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_money_moving,
                R.id.nav_quick_access_pager,
                R.id.nav_reports,
                R.id.nav_fast_payments_fragment,
                R.id.nav_new_money_moving,
                R.id.nav_new_transfer,
                R.id.nav_categories,
                R.id.nav_currencies,
                R.id.nav_cash_account,
                R.id.nav_events,
                R.id.nav_setting
            ),
            drawerLayout
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
        navView.setNavigationItemSelectedListener { item ->
            navigateToTopLevelDestination(item.itemId)
            drawerLayout.closeDrawers()
            true
        }

        setupQuickAccessPanel()

        hideToolbarAndBottomNavigation(toolbar)
        setupSearchMenuVisibility()
//        eraseSP.eraseTempSP()

        if (savedInstanceState == null) {
            val isFirstLaunch = mainActivityViewModel.checkIsFirstLaunch()
            if (isFirstLaunch) {
                navController.navigate(R.id.nav_first_launch_setup_fragment)
            } else {
                val startDestinationId = mainActivityViewModel.getStartDestinationId()
                if (QuickAccessPanel.getItems(sharedPreferences).any { it.destinationId == startDestinationId }) {
                    navigateToTopLevelDestination(startDestinationId)
                }
            }
        } else {
            val restoredDestinationId = navController.currentDestination?.id
            val quickAccessDestinationIds = QuickAccessPanel.getItems(sharedPreferences)
                .map { it.destinationId }
            val hasActiveDraftPage = sharedPreferences.getBoolean(
                Constants.ARGS_NEW_PAYMENT_DRAFT_ACTIVE,
                false
            ) && R.id.nav_categories in quickAccessDestinationIds
            if (restoredDestinationId != null &&
                (restoredDestinationId in quickAccessDestinationIds ||
                    restoredDestinationId == R.id.nav_new_money_moving && hasActiveDraftPage)
            ) {
                navigateToTopLevelDestination(restoredDestinationId)
            }
        }
//        if (mainActivityViewModel.checkIsFirstLaunch()) navController.navigate(R.id.nav_first_launch_fragment)
    }

    override fun onResume() {
        super.onResume()
        maybeShowWhatsNewAfterUpdate()
    }

    fun showWhatsNewAfterFirstLaunchIfNeeded() {
        maybeShowWhatsNewAfterUpdate()
    }

    private fun maybeShowWhatsNewAfterUpdate() {
        if (hasCheckedWhatsNewThisSession) return
        if (isFirstLaunchFlowActive()) return

        hasCheckedWhatsNewThisSession = true
        window.decorView.post {
            checkVersionUpdateAndShowWhatsNew()
        }
    }

    private fun checkVersionUpdateAndShowWhatsNew() {
        if (mainActivityViewModel.isLastVersionOfProgramChecked()) return

        ViewModelProvider(this).get(UpdateViewModel::class.java).update()
        WhatNewInLastVersionDialog().show(
            supportFragmentManager,
            getString(R.string.tag_show_dialog)
        )
        mainActivityViewModel.setLastVersionChecked()
    }

    private fun isFirstLaunchFlowActive(): Boolean {
        if (mainActivityViewModel.checkIsFirstLaunch()) return true
        if (FirstLaunchStateManager.isUsageModeDialogPending(applicationContext)) return true
        if (FirstLaunchStateManager.isSetupInProgress(applicationContext)) return true

        return when (navController.currentDestination?.id) {
            R.id.nav_first_launch_setup_fragment,
            R.id.nav_first_launch_select_currencies_fragment,
            R.id.nav_first_launch_fragment -> true
            else -> false
        }
    }

    private fun uiMode() {
        runBlocking {
            checkIsNightModeOn()
            uiColors()
        }
    }

    private fun checkIsNightModeOn() {
        DayNightMode.setIsNightMode(checkNightMode.isNightMode(context = applicationContext))
    }

    private fun uiColors() {
        Colors.setColors(resources)
    }

    private fun hideToolbarAndBottomNavigation(toolbar: Toolbar) {
        launchUi {
            navController.addOnDestinationChangedListener { _, destination, _ ->
                when (destination.id) {
//                    R.id.nav_fast_payments_fragment->{
//                        bottomNavigationView.selectedItemId = R.id.nav_fast_payments_fragment
//                    }
                    R.id.nav_first_launch_setup_fragment -> {
                        uiHelper.hideUiElement(toolbar)
                        uiHelper.hideUiElement(bottomNavigationView)
                    }
                    R.id.nav_first_launch_select_currencies_fragment->{
                        uiHelper.hideUiElement(toolbar)
                        uiHelper.hideUiElement(bottomNavigationView)
                    }
                    R.id.nav_help_fragment -> {
                        uiHelper.hideUiElement(toolbar)
                        uiHelper.hideUiElement(bottomNavigationView)
                    }
                    R.id.nav_first_launch_fragment -> {
                        uiHelper.hideUiElement(toolbar)
                        uiHelper.hideUiElement(bottomNavigationView)
                    }
//                    R.id.nav_new_money_moving->{
//                        uiHelper.hideUiElement(bottomNavigation)
//                    }
                    R.id.nav_time_period -> {
                        uiHelper.hideUiElement(bottomNavigationView)
                    }
                    else -> {
                        uiHelper.showUiElement(toolbar)
                        uiHelper.showUiElement(bottomNavigationView)
                    }
                }
                applyNavHostInsets()
            }
        }
    }

    private fun setupSystemBarIconAppearance() {
        val isNightMode =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                    Configuration.UI_MODE_NIGHT_YES
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = !isNightMode
        }
    }

    private fun setupWindowInsets(drawerLayout: DrawerLayout) {
        val appBarInitialPadding = appBarLayout.recordInitialPadding()
        val navViewInitialPadding = navView.recordInitialPadding()
        navHostInitialPadding = navHostView.recordInitialPadding()
        val bottomNavigationInitialPadding = bottomNavigationView.recordInitialPadding()
        val bottomNavigationInitialHeight = bottomNavigationView.layoutParams.height

        // Edge-to-edge mode draws behind system bars, so each chrome view reapplies its own safe padding.
        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            latestSystemBarInsets = InsetsState(
                top = systemBars.top,
                bottom = systemBars.bottom,
                imeBottom = ime.bottom
            )

            appBarLayout.updatePadding(top = appBarInitialPadding.top + systemBars.top)
            navView.updatePadding(
                top = navViewInitialPadding.top + systemBars.top,
                bottom = navViewInitialPadding.bottom + systemBars.bottom
            )
            bottomNavigationView.updatePadding(
                bottom = bottomNavigationInitialPadding.bottom + systemBars.bottom
            )
            bottomNavigationView.updateLayoutHeight(
                baseHeight = bottomNavigationInitialHeight,
                extraHeight = systemBars.bottom
            )
            applyNavHostInsets()
            insets
        }
    }

    private fun applyNavHostInsets() {
        // IME and navigation bar are mutually exclusive in practice; keep the larger safe area.
        navHostView.updatePadding(
            bottom = navHostInitialPadding.bottom +
                    maxOf(latestSystemBarInsets.bottom, latestSystemBarInsets.imeBottom)
        )
    }

    private fun View.recordInitialPadding() = ViewPadding(
        left = paddingLeft,
        top = paddingTop,
        right = paddingRight,
        bottom = paddingBottom
    )

    private fun View.updateLayoutHeight(baseHeight: Int, extraHeight: Int) {
        if (baseHeight <= 0) return
        val newHeight = baseHeight + extraHeight
        if (layoutParams.height == newHeight) return
        layoutParams = (layoutParams as ViewGroup.LayoutParams).apply {
            height = newHeight
        }
    }

    private data class ViewPadding(
        val left: Int = 0,
        val top: Int = 0,
        val right: Int = 0,
        val bottom: Int = 0
    )

    private data class InsetsState(
        val top: Int = 0,
        val bottom: Int = 0,
        val imeBottom: Int = 0
    )

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        searchMenuItem = menu.findItem(R.id.search_button)
        favoriteCategoriesMenuItem = menu.findItem(R.id.favorite_categories_button)
        categorySettingsMenuItem = menu.findItem(R.id.category_settings_button)
        quickPaymentSettingsMenuItem = menu.findItem(R.id.quick_payment_settings_button)
        val effectiveDestinationId = effectiveDestinationId()
        val isCategoriesDestination = effectiveDestinationId == R.id.nav_categories
        val isSectionSettingsDestination =
            isSectionSettingsDestination(effectiveDestinationId)
        val isNewMoneyMovingDestination =
            effectiveDestinationId == R.id.nav_new_money_moving ||
                    effectiveDestinationId == R.id.nav_new_transfer
        searchMenuItem?.isVisible = isCategoriesDestination
        favoriteCategoriesMenuItem?.isVisible = isCategoriesDestination
        categorySettingsMenuItem?.isVisible =
            isSectionSettingsDestination && !isNewMoneyMovingDestination
        updateFavoriteCategoriesMenuIcon(false)
        quickPaymentSettingsMenuItem?.isVisible = isNewMoneyMovingDestination
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.search_button -> {
                val fragment = getCurrentFragment<CategoriesFragment>()
                fragment?.toggleSearch()
                updateFavoriteCategoriesMenuIcon(fragment?.isShowingFavoriteCategories() == true)
                true
            }
            R.id.favorite_categories_button -> {
                val showingFavorites = getCurrentFragment<CategoriesFragment>()
                    ?.toggleFavoriteCategoriesFilter() == true
                updateFavoriteCategoriesMenuIcon(showingFavorites)
                Toast.makeText(
                    this,
                    if (showingFavorites) R.string.message_favorite_categories
                    else R.string.message_all_categories,
                    Toast.LENGTH_SHORT
                ).show()
                true
            }
            R.id.quick_payment_settings_button -> {
                openSettingsSection(SettingsFragment.SECTION_QUICK_PAYMENT)
                true
            }
            R.id.category_settings_button -> {
                openSettingsSection(
                    settingsSectionForDestination(effectiveDestinationId())
                        ?: SettingsFragment.SECTION_CATEGORIES
                )
                true
            }
//            Help will be created later; keep the action disabled with the hidden menu item.
//            R.id.help_button -> {
//                navController.navigate(R.id.nav_help_fragment)
//                true
//            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        when (navController.currentDestination?.id) {
            // First launch must be completed through the setup steps.
            R.id.nav_first_launch_setup_fragment,
            R.id.nav_first_launch_select_currencies_fragment,
            R.id.nav_first_launch_fragment -> return
            else -> super.onBackPressed()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    private fun setupSearchMenuVisibility() {
        navController.addOnDestinationChangedListener { _, destination, arguments ->
            val effectiveId = if (destination.id == R.id.nav_quick_access_pager) currentQuickAccessDestination else destination.id
            val isCategoriesDestination = effectiveId == R.id.nav_categories
            val isSectionSettingsDestination = isSectionSettingsDestination(effectiveId)
            val isNewMoneyMovingDestination =
                effectiveId == R.id.nav_new_money_moving || effectiveId == R.id.nav_new_transfer
            searchMenuItem?.isVisible = isCategoriesDestination
            favoriteCategoriesMenuItem?.isVisible = isCategoriesDestination
            categorySettingsMenuItem?.isVisible =
                isSectionSettingsDestination && !isNewMoneyMovingDestination
            updateFavoriteCategoriesMenuIcon(false)
            quickPaymentSettingsMenuItem?.isVisible = isNewMoneyMovingDestination
            updateCategoriesTitle(destination.id, arguments)
        }
    }

    private fun updateCategoriesTitle(destinationId: Int, arguments: Bundle?) {
        if (destinationId != R.id.nav_categories) return

        val titleRes = if (
            arguments?.getString(CategoriesFragment.ARG_OPEN_MODE) ==
            CategoriesFragment.OPEN_MODE_JOURNAL_FILTER ||
            arguments?.getBoolean(CategoriesFragment.ARG_ENABLE_ORDER_EDIT_MODE) == true
        ) {
            R.string.fragment_label_categories
        } else {
            R.string.fragment_label_category_entry
        }
        supportActionBar?.setTitle(titleRes)
    }

    private fun setupQuickAccessPanel() {
        val menu = bottomNavigationView.menu
        while (menu.size() > 0) {
            menu.removeItem(menu.getItem(0).itemId)
        }
        QuickAccessPanel.getItems(sharedPreferences).forEachIndexed { index, item ->
            val isCategoriesPlus = item.key == "categories_plus"
            val menuItem = menu.add(
                Menu.NONE,
                item.destinationId,
                index,
                if (isCategoriesPlus) getString(R.string.quick_access_categories_add) else getString(item.titleRes)
            ).setIcon(item.iconRes)
            if (isCategoriesPlus) {
                val categoriesLabel = getString(R.string.bottom_navigation_categories)
                MenuItemCompat.setContentDescription(menuItem, categoriesLabel)
                MenuItemCompat.setTooltipText(menuItem, categoriesLabel)
            }
        }
        pagerFragment()?.refreshPages()
        currentQuickAccessDestination?.let { if (menu.findItem(it) != null) bottomNavigationView.selectedItemId = it }
        bottomNavigationView.setOnItemSelectedListener { item ->
            if (isUpdatingQuickAccessSelection) {
                true
            } else if (navController.currentDestination?.id == R.id.nav_quick_access_pager) {
                saveDraftBeforeLeavingPayment()
                pagerFragment()?.showDestination(item.itemId)
            } else if (navController.currentDestination?.id != item.itemId) {
                saveDraftBeforeLeavingPayment()
                navigateToTopLevelDestination(item.itemId)
            }
            true
        }
        updatePageSwipeSpeedThreshold()
        if (!isQuickAccessDestinationListenerAdded) {
            isQuickAccessDestinationListenerAdded = true
            navController.addOnDestinationChangedListener { _, destination, _ ->
                if (destination.id != R.id.nav_quick_access_pager && bottomNavigationView.menu.findItem(destination.id) != null) {
                    bottomNavigationView.selectedItemId = destination.id
                }
            }
        }
    }

    private fun updatePageSwipeSpeedThreshold() {
        val level = sharedPreferences.getInt(
            Constants.PAGE_SWIPE_SPEED_LEVEL,
            Constants.PAGE_SWIPE_SPEED_DEFAULT_LEVEL
        )
        val recycler = pagerFragment()?.view?.let { (it as? androidx.viewpager2.widget.ViewPager2)?.getChildAt(0) as? androidx.recyclerview.widget.RecyclerView }
        recycler?.let {
            runCatching {
                val field = androidx.recyclerview.widget.RecyclerView::class.java.getDeclaredField("mMinFlingVelocity")
                field.isAccessible = true
                field.setInt(it, (Constants.pageSwipeSpeedDpPerSecond(level) * resources.displayMetrics.density).toInt())
            }
        }
    }

    fun onQuickAccessPageSelected(destinationId: Int) {
        currentQuickAccessDestination = destinationId
        if (::bottomNavigationView.isInitialized && bottomNavigationView.menu.findItem(destinationId) != null) {
            if (bottomNavigationView.selectedItemId != destinationId) {
                isUpdatingQuickAccessSelection = true
                try {
                    bottomNavigationView.selectedItemId = destinationId
                } finally {
                    isUpdatingQuickAccessSelection = false
                }
            }
        }
        navController.graph.findNode(destinationId)?.label?.let { supportActionBar?.title = it }
        val categories = destinationId == R.id.nav_categories
        searchMenuItem?.isVisible = categories
        favoriteCategoriesMenuItem?.isVisible = categories
        val sectionSettings = isSectionSettingsDestination(destinationId)
        categorySettingsMenuItem?.isVisible = sectionSettings
        quickPaymentSettingsMenuItem?.isVisible = destinationId == R.id.nav_new_money_moving || destinationId == R.id.nav_new_transfer
        updatePageSwipeSpeedThreshold()
        updateCategoriesTitle(destinationId, if (destinationId == R.id.nav_categories) CategoriesFragment.openModeArgs(CategoriesFragment.OPEN_MODE_STANDALONE) else null)
        invalidateOptionsMenu()
    }

    fun onQuickAccessSwipeStarted() {
        if (currentQuickAccessDestination == R.id.nav_new_money_moving) {
            pagerFragment()?.savePaymentDraft()
        }
    }

    private fun effectiveDestinationId(): Int? =
        if (navController.currentDestination?.id == R.id.nav_quick_access_pager) currentQuickAccessDestination
        else navController.currentDestination?.id

    private fun pagerFragment(): QuickAccessPagerFragment? =
        (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment)
            ?.childFragmentManager?.primaryNavigationFragment as? QuickAccessPagerFragment

    private fun saveDraftBeforeLeavingPayment() {
        if (navController.currentDestination?.id == R.id.nav_quick_access_pager) {
            pagerFragment()?.savePaymentDraft()
            return
        }
        if (navController.currentDestination?.id != R.id.nav_new_money_moving) return
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment ?: return
        (navHostFragment.childFragmentManager.primaryNavigationFragment as? NewMoneyMovingFragment)
            ?.saveDraftIfStarted()
    }

    private fun updateFavoriteCategoriesMenuIcon(showingFavorites: Boolean) {
        favoriteCategoriesMenuItem?.setIcon(
            if (showingFavorites) R.drawable.ic_star_toolbar_favorite
            else R.drawable.ic_star_toolbar_all
        )
    }

    private fun openSettingsSection(section: String) {
        navController.navigate(
            R.id.nav_setting,
            settingsSectionArgs(section)
        )
    }

    private fun navigateToTopLevelDestination(destinationId: Int) {
        val selectedKeys = QuickAccessPanel.getItems(sharedPreferences).map { it.destinationId }
        val draftPage = sharedPreferences.getBoolean(Constants.ARGS_NEW_PAYMENT_DRAFT_ACTIVE, false) &&
                selectedKeys.contains(R.id.nav_categories)
        val isQuickAccessDestination = destinationId in selectedKeys ||
                destinationId == R.id.nav_new_money_moving && draftPage
        if (isQuickAccessDestination) {
            saveDraftBeforeLeavingPayment()
            if (navController.currentDestination?.id == R.id.nav_quick_access_pager) {
                pagerFragment()?.showDestination(destinationId)
            } else {
                val args = Bundle().apply {
                    putInt(QuickAccessPagerFragment.ARG_START_DESTINATION_ID, destinationId)
                }
                val navOptions = NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(navController.graph.id, true)
                    .build()
                navController.navigate(R.id.nav_quick_access_pager, args, navOptions)
            }
            return
        }
        val optionsBuilder = NavOptions.Builder()
            .setLaunchSingleTop(true)
        optionsBuilder
            .setEnterAnim(R.anim.fade_in)
            .setExitAnim(R.anim.fade_out)
            .setPopEnterAnim(R.anim.fade_in)
            .setPopExitAnim(R.anim.fade_out)
        val navOptions = optionsBuilder.build()
        if (destinationId == R.id.nav_categories) {
            navController.navigate(
                R.id.nav_categories,
                CategoriesFragment.openModeArgs(CategoriesFragment.OPEN_MODE_STANDALONE),
                navOptions
            )
        } else if (destinationId == R.id.nav_setting) {
            navController.navigate(
                R.id.nav_setting,
                settingsSectionArgs(settingsSectionForDestination(navController.currentDestination?.id)),
                navOptions
            )
        } else {
            navController.navigate(destinationId, null, navOptions)
        }
    }

    private fun settingsSectionArgs(section: String?): Bundle? {
        return section?.let {
            Bundle().apply {
                putString(SettingsFragment.ARG_SECTION, it)
            }
        }
    }

    private fun settingsSectionForDestination(destinationId: Int?): String? {
        return when (destinationId) {
            R.id.nav_new_money_moving,
            R.id.nav_new_transfer -> SettingsFragment.SECTION_QUICK_PAYMENT
            R.id.nav_categories -> SettingsFragment.SECTION_CATEGORIES
            R.id.nav_money_moving -> SettingsFragment.SECTION_JOURNAL
            else -> null
        }
    }

    private fun isSectionSettingsDestination(destinationId: Int?): Boolean {
        return settingsSectionForDestination(destinationId) != null
    }

    private inline fun <reified T> getCurrentFragment(): T? {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        val current = navHostFragment?.childFragmentManager?.primaryNavigationFragment
        if (current is T) return current
        val pager = current as? QuickAccessPagerFragment ?: return null
        return pager.childFragmentManager.fragments.firstOrNull { it.isVisible } as? T
    }

    override fun onDestroy() {
        if (::sharedPreferences.isInitialized) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(quickAccessSettingsListener)
        }
        super.onDestroy()
    }
}
