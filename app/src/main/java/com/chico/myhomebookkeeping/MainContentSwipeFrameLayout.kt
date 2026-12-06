package com.chico.myhomebookkeeping

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import kotlin.math.abs

class MainContentSwipeFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: android.util.AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var onSwipeLeft: (() -> Unit)? = null
    var onSwipeRight: (() -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop * 2
    private var startX = 0f
    private var startY = 0f
    private var trackingSwipe = false

    override fun requestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
        // Keep horizontal page swipes available while allowing child scroll views to handle
        // gestures whenever they can still scroll in that direction.
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
                trackingSwipe = false
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - startX
                val dy = event.y - startY
                if (abs(dx) > touchSlop && abs(dx) > abs(dy)) {
                    val direction = if (dx > 0) -1 else 1
                    if (!childCanScrollHorizontallyAt(startX, startY, direction)) {
                        trackingSwipe = true
                        parent?.requestDisallowInterceptTouchEvent(true)
                        return true
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> trackingSwipe = false
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_UP -> {
                if (trackingSwipe) {
                    val dx = event.x - startX
                    if (dx < -touchSlop) onSwipeLeft?.invoke()
                    else if (dx > touchSlop) onSwipeRight?.invoke()
                }
                trackingSwipe = false
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                trackingSwipe = false
                return true
            }
            else -> return trackingSwipe
        }
    }

    private fun childCanScrollHorizontallyAt(x: Float, y: Float, direction: Int): Boolean =
        canScrollWithin(this, x, y, direction)

    private fun canScrollWithin(parent: ViewGroup, x: Float, y: Float, direction: Int): Boolean {
        for (index in parent.childCount - 1 downTo 0) {
            val child = parent.getChildAt(index)
            if (child.visibility != View.VISIBLE) continue
            val childX = x + parent.scrollX - child.left - child.translationX
            val childY = y + parent.scrollY - child.top - child.translationY
            if (childX < 0f || childX >= child.width || childY < 0f || childY >= child.height) continue
            if (child is HorizontalScrollView && child.canScrollHorizontally(direction)) return true
            val nested = child as? ViewGroup
            if (nested != null && canScrollWithin(nested, childX, childY, direction)) return true
        }
        return false
    }
}
