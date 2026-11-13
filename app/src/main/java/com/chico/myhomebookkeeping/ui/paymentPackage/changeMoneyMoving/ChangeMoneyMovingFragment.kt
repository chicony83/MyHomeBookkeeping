package com.chico.myhomebookkeeping.ui.paymentPackage.changeMoneyMoving

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.databinding.FragmentChangeMoneyMovingBinding
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.db.entity.Currencies
import com.chico.myhomebookkeeping.db.entity.Event
import com.chico.myhomebookkeeping.db.entity.PaymentEvent
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.ui.events.EventDropdownSelection
import com.chico.myhomebookkeeping.ui.events.EventEditorDialog
import com.chico.myhomebookkeeping.helpers.Around
import com.chico.myhomebookkeeping.helpers.NavControlHelper
import com.chico.myhomebookkeeping.helpers.UiHelper
import com.chico.myhomebookkeeping.helpers.displayName
import com.chico.myhomebookkeeping.obj.AppLanguage
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.textWathers.NewMoneyMovingAmountTextWatcher
import com.chico.myhomebookkeeping.ui.calc.CalcDialogFragment
import com.chico.myhomebookkeeping.ui.categories.CategoriesFragment
import com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving.QuickPaymentSettings
import com.chico.myhomebookkeeping.utils.hideKeyboard
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.math.abs

class ChangeMoneyMovingFragment : Fragment() {
    private val viewModel: ChangeMoneyMovingViewModel by viewModels()
    private var _binding: FragmentChangeMoneyMovingBinding? = null
    private val binding get() = _binding!!

    private lateinit var control: NavController
    private lateinit var navControlHelper: NavControlHelper
    private val uiHelper = UiHelper()
    private var latestQuickPaymentSettings: QuickPaymentSettings? = null
    private var quickCurrencies: List<Currencies> = emptyList()
    private var quickCashAccounts: List<CashAccount> = emptyList()
    private val amountWholeDigitPickers = mutableListOf<EditPaymentDigitWheelView>()
    private val amountFractionDigitPickers = mutableListOf<EditPaymentDigitWheelView>()
    private var amountWholeDigitsCount = Constants.QUICK_PAYMENT_AMOUNT_DEFAULT_WHOLE_DIGITS
    private var amountFractionDigitsCount = Constants.QUICK_PAYMENT_AMOUNT_DEFAULT_FRACTION_DIGITS
    private var isSyncingAmountPickers = false
    private var keyboardLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private var eventSelection: EventDropdownSelection? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChangeMoneyMovingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.hideKeyboard()
        control = activity?.findNavController(R.id.nav_host_fragment)!!
        navControlHelper = NavControlHelper(control)

        childFragmentManager.setFragmentResultListener(
            CalcDialogFragment.RESULT_REQUEST_KEY,
            viewLifecycleOwner
        ) { _, result ->
            binding.amountEditText.setText(
                result.getString(CalcDialogFragment.RESULT_AMOUNT_KEY).orEmpty()
            )
            syncAmountPickersFromAmountText()
        }

        with(binding) {
            lifecycleScope.launch {
                val dao = dataBase.getDataBase(requireContext()).eventDao()
                val events = dao.getAll()
                val existingIds = dao.getEventIdsForPayment(viewModel.currentPaymentId())
                eventSelection = EventDropdownSelection(
                    requireContext(), eventSelectorButton, events, existingIds, getString(R.string.event_none)
                ) {
                    EventEditorDialog.show(this@ChangeMoneyMovingFragment) { created ->
                        eventSelection?.addEvent(created)
                    }
                }
            }
            selectDateTimeButton.setOnClickListener { launchDatePicker() }
            selectCashAccountButton.setOnClickListener {
                pressSelectButton(R.id.nav_cash_account)
            }
            selectCurrenciesButton.setOnClickListener {
                pressSelectButton(R.id.nav_currencies)
            }
            selectCategoryButton.setOnClickListener {
                pressSelectButton(
                    R.id.nav_categories,
                    CategoriesFragment.openModeArgs(CategoriesFragment.OPEN_MODE_CHANGE_PAYMENT)
                )
            }
            eraseButton.setOnClickListener { amountEditText.setText("") }
            calcButton.setOnClickListener {
                requireView().hideKeyboard()
                CalcDialogFragment.newInstance(
                    amountEditText.text.toString(),
                    CalcDialogFragment.RESULT_REQUEST_KEY
                ).show(childFragmentManager, "calculator")
            }
            submitButton.setOnClickListener { pressSubmitButton() }
            deleteButton.setOnClickListener { pressDeleteButton() }
            decreaseAmountWholeDigitsButton.setOnClickListener { changeAmountWholeDigits(-1) }
            increaseAmountWholeDigitsButton.setOnClickListener { changeAmountWholeDigits(1) }
            amountEditText.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus && isDigitsAmountInput()) keepViewAboveBottomButtons(amountInputContainer)
            }
            description.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) keepViewAboveBottomButtons(description)
            }
            with(dialogSubmitDeleteMoneyMoving) {
                submitDeleteButton.setOnClickListener { deleteEntry() }
                cancelDeleteButton.setOnClickListener {
                    message(getString(R.string.message_deletion_canceled))
                    dialogSubmitDeleteMoneyMovingHolder.visibility = View.GONE
                }
            }
            setupAmountPickers()
            setupKeyboardAwareBottomButtons()
        }

        with(viewModel) {
            dataTime.observe(viewLifecycleOwner) { binding.selectDateTimeButton.text = it }
            selectedCashAccount.observe(viewLifecycleOwner) {
                binding.selectCashAccountButton.text =
                    it.displayName(AppLanguage.getSelectedTag(requireContext()))
                rebuildQuickCashAccountRow()
            }
            selectedCurrency.observe(viewLifecycleOwner) {
                binding.selectCurrenciesButton.text = it.currencyName
                rebuildQuickCurrencyRow()
            }
            selectedCategory.observe(viewLifecycleOwner) {
                lifecycleScope.launch {
                    binding.selectCategoryButton.text = getSelectedCategoryDisplayName(it)
                }
            }
            amountMoney.observe(viewLifecycleOwner) {
                binding.amountEditText.setText(it.orEmpty())
                syncAmountPickersFromAmountText()
            }
            descriptionText.observe(viewLifecycleOwner) { binding.description.setText(it) }
            quickPaymentSettings.observe(viewLifecycleOwner) { applyQuickPaymentSettings(it) }

            getSPForChangeMoneyMovingLine()
            getPaymentForChange()
        }

        binding.amountEditText.addTextChangedListener(
            NewMoneyMovingAmountTextWatcher(binding.eraseButton)
        )
    }

    private fun applyQuickPaymentSettings(settings: QuickPaymentSettings) {
        latestQuickPaymentSettings = settings
        val useScrollInput =
            settings.amountInputMode == Constants.QUICK_PAYMENT_AMOUNT_INPUT_SCROLL
        configureAmountPickers(settings)
        binding.amountInputContainer.visibility = if (useScrollInput) View.GONE else View.VISIBLE
        binding.amountScrollContainer.visibility = if (useScrollInput) View.VISIBLE else View.GONE
        binding.calcButton.visibility = if (settings.isCalculatorButtonVisible) View.VISIBLE else View.GONE
        binding.selectCurrenciesButton.visibility =
            if (settings.isCurrencyScrollEnabled) View.GONE else View.VISIBLE
        binding.currencyQuickSelectScroll.visibility =
            if (settings.isCurrencyScrollEnabled) View.VISIBLE else View.GONE
        binding.selectCashAccountButton.visibility =
            if (settings.isCashAccountScrollEnabled) View.GONE else View.VISIBLE
        binding.cashAccountQuickSelectScroll.visibility =
            if (settings.isCashAccountScrollEnabled) View.VISIBLE else View.GONE
        if (useScrollInput) syncAmountPickersFromAmountText()

        lifecycleScope.launch {
            if (quickCurrencies.isEmpty()) quickCurrencies = viewModel.getAllCurrencies()
            if (quickCashAccounts.isEmpty()) quickCashAccounts = viewModel.getAllCashAccounts()
            rebuildQuickCurrencyRow()
            rebuildQuickCashAccountRow()
        }
    }

    private fun rebuildQuickCurrencyRow() {
        if (latestQuickPaymentSettings?.isCurrencyScrollEnabled != true || _binding == null) return
        binding.currencyQuickSelectRow.removeAllViews()
        quickCurrencies.forEach { currency ->
            binding.currencyQuickSelectRow.addView(
                createQuickSelectButton(
                    currency.iso4217?.takeIf { it.isNotBlank() }
                        ?: currency.currencyNameShort
                        ?: currency.currencyName,
                    currency.currencyId == viewModel.selectedCurrency.value?.currencyId
                ) { viewModel.selectCurrency(currency) }
            )
        }
        binding.currencyQuickSelectRow.addView(
            createQuickSelectButton(getString(R.string.text_on_button_more), false) {
                pressSelectButton(R.id.nav_currencies)
            }
        )
    }

    private fun rebuildQuickCashAccountRow() {
        if (latestQuickPaymentSettings?.isCashAccountScrollEnabled != true || _binding == null) return
        binding.cashAccountQuickSelectRow.removeAllViews()
        quickCashAccounts.forEach { account ->
            val name = account.displayName(AppLanguage.getSelectedTag(requireContext()))
            binding.cashAccountQuickSelectRow.addView(
                createQuickSelectButton(
                    account.bankAccountNumber.takeIf { it.isNotBlank() }
                        ?.let { "$name *${it.takeLast(4)}" }
                        ?: name,
                    account.cashAccountId == viewModel.selectedCashAccount.value?.cashAccountId
                ) { viewModel.selectCashAccount(account) }
            )
        }
        binding.cashAccountQuickSelectRow.addView(
            createQuickSelectButton(getString(R.string.text_on_button_more), false) {
                pressSelectButton(R.id.nav_cash_account)
            }
        )
    }

    private fun createQuickSelectButton(
        text: String,
        isSelected: Boolean,
        onClick: () -> Unit
    ): Button = Button(requireContext()).apply {
        this.text = text
        isAllCaps = false
        maxLines = 1
        gravity = Gravity.CENTER
        minHeight = resources.getDimensionPixelSize(R.dimen.quick_select_button_height)
        setPadding(
            resources.getDimensionPixelSize(R.dimen.margin_normal), 0,
            resources.getDimensionPixelSize(R.dimen.margin_normal), 0
        )
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            resources.getDimensionPixelSize(R.dimen.quick_select_button_height)
        ).apply { marginEnd = resources.getDimensionPixelSize(R.dimen.margin_half_normal) }
        if (isSelected) {
            setBackgroundResource(R.drawable.button_primary_background)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.buttonPrimaryText))
        } else {
            setBackgroundResource(R.drawable.button_neutral_background)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.buttonNeutralText))
        }
        setOnClickListener { onClick() }
    }

    private fun setupAmountPickers() = rebuildAmountDigitPickers()

    private fun createAmountDigitPicker(
        onValueChanged: (oldValue: Int, newValue: Int) -> Unit
    ) = EditPaymentDigitWheelView(
        requireContext(),
        resources.getDimension(R.dimen.H2),
        resources.getDimension(R.dimen.H3)
    ).apply {
        layoutParams = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.amount_digit_picker_width),
            LinearLayout.LayoutParams.MATCH_PARENT
        ).apply { marginEnd = resources.getDimensionPixelSize(R.dimen.margin_half_normal) }
        onHorizontalTouchEvent = { binding.amountScrollContainer.onTouchEvent(it) }
        onDoubleTap = { showAmountInputDialog() }
        onSingleTap = {
            val oldValue = value
            value = (value + 1) % 10
            if (oldValue == value) onValueChanged(oldValue, value)
        }
        onValueChangedByScroll = { oldValue, newValue ->
            if (!isSyncingAmountPickers) onValueChanged(oldValue, newValue)
        }
    }

    private fun showAmountInputDialog() {
        val amountInput = EditText(requireContext()).apply {
            setText(binding.amountEditText.text.toString())
            setSelectAllOnFocus(true)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
            setPadding(
                resources.getDimensionPixelSize(R.dimen.margin_double),
                resources.getDimensionPixelSize(R.dimen.margin_normal),
                resources.getDimensionPixelSize(R.dimen.margin_double),
                resources.getDimensionPixelSize(R.dimen.margin_normal)
            )
        }
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.description_amount)
            .setView(amountInput)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                binding.amountEditText.setText(amountInput.text.toString())
                syncAmountPickersFromAmountText()
            }
            .setNegativeButton(R.string.text_on_button_cancel, null)
            .create()
        dialog.setOnShowListener {
            amountInput.requestFocus()
            dialog.window?.setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            )
            ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
                ?.showSoftInput(amountInput, InputMethodManager.SHOW_IMPLICIT)
        }
        dialog.show()
    }

    private fun rebuildAmountDigitPickers() {
        if (_binding == null) return
        binding.amountWholeDigitsRow.removeAllViews()
        amountWholeDigitPickers.clear()
        repeat(amountWholeDigitsCount) { index ->
            val picker = createAmountDigitPicker { oldValue, newValue ->
                applyAmountDigitCarry(amountWholeDigitPickers, index, oldValue, newValue, null)
                updateAmountFromPickers()
            }
            amountWholeDigitPickers += picker
            binding.amountWholeDigitsRow.addView(picker)
        }
        binding.amountFractionDigitsRow.removeAllViews()
        amountFractionDigitPickers.clear()
        repeat(amountFractionDigitsCount) { index ->
            val picker = createAmountDigitPicker { oldValue, newValue ->
                applyAmountDigitCarry(
                    amountFractionDigitPickers, index, oldValue, newValue,
                    amountWholeDigitPickers.lastOrNull()
                )
                updateAmountFromPickers()
            }
            amountFractionDigitPickers += picker
            binding.amountFractionDigitsRow.addView(picker)
        }
        binding.amountFractionGroup.visibility =
            if (amountFractionDigitsCount > 0) View.VISIBLE else View.GONE
        binding.amountDecimalSeparator.visibility = binding.amountFractionGroup.visibility
        syncAmountPickersFromAmountText()
    }

    private fun applyAmountDigitCarry(
        pickers: List<EditPaymentDigitWheelView>,
        index: Int,
        oldValue: Int,
        newValue: Int,
        carryTargetBeforeFirst: EditPaymentDigitWheelView?
    ) {
        val delta = when {
            oldValue == 9 && newValue == 0 -> 1
            oldValue == 0 && newValue == 9 -> -1
            else -> return
        }
        val target = pickers.getOrNull(index - 1) ?: carryTargetBeforeFirst ?: return
        target.value = if (delta > 0) (target.value + 1) % 10
        else if (target.value == 0) 9 else target.value - 1
    }

    private fun configureAmountPickers(settings: QuickPaymentSettings) {
        val whole = settings.amountWholeDigits.coerceIn(1, 9)
        val fraction = settings.amountFractionDigits.coerceIn(0, 4)
        if (whole != amountWholeDigitsCount || fraction != amountFractionDigitsCount ||
            amountWholeDigitPickers.isEmpty()
        ) {
            amountWholeDigitsCount = whole
            amountFractionDigitsCount = fraction
            rebuildAmountDigitPickers()
        } else syncAmountPickersFromAmountText()
    }

    private fun changeAmountWholeDigits(delta: Int) {
        amountWholeDigitsCount = (amountWholeDigitsCount + delta).coerceIn(1, 9)
        rebuildAmountDigitPickers()
    }

    private fun syncAmountPickersFromAmountText() {
        if (_binding == null) return
        val parts = binding.amountEditText.text.toString().replace(',', '.').split(".", limit = 2)
        val whole = parts.getOrNull(0).orEmpty().filter(Char::isDigit)
            .takeLast(amountWholeDigitsCount).padStart(amountWholeDigitsCount, '0')
        val fraction = parts.getOrNull(1).orEmpty().filter(Char::isDigit)
            .padEnd(amountFractionDigitsCount, '0').take(amountFractionDigitsCount)
        isSyncingAmountPickers = true
        amountWholeDigitPickers.forEachIndexed { index, picker ->
            picker.value = whole.getOrNull(index)?.digitToIntOrNull() ?: 0
        }
        amountFractionDigitPickers.forEachIndexed { index, picker ->
            picker.value = fraction.getOrNull(index)?.digitToIntOrNull() ?: 0
        }
        isSyncingAmountPickers = false
    }

    private fun updateAmountFromPickers() {
        val whole = amountWholeDigitPickers.joinToString("") { it.value.toString() }.trimStart('0')
        val fraction = amountFractionDigitPickers.joinToString("") { it.value.toString() }
        val amount = when {
            whole.isBlank() && fraction.all { it == '0' } -> ""
            amountFractionDigitsCount == 0 -> whole.ifBlank { "0" }
            else -> "${whole.ifBlank { "0" }}.$fraction"
        }
        if (binding.amountEditText.text.toString() != amount) binding.amountEditText.setText(amount)
    }

    private fun launchDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.description_select_date)
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()
        picker.addOnPositiveButtonClickListener {
            viewModel.setDate(it)
            launchTimePicker()
        }
        picker.show(parentFragmentManager, "datePicker")
    }

    private fun launchTimePicker() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setTitleText(R.string.description_select_time)
            .build()
        picker.addOnPositiveButtonClickListener {
            viewModel.setTime(picker.hour, picker.minute)
            viewModel.setDateTimeOnButton()
        }
        picker.show(childFragmentManager, "timePicker")
    }

    private fun pressSubmitButton() {
        if (!uiHelper.isEntered(binding.amountEditText.text)) {
            binding.amountInputContainer.setBackgroundResource(R.drawable.input_field_error_background)
            message(getString(R.string.message_enter_amount))
            return
        }
        runBlocking {
            val amount = Around.double(binding.amountEditText.text.toString())
            val description = binding.description.text.toString()
            viewModel.saveDataToSp(amount, description)
            if (viewModel.changeMoneyMovementInDB(amount, description) > 0) {
                val dao = dataBase.getDataBase(requireContext()).eventDao()
                val paymentId = viewModel.currentPaymentId()
                val selection = eventSelection
                val eventIds = selection?.selectedIds.orEmpty().toList()
                dao.removePaymentLinks(paymentId)
                if (eventIds.isNotEmpty()) dao.addPaymentEvents(eventIds.map { PaymentEvent(paymentId, it) })
                view?.hideKeyboard()
                message(getString(R.string.message_entry_changed))
                control.navigate(R.id.nav_money_moving)
            }
        }
    }

    private fun deleteEntry() {
        runBlocking {
            val result = async { viewModel.deleteLine() }
            if (result.await() > 0) {
                message(getString(R.string.message_entry_deleted))
                control.navigate(R.id.nav_money_moving)
            }
        }
    }

    private fun pressSelectButton(fragment: Int, args: Bundle? = null) {
        val amount = binding.amountEditText.text.toString().takeIf { it.isNotBlank() }
            ?.let { Around.double(it) } ?: 0.0
        viewModel.saveDataToSp(amount, binding.description.text.toString())
        navControlHelper.toSelectedFragment(fragment, args)
    }

    private fun setupKeyboardAwareBottomButtons() {
        val scrollPaddingBottom = binding.changeMoneyMovingScrollView.paddingBottom
        val visibleFrame = Rect()
        val buttonsLocation = IntArray(2)
        keyboardLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
            if (_binding == null) return@OnGlobalLayoutListener
            binding.root.getWindowVisibleDisplayFrame(visibleFrame)
            binding.bottomButtons.getLocationOnScreen(buttonsLocation)
            val keyboardOffset = (binding.root.rootView.height - visibleFrame.bottom).coerceAtLeast(0)
            val keyboardVisible = keyboardOffset > binding.root.rootView.height * 0.15
            val buttonsBottom = buttonsLocation[1] + binding.bottomButtons.height -
                binding.bottomButtons.translationY
            val overlap = (buttonsBottom - visibleFrame.bottom).coerceAtLeast(0f)
            binding.bottomButtons.translationY = if (keyboardVisible) -overlap else 0f
            binding.changeMoneyMovingScrollView.setPadding(
                binding.changeMoneyMovingScrollView.paddingLeft,
                binding.changeMoneyMovingScrollView.paddingTop,
                binding.changeMoneyMovingScrollView.paddingRight,
                scrollPaddingBottom + overlap.toInt()
            )
            if (keyboardVisible) {
                when {
                    binding.amountEditText.hasFocus() -> keepViewAboveBottomButtons(binding.amountInputContainer)
                    binding.description.hasFocus() -> keepViewAboveBottomButtons(binding.description)
                }
            }
        }
        binding.root.viewTreeObserver.addOnGlobalLayoutListener(keyboardLayoutListener)
    }

    private fun keepViewAboveBottomButtons(view: View) {
        binding.changeMoneyMovingScrollView.post {
            if (_binding == null) return@post
            val viewLocation = IntArray(2)
            val buttonsLocation = IntArray(2)
            view.getLocationOnScreen(viewLocation)
            binding.bottomButtons.getLocationOnScreen(buttonsLocation)
            val viewBottom = viewLocation[1] + view.height +
                resources.getDimensionPixelSize(R.dimen.margin_normal)
            if (viewBottom > buttonsLocation[1]) {
                binding.changeMoneyMovingScrollView.smoothScrollBy(
                    0, viewBottom - buttonsLocation[1]
                )
            }
        }
    }

    private fun isDigitsAmountInput() = latestQuickPaymentSettings?.amountInputMode !=
        Constants.QUICK_PAYMENT_AMOUNT_INPUT_SCROLL

    private fun pressDeleteButton() {
        binding.dialogSubmitDeleteMoneyMovingHolder.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        keyboardLayoutListener?.let {
            binding.root.viewTreeObserver.removeOnGlobalLayoutListener(it)
        }
        keyboardLayoutListener = null
        _binding = null
        super.onDestroyView()
    }

    private fun message(text: String) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }
}

private class EditPaymentDigitWheelView(
    context: Context,
    private val selectedTextSizePx: Float,
    private val sideTextSizePx: Float
) : View(context) {
    var value: Int = 0
        set(newValue) {
            field = ((newValue % 10) + 10) % 10
            invalidate()
        }
    var onValueChangedByScroll: ((Int, Int) -> Unit)? = null
    var onSingleTap: (() -> Unit)? = null
    var onDoubleTap: (() -> Unit)? = null
    var onHorizontalTouchEvent: ((MotionEvent) -> Unit)? = null

    private val selectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE8F5F4.toInt()
        textAlign = Paint.Align.CENTER
        textSize = selectedTextSizePx
    }
    private val sidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF889697.toInt()
        textAlign = Paint.Align.CENTER
        textSize = sideTextSizePx
    }
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onSingleTap?.invoke()
            return true
        }
        override fun onDoubleTap(e: MotionEvent): Boolean {
            onDoubleTap?.invoke()
            return true
        }
    })
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var startX = 0f
    private var startY = 0f
    private var lastY = 0f
    private var accumulatedY = 0f
    private var isHorizontalDrag = false
    private var isVerticalDrag = false
    private var settleAnimator: ValueAnimator? = null

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val centerY = height / 2f
        for (offset in -2..2) {
            val paint = if (offset == 0) selectedPaint else sidePaint
            val y = centerY + accumulatedY + offset * digitStep()
            val baseline = y - (paint.descent() + paint.ascent()) / 2f
            canvas.drawText(digitAt(offset).toString(), centerX, baseline, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                settleAnimator?.cancel()
                startX = event.x
                startY = event.y
                lastY = event.y
                accumulatedY = 0f
                isHorizontalDrag = false
                isVerticalDrag = false
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - startX
                val dy = event.y - startY
                if (!isHorizontalDrag && !isVerticalDrag) {
                    isHorizontalDrag = abs(dx) > touchSlop && abs(dx) > abs(dy)
                    isVerticalDrag = abs(dy) > touchSlop && abs(dy) > abs(dx)
                    if (isHorizontalDrag) {
                        accumulatedY = 0f
                        invalidate()
                        parent?.requestDisallowInterceptTouchEvent(false)
                        onHorizontalTouchEvent?.invoke(MotionEvent.obtain(event).apply {
                            action = MotionEvent.ACTION_DOWN
                        })
                    }
                }
                if (isHorizontalDrag) {
                    onHorizontalTouchEvent?.invoke(event)
                    return true
                }
                if (isVerticalDrag) {
                    accumulatedY += event.y - lastY
                    while (abs(accumulatedY) >= digitStep()) {
                        if (accumulatedY < 0f) {
                            changeBy(1)
                            accumulatedY += digitStep()
                        } else {
                            changeBy(-1)
                            accumulatedY -= digitStep()
                        }
                    }
                    invalidate()
                }
                lastY = event.y
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isHorizontalDrag) onHorizontalTouchEvent?.invoke(event)
                if (isVerticalDrag) settleOffsetToCenter()
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }

    private fun changeBy(delta: Int) {
        val oldValue = value
        value += delta
        if (oldValue != value) onValueChangedByScroll?.invoke(oldValue, value)
    }

    private fun settleOffsetToCenter() {
        settleAnimator?.cancel()
        settleAnimator = ValueAnimator.ofFloat(accumulatedY, 0f).apply {
            duration = 120L
            addUpdateListener {
                accumulatedY = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun digitStep() = (height / 3.4f).coerceAtLeast(1f)
    private fun digitAt(offset: Int) = ((value + offset) % 10 + 10) % 10
}
