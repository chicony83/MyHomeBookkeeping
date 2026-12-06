package com.chico.myhomebookkeeping

import android.content.Context
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.VelocityTracker
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.SeekBar
import kotlin.math.abs

class MainContentSwipeFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: android.util.AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var onSwipeStarted: ((direction: Int) -> Boolean)? = null
    var minimumSwipeVelocityDpPerSecond: Float = 1000f

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop * 2
    private var startX = 0f
    private var startY = 0f
    private var transitionStartX = 0f
    private var trackingSwipe = false
    private var swipeTriggered = false
    private var activeSwipeDirection = 0
    private var outgoingSnapshot: ImageView? = null
    private var incomingPage: View? = null
    private var finishingTransition = false
    private var velocityTracker: VelocityTracker? = null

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
                swipeTriggered = false
                velocityTracker?.recycle()
                velocityTracker = null
                if (finishingTransition) return true
                velocityTracker = VelocityTracker.obtain().also { it.addMovement(event) }
            }
            MotionEvent.ACTION_MOVE -> {
                velocityTracker?.addMovement(event)
                val dx = event.x - startX
                val dy = event.y - startY
                if (abs(dx) > touchSlop && abs(dx) > abs(dy) && hasReachedSwipeVelocity(dx)) {
                    val direction = if (dx > 0) -1 else 1
                    if (!childCanScrollHorizontallyAt(startX, startY, direction)) {
                        trackingSwipe = true
                        parent?.requestDisallowInterceptTouchEvent(true)
                        if (!swipeTriggered) {
                            swipeTriggered = true
                            val direction = if (dx < 0) 1 else -1
                            beginInteractiveTransition(direction, event.x)
                        }
                        return true
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                trackingSwipe = false
                recycleVelocityTracker()
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                if (trackingSwipe && outgoingSnapshot != null) {
                    updateInteractiveTransition(event.x - transitionStartX)
                }
                return trackingSwipe || finishingTransition
            }
            MotionEvent.ACTION_UP -> {
                if (outgoingSnapshot != null && !finishingTransition) finishInteractiveTransition()
                trackingSwipe = false
                swipeTriggered = false
                recycleVelocityTracker()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (outgoingSnapshot != null && !finishingTransition) finishInteractiveTransition()
                trackingSwipe = false
                swipeTriggered = false
                recycleVelocityTracker()
                return true
            }
            else -> return trackingSwipe || finishingTransition
        }
    }

    private fun beginInteractiveTransition(direction: Int, recognitionX: Float) {
        val page = getChildAt(0) ?: return
        if (page.width <= 0 || page.height <= 0) return

        val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
        page.draw(Canvas(bitmap))
        val snapshot = ImageView(context).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_XY
            isClickable = false
            isFocusable = false
        }
        addView(snapshot, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        if (onSwipeStarted?.invoke(direction) != true) {
            removeView(snapshot)
            bitmap.recycle()
            return
        }

        activeSwipeDirection = direction
        transitionStartX = recognitionX
        outgoingSnapshot = snapshot
        incomingPage = page
        updateInteractiveTransition(0f)
    }

    private fun updateInteractiveTransition(dx: Float) {
        val width = width.toFloat().coerceAtLeast(1f)
        val progress = (-activeSwipeDirection * dx).coerceIn(0f, width)
        outgoingSnapshot?.translationX = -activeSwipeDirection * progress
        incomingPage?.translationX = activeSwipeDirection * (width - progress)
    }

    private fun finishInteractiveTransition() {
        val snapshot = outgoingSnapshot ?: return
        val page = incomingPage ?: return
        val width = width.toFloat().coerceAtLeast(1f)
        val fromSnapshotX = snapshot.translationX
        val fromPageX = page.translationX
        val duration = (((width - abs(fromSnapshotX)) / width) * SWIPE_SETTLE_DURATION_MS)
            .toLong()
            .coerceAtLeast(MIN_SWIPE_SETTLE_DURATION_MS)
        finishingTransition = true

        ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duration
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { animator ->
                val fraction = animator.animatedValue as Float
                snapshot.translationX = fromSnapshotX + (-activeSwipeDirection * width - fromSnapshotX) * fraction
                page.translationX = fromPageX * (1f - fraction)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    clearInteractiveTransition(snapshot, page)
                }
            })
            start()
        }
    }

    private fun clearInteractiveTransition(snapshot: ImageView, page: View) {
        removeView(snapshot)
        val bitmap = (snapshot.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
        snapshot.setImageDrawable(null)
        bitmap?.recycle()
        page.translationX = 0f
        outgoingSnapshot = null
        incomingPage = null
        activeSwipeDirection = 0
        transitionStartX = 0f
        finishingTransition = false
    }

    private fun hasReachedSwipeVelocity(dx: Float): Boolean {
        val tracker = velocityTracker ?: return false
        tracker.computeCurrentVelocity(1000)
        val direction = if (dx < 0f) -1f else 1f
        val directionalVelocity = tracker.xVelocity * direction
        val minimumVelocity = minimumSwipeVelocityDpPerSecond * resources.displayMetrics.density
        return directionalVelocity >= minimumVelocity
    }

    private fun recycleVelocityTracker() {
        velocityTracker?.recycle()
        velocityTracker = null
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
            if (child is SeekBar) return true
            val nested = child as? ViewGroup
            if (nested != null && canScrollWithin(nested, childX, childY, direction)) return true
        }
        return false
    }
}

private const val SWIPE_SETTLE_DURATION_MS = 220L
private const val MIN_SWIPE_SETTLE_DURATION_MS = 80L
