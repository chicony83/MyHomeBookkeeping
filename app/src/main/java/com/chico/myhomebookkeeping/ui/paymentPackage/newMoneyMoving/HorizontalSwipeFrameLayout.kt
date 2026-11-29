package com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.VelocityTracker
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import com.chico.myhomebookkeeping.R
import kotlin.math.abs
import kotlin.math.max

class HorizontalSwipeFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var onSwipeLeft: (() -> Unit)? = null
    var onSwipeRight: (() -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val longSwipeDistance get() = max(width * 0.25f, touchSlop * 4f)
    private val fastSwipeVelocity = max(1000f * resources.displayMetrics.density,
        ViewConfiguration.get(context).scaledMinimumFlingVelocity * 4f)
    private var downX = 0f
    private var downY = 0f
    private var interceptedSwipe = false
    private var startedInQuickSelect = false
    private var velocityTracker: VelocityTracker? = null

    override fun requestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
        if (disallowIntercept && startedInQuickSelect) return
        super.requestDisallowInterceptTouchEvent(disallowIntercept)
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                interceptedSwipe = false
                startedInQuickSelect = isQuickSelectAt(downX, downY)
                velocityTracker?.recycle()
                velocityTracker = VelocityTracker.obtain().apply { addMovement(event) }
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                velocityTracker?.addMovement(event)
                val dx = event.x - downX
                val dy = event.y - downY
                val isHorizontalDrag = abs(dx) > touchSlop * 2 && abs(dx) > abs(dy)
                if (isHorizontalDrag) {
                    val direction = if (dx > 0) -1 else 1
                    val childCanScroll = childCanScrollHorizontallyAt(downX, downY, direction)
                    val isDecisiveQuickSelectSwipe = startedInQuickSelect &&
                        (abs(dx) >= longSwipeDistance || isFastSwipe())
                    if (childCanScroll && !isDecisiveQuickSelectSwipe) {
                        interceptedSwipe = false
                        return false
                    }
                    interceptedSwipe = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                interceptedSwipe = false
                startedInQuickSelect = false
                velocityTracker?.recycle()
                velocityTracker = null
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_UP -> {
                if (interceptedSwipe) {
                    val dx = event.x - downX
                    if (dx < 0) onSwipeLeft?.invoke() else if (dx > 0) onSwipeRight?.invoke()
                }
                interceptedSwipe = false
                resetGestureTracking()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                interceptedSwipe = false
                resetGestureTracking()
                return true
            }
            else -> return interceptedSwipe
        }
    }

    private fun childCanScrollHorizontallyAt(x: Float, y: Float, direction: Int): Boolean {
        return canScrollWithin(this, x, y, direction)
    }

    private fun isFastSwipe(): Boolean {
        velocityTracker?.let { tracker ->
            tracker.computeCurrentVelocity(1000)
            return abs(tracker.xVelocity) >= fastSwipeVelocity
        }
        return false
    }

    private fun isQuickSelectAt(x: Float, y: Float): Boolean {
        return findQuickSelectWithin(this, x, y)
    }

    private fun resetGestureTracking() {
        startedInQuickSelect = false
        velocityTracker?.recycle()
        velocityTracker = null
    }

    private fun findQuickSelectWithin(parent: ViewGroup, x: Float, y: Float): Boolean {
        for (index in parent.childCount - 1 downTo 0) {
            val child = parent.getChildAt(index)
            if (child.visibility != View.VISIBLE) continue

            val childX = x + parent.scrollX - child.left - child.translationX
            val childY = y + parent.scrollY - child.top - child.translationY
            if (childX < 0f || childX >= child.width || childY < 0f || childY >= child.height) continue

            if (child.id == R.id.currencyQuickSelectScroll ||
                child.id == R.id.cashAccountQuickSelectScroll ||
                child.id == R.id.transferCurrencyQuickSelectScroll ||
                child.id == R.id.transferCashAccountQuickSelectScroll
            ) return true

            val nested = child as? ViewGroup
            if (nested != null && findQuickSelectWithin(nested, childX, childY)) return true
        }
        return false
    }

    private fun canScrollWithin(parent: ViewGroup, x: Float, y: Float, direction: Int): Boolean {
        for (index in parent.childCount - 1 downTo 0) {
            val child = parent.getChildAt(index)
            if (child.visibility != View.VISIBLE) {
                continue
            }

            val childX = x + parent.scrollX - child.left - child.translationX
            val childY = y + parent.scrollY - child.top - child.translationY
            if (childX < 0f || childX >= child.width || childY < 0f || childY >= child.height) {
                continue
            }

            if (child is HorizontalScrollView && child.canScrollHorizontally(direction)) return true
            val nested = child as? ViewGroup
            if (nested != null && canScrollWithin(nested, childX, childY, direction)) return true
        }
        return false
    }
}
