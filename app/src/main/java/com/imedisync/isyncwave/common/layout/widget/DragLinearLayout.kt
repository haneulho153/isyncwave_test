package com.imedisync.isyncwave.common.layout.widget

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.animation.ValueAnimator.AnimatorUpdateListener
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.util.AttributeSet
import android.util.Log
import android.util.SparseArray
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewTreeObserver
import android.widget.ScrollView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.MotionEventCompat
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.widget.DragLinearLayout

class DragLinearLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private var nominalDistanceScaled = 0f

    interface OnViewSwapListener {
        /**
         * Invoked right before the two items are swapped due to a drag event.
         * After the swap, the firstView will be in the secondPosition, and vice versa.
         *
         *
         * No guarantee is made as to which of the two has a lesser/greater position.
         */
        fun onSwap(firstView: View?, firstPosition: Int, secondView: View?, secondPosition: Int)
    }

    private var swapListener: OnViewSwapListener? = null

    /**
     * Mapping from child index to drag-related info container.
     * Presence of mapping implies the child can be dragged, and is considered for swaps with the
     * currently dragged item.
     */
    private var draggableChildren: SparseArray<DraggableChild>? = null

    private inner class DraggableChild {
        /**
         * If non-null, a reference to an on-going position animation.
         */
        var swapAnimation: ValueAnimator? = null
        fun endExistingAnimation() {
            swapAnimation?.end()
        }

        fun cancelExistingAnimation() {
            swapAnimation?.cancel()
        }
    }

    /**
     * Holds state information about the currently dragged item.
     *
     *
     * Rough lifecycle:
     *  * #startDetectingOnPossibleDrag - #detecting == true
     *  *      if drag is recognised, #onDragStart - #dragging == true
     *  *      if drag ends, #onDragStop - #dragging == false, #settling == true
     *  * if gesture ends without drag, or settling finishes, #stopDetecting - #detecting == false
     */
    private inner class DragItem {
        var view: View? = null
        private var startVisibility = 0
        var viewDrawable: BitmapDrawable? = null
        var position = 0
        var startTop = 0
        var height = 0
        var totalDragOffset = 0
        var targetTopOffset = 0
        var settleAnimation: ValueAnimator? = null
        var detecting = false
        var dragging = false
        fun startDetectingOnPossibleDrag(view: View, position: Int) {
            this.view = view
            startVisibility = view.visibility
            viewDrawable = getDragDrawable(view)
            this.position = position
            startTop = view.top
            height = view.height
            totalDragOffset = 0
            targetTopOffset = 0
            settleAnimation = null
            detecting = true
        }

        fun onDragStart() {
            view!!.visibility = View.INVISIBLE
            dragging = true
        }

        fun setTotalOffset(offset: Int) {
            totalDragOffset = offset
            updateTargetTop()
        }

        fun updateTargetTop() {
            targetTopOffset = startTop - view!!.top + totalDragOffset
        }

        fun onDragStop() {
            dragging = false
        }

        fun settling(): Boolean {
            return null != settleAnimation
        }

        fun stopDetecting() {
            detecting = false
            if (null != view) view!!.visibility = startVisibility
            view = null
            startVisibility = -1
            viewDrawable = null
            position = -1
            startTop = -1
            height = -1
            totalDragOffset = 0
            targetTopOffset = 0
            if (null != settleAnimation) settleAnimation!!.end()
            settleAnimation = null
        }

        init {
            stopDetecting()
        }
    }

    private val draggedItem: DragItem
    private val slop: Int
    private var downY = -1
    private var activePointerId = INVALID_POINTER_ID
    /**
     * The shadow to be drawn above the [.draggedItem].
     */
    //    private final Drawable dragTopShadowDrawable;
    //    /**
    //     * The shadow to be drawn below the {@link #draggedItem}.
    //     */
    //    private final Drawable dragBottomShadowDrawable;
    //    private final int dragShadowHeight;
    /**
     * See [.setContainerScrollView].
     */
    private var containerScrollView: ScrollView? = null

    /**
     * Sets the height from upper / lower edge at which a container [android.widget.ScrollView],
     * if one is registered via [.setContainerScrollView],
     * is scrolled.
     */
    var scrollSensitiveHeight = 0

    //    @Override
    //    public void setOrientation(int orientation) {
    //        // enforce VERTICAL orientation; remove if HORIZONTAL support is ever added
    //        if (LinearLayout.HORIZONTAL == orientation) {
    //            throw new IllegalArgumentException("DragLinearLayout must be VERTICAL.");
    //        }
    //        super.setOrientation(orientation);
    //    }
    fun addDragView(child: View, dragHandle: View) {
        addView(child)
        setViewDraggable(child, dragHandle)
    }

    /**
     * Calls [.addView] followed by
     * [.setViewDraggable] and correctly updates the
     * drag-ability state of all existing views.
     */
    fun addDragView(child: View, dragHandle: View, index: Int) {
        addView(child, index)

        // update drag-able children mappings
        val numMappings = draggableChildren!!.size()
        for (i in numMappings - 1 downTo 0) {
            val key = draggableChildren!!.keyAt(i)
            if (key >= index) {
                draggableChildren!!.put(key + 1, draggableChildren!![key])
            }
        }
        setViewDraggable(child, dragHandle)
    }

    /**
     * Makes the child a candidate for dragging. Must be an existing child of this layout.
     */
    fun setViewDraggable(child: View, dragHandle: View) {
        if (this === child.parent) {
            dragHandle.setOnTouchListener(DragHandleOnTouchListener(child))
            draggableChildren!!.put(indexOfChild(child), DraggableChild())
        } else {
            Log.e(LOG_TAG, "$child is not a child, cannot make draggable.")
        }
    }

    /**
     * Calls [.removeView] and correctly updates the drag-ability state of
     * all remaining views.
     */
    fun removeDragView(child: View) {
        if (this === child.parent) {
            val index = indexOfChild(child)
            removeView(child)

            // update drag-able children mappings
            val mappings = draggableChildren!!.size()
            for (i in 0 until mappings) {
                val key = draggableChildren!!.keyAt(i)
                if (key >= index) {
                    val next = draggableChildren!![key + 1]
                    if (null == next) {
                        draggableChildren!!.delete(key)
                    } else {
                        draggableChildren!!.put(key, next)
                    }
                }
            }
        }
    }

    /**
     * If this layout is within a [android.widget.ScrollView], register it here so that it
     * can be scrolled during item drags.
     */
    fun setContainerScrollView(scrollView: ScrollView?) {
        containerScrollView = scrollView
    }

    /**
     */
    fun setOnViewSwapListener(swapListener: OnViewSwapListener?) {
        this.swapListener = swapListener
    }

    /**
     * A linear relationship b/w distance and duration, bounded.
     */
    private fun getTranslateAnimationDuration(distance: Float): Long {
        return Math.min(MAX_SWITCH_DURATION, Math.max(MIN_SWITCH_DURATION,
                (NOMINAL_SWITCH_DURATION * Math.abs(distance) / nominalDistanceScaled).toLong()))
    }

    /**
     * Initiates a new [.draggedItem] unless the current one is still
     */
    private fun startDetectingDrag(child: View) {
        if (draggedItem.detecting) return  // existing drag in process, only one at a time is allowed
        val position = indexOfChild(child)

        // complete any existing animations, both for the newly selected child and the previous dragged one
        draggableChildren!![position].endExistingAnimation()
        draggedItem.startDetectingOnPossibleDrag(child, position)
    }

    private fun startDrag() {
        draggedItem.onDragStart()
        requestDisallowInterceptTouchEvent(true)
    }

    /**
     * Animates the dragged item to its final resting position.
     */
    private fun onDragStop() {
        draggedItem.settleAnimation = ValueAnimator.ofFloat(draggedItem.totalDragOffset.toFloat(),
                draggedItem.totalDragOffset - draggedItem.targetTopOffset.toFloat())
                .setDuration(getTranslateAnimationDuration(draggedItem.targetTopOffset.toFloat()))
        draggedItem.settleAnimation!!.addUpdateListener(AnimatorUpdateListener { animation ->
            if (!draggedItem.detecting) return@AnimatorUpdateListener  // already stopped
            draggedItem.setTotalOffset((animation.animatedValue as Float).toInt())
            val shadowAlpha = ((1 - animation.animatedFraction) * 255).toInt()
            //                if (null != dragTopShadowDrawable) dragTopShadowDrawable.setAlpha(shadowAlpha);
//                dragBottomShadowDrawable.setAlpha(shadowAlpha);
            invalidate()
        })
        draggedItem.settleAnimation!!.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationStart(animation: Animator) {
                draggedItem.onDragStop()
            }

            override fun onAnimationEnd(animation: Animator) {
                if (!draggedItem.detecting) {
                    return  // already stopped
                }
                draggedItem.settleAnimation = null
                draggedItem.stopDetecting()

//                if (null != dragTopShadowDrawable) dragTopShadowDrawable.setAlpha(255);
//                dragBottomShadowDrawable.setAlpha(255);
            }
        })
        draggedItem.settleAnimation!!.start()
    }

    /**
     * Updates the dragged item with the given total offset from its starting position.
     * Evaluates and executes draggable view swaps.
     */
    private fun onDrag(offset: Int) {
        draggedItem.setTotalOffset(offset)
        invalidate()
        val currentTop = draggedItem.startTop + draggedItem.totalDragOffset
        handleContainerScroll(currentTop)
        val belowPosition = nextDraggablePosition(draggedItem.position)
        val abovePosition = previousDraggablePosition(draggedItem.position)
        val belowView = getChildAt(belowPosition)
        val aboveView = getChildAt(abovePosition)
        val isBelow = belowView != null &&
                currentTop + draggedItem.height > belowView.top + belowView.height / 2
        val isAbove = aboveView != null &&
                currentTop < aboveView.top + aboveView.height / 2
        if (isBelow || isAbove) {
            val switchView = if (isBelow) belowView else aboveView

            // swap elements
            val originalPosition = draggedItem.position
            val switchPosition = if (isBelow) belowPosition else abovePosition
            draggableChildren!![switchPosition].cancelExistingAnimation()
            val switchViewStartY = switchView!!.y
            if (null != swapListener) {
                swapListener!!.onSwap(draggedItem.view, draggedItem.position, switchView, switchPosition)
            }
            draggedItem.position = switchPosition
            val switchViewObserver = switchView.viewTreeObserver
            switchViewObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    switchViewObserver.removeOnPreDrawListener(this)
                    val switchAnimator = ObjectAnimator.ofFloat(switchView, "y",
                            switchViewStartY, switchView.top.toFloat())
                            .setDuration(getTranslateAnimationDuration(switchView.top - switchViewStartY))
                    switchAnimator.addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationStart(animation: Animator) {
                            draggableChildren!![originalPosition].swapAnimation = switchAnimator
                        }

                        override fun onAnimationEnd(animation: Animator) {
                            draggableChildren!![originalPosition].swapAnimation = null
                        }
                    })
                    switchAnimator.start()
                    return true
                }
            })
            val observer = draggedItem.view!!.viewTreeObserver
            observer.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    observer.removeOnPreDrawListener(this)
                    draggedItem.updateTargetTop()

                    // TODO test if still necessary..
                    // because draggedItem#view#getTop() is only up-to-date NOW
                    // (and not right after the #addView() swaps above)
                    // we may need to update an ongoing settle animation
                    if (draggedItem.settling()) {
                        Log.d(LOG_TAG, "Updating settle animation")
                        draggedItem.settleAnimation!!.removeAllListeners()
                        draggedItem.settleAnimation!!.cancel()
                        onDragStop()
                    }
                    return true
                }
            })
        }
    }

    private fun previousDraggablePosition(position: Int): Int {
        val startIndex = draggableChildren!!.indexOfKey(position)
        return if (startIndex < 1 || startIndex > draggableChildren!!.size()) -1 else draggableChildren!!.keyAt(startIndex - 1)
    }

    private fun nextDraggablePosition(position: Int): Int {
        val startIndex = draggableChildren!!.indexOfKey(position)
        return if (startIndex < -1 || startIndex > draggableChildren!!.size() - 2) -1 else draggableChildren!!.keyAt(startIndex + 1)
    }

    private var dragUpdater: Runnable? = null
    private fun handleContainerScroll(currentTop: Int) {
        if (null != containerScrollView) {
            val startScrollY = containerScrollView!!.scrollY
            val absTop = top - startScrollY + currentTop
            val height = containerScrollView!!.height
            val delta: Int
            delta = if (absTop < scrollSensitiveHeight) {
                (-MAX_DRAG_SCROLL_SPEED * smootherStep(scrollSensitiveHeight.toFloat(), 0f, absTop.toFloat())).toInt()
            } else if (absTop > height - scrollSensitiveHeight) {
                (MAX_DRAG_SCROLL_SPEED * smootherStep(height - scrollSensitiveHeight.toFloat(), height.toFloat(), absTop.toFloat())).toInt()
            } else {
                0
            }
            containerScrollView!!.removeCallbacks(dragUpdater)
            containerScrollView!!.smoothScrollBy(0, delta)
            dragUpdater = Runnable {
                if (draggedItem.dragging && startScrollY != containerScrollView!!.scrollY) {
                    onDrag(draggedItem.totalDragOffset + delta)
                }
            }
            containerScrollView!!.post(dragUpdater)
        }
    }

    override fun dispatchDraw(canvas: Canvas) {
        try {
            super.dispatchDraw(canvas)
            if (draggedItem.detecting && (draggedItem.dragging || draggedItem.settling())) {
                canvas.save()
                canvas.translate(0f, draggedItem.totalDragOffset.toFloat())
                draggedItem.viewDrawable!!.draw(canvas)
                val left = draggedItem.viewDrawable!!.bounds.left
                val right = draggedItem.viewDrawable!!.bounds.right
                val top = draggedItem.viewDrawable!!.bounds.top
                val bottom = draggedItem.viewDrawable!!.bounds.bottom

//            dragBottomShadowDrawable.setBounds(left, bottom, right, bottom + dragShadowHeight);
//            dragBottomShadowDrawable.draw(canvas);
//
//            if (null != dragTopShadowDrawable) {
//                dragTopShadowDrawable.setBounds(left, top - dragShadowHeight, right, top);
//                dragTopShadowDrawable.draw(canvas);
//            }
                canvas.restore()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /*
     * Note regarding touch handling:
     * In general, we have three cases -
     * 1) User taps outside any children.
     *      #onInterceptTouchEvent receives DOWN
     *      #onTouchEvent receives DOWN
     *          draggedItem.detecting == false, we return false and no further events are received
     * 2) User taps on non-interactive drag handle / child, e.g. TextView or ImageView.
     *      #onInterceptTouchEvent receives DOWN
     *      DragHandleOnTouchListener (attached to each draggable child) #onTouch receives DOWN
     *      #startDetectingDrag is called, draggedItem is now detecting
     *      view does not handle touch, so our #onTouchEvent receives DOWN
     *          draggedItem.detecting == true, we #startDrag() and proceed to handle the drag
     * 3) User taps on interactive drag handle / child, e.g. Button.
     *      #onInterceptTouchEvent receives DOWN
     *      DragHandleOnTouchListener (attached to each draggable child) #onTouch receives DOWN
     *      #startDetectingDrag is called, draggedItem is now detecting
     *      view handles touch, so our #onTouchEvent is not called yet
     *      #onInterceptTouchEvent receives ACTION_MOVE
     *      if dy > touch slop, we assume user wants to drag and intercept the event
     *      #onTouchEvent receives further ACTION_MOVE events, proceed to handle the drag
     *
     * For cases 2) and 3), lifting the active pointer at any point in the sequence of events
     * triggers #onTouchEnd and the draggedItem, if detecting, is #stopDetecting.
     */
    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (MotionEventCompat.getActionMasked(event)) {
            MotionEvent.ACTION_DOWN -> {
                if (draggedItem.detecting) return false // an existing item is (likely) settling
                downY = MotionEventCompat.getY(event, 0).toInt()
                activePointerId = MotionEventCompat.getPointerId(event, 0)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!draggedItem.detecting) return false
                if (INVALID_POINTER_ID == activePointerId) return false
                val pointerIndex = event.findPointerIndex(activePointerId)
                val y = MotionEventCompat.getY(event, pointerIndex)
                val dy = y - downY
                if (Math.abs(dy) > slop) {
                    startDrag()
                    return true
                }
                return false
            }
            MotionEvent.ACTION_POINTER_UP -> {
                run {
                    val pointerIndex = MotionEventCompat.getActionIndex(event)
                    val pointerId = MotionEventCompat.getPointerId(event, pointerIndex)
                    if (pointerId != activePointerId) return false // if active pointer, fall through and cancel!
                }
                run {
                    onTouchEnd()
                    if (draggedItem.detecting) draggedItem.stopDetecting()
                }
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_UP -> {
                onTouchEnd()
                if (draggedItem.detecting) draggedItem.stopDetecting()
            }
        }
        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (MotionEventCompat.getActionMasked(event)) {
            MotionEvent.ACTION_DOWN -> {
                if (!draggedItem.detecting || draggedItem.settling()) return false
                startDrag()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!draggedItem.dragging) return false
                if (INVALID_POINTER_ID == activePointerId) return false
                val pointerIndex = event.findPointerIndex(activePointerId)
                val lastEventY = MotionEventCompat.getY(event, pointerIndex).toInt()
                val deltaY = lastEventY - downY
                onDrag(deltaY)
                return true
            }
            MotionEvent.ACTION_POINTER_UP -> {
                run {
                    val pointerIndex = MotionEventCompat.getActionIndex(event)
                    val pointerId = MotionEventCompat.getPointerId(event, pointerIndex)
                    if (pointerId != activePointerId) return false // if active pointer, fall through and cancel!
                }
                run {
                    onTouchEnd()
                    if (draggedItem.dragging) {
                        onDragStop()
                    } else if (draggedItem.detecting) {
                        draggedItem.stopDetecting()
                    }
                    return true
                }
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_UP -> {
                onTouchEnd()
                if (draggedItem.dragging) {
                    onDragStop()
                } else if (draggedItem.detecting) {
                    draggedItem.stopDetecting()
                }
                return true
            }
        }
        return false
    }

    private fun onTouchEnd() {
        downY = -1
        activePointerId = INVALID_POINTER_ID
    }

    private inner class DragHandleOnTouchListener(private val view: View) : OnTouchListener {
        override fun onTouch(v: View, event: MotionEvent): Boolean {
            if (MotionEvent.ACTION_DOWN == MotionEventCompat.getActionMasked(event)) {
                startDetectingDrag(view)
            }
            return false
        }

    }

    private fun getDragDrawable(view: View): BitmapDrawable {
        val top = view.top
        val left = view.left
        val bitmap = getBitmapFromView(view)
        val drawable = BitmapDrawable(resources, bitmap)
        drawable.bounds = Rect(left, top, left + view.width, top + view.height)
        return drawable
    }

    companion object {
        private val LOG_TAG = DragLinearLayout::class.java.simpleName
        private const val NOMINAL_SWITCH_DURATION: Long = 150
        private const val MIN_SWITCH_DURATION = NOMINAL_SWITCH_DURATION
        private const val MAX_SWITCH_DURATION = NOMINAL_SWITCH_DURATION * 2
        private const val NOMINAL_DISTANCE = 20f
        private const val INVALID_POINTER_ID = -1
        private const val DEFAULT_SCROLL_SENSITIVE_AREA_HEIGHT_DP = 48
        private const val MAX_DRAG_SCROLL_SPEED = 16

        /**
         * By Ken Perlin. See [Smoothstep - Wikipedia](http://en.wikipedia.org/wiki/Smoothstep).
         */
        private fun smootherStep(edge1: Float, edge2: Float, `val`: Float): Float {
            var `val` = `val`
            `val` = Math.max(0f, Math.min((`val` - edge1) / (edge2 - edge1), 1f))
            return `val` * `val` * `val` * (`val` * (`val` * 6 - 15) + 10)
        }

        /**
         * @return a bitmap showing a screenshot of the view passed in.
         */
        private fun getBitmapFromView(view: View): Bitmap {
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)
            return bitmap
        }
    }

    init {

//        setOrientation(LinearLayout.VERTICAL);
        draggableChildren = SparseArray()
        draggedItem = DragItem()
        val vc = ViewConfiguration.get(context)
        slop = vc.scaledTouchSlop
        val resources = context.resources
        //        dragTopShadowDrawable = ContextCompat.getDrawable(context, R.drawable.ab_solid_shadow_holo_flipped);
//        dragBottomShadowDrawable = ContextCompat.getDrawable(context, R.drawable.ab_solid_shadow_holo);
//        dragShadowHeight = resources.getDimensionPixelSize(R.dimen.downwards_drop_shadow_height);
        val a = context.theme.obtainStyledAttributes(attrs, R.styleable.DragLinearLayout, 0, 0)
        try {
            scrollSensitiveHeight = a.getDimensionPixelSize(R.styleable.DragLinearLayout_scrollSensitiveHeight,
                    (DEFAULT_SCROLL_SENSITIVE_AREA_HEIGHT_DP * resources.displayMetrics.density + 0.5f).toInt())
        } finally {
            a.recycle()
        }
        nominalDistanceScaled = (NOMINAL_DISTANCE * resources.displayMetrics.density + 0.5f)
    }
}