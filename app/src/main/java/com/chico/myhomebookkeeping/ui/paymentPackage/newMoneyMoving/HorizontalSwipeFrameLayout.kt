package com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView

class HorizontalSwipeFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var onSwipeLeft: (() -> Unit)? = null
    var onSwipeRight: (() -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var interceptedSwipe = false

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                interceptedSwipe = false
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - downX
                val dy = event.y - downY
                if (kotlin.math.abs(dx) > touchSlop * 2 && kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                    val direction = if (dx > 0) -1 else 1
                    if (childCanScrollHorizontallyAt(downX, downY, direction)) {
                        interceptedSwipe = false
                        return false
                    }
                    interceptedSwipe = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> interceptedSwipe = false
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
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                interceptedSwipe = false
                return true
            }
            else -> return interceptedSwipe
        }
    }

    private fun childCanScrollHorizontallyAt(x: Float, y: Float, direction: Int): Boolean {
        return canScrollWithin(this, x, y, direction)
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
