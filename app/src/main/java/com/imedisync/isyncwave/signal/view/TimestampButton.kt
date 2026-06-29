package com.imedisync.isyncwave.signal.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.drawable.DrawableCompat
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.Geometries
import com.imedisync.isyncwave.signal.models.TimeStampModel

interface TimestampClickListener {
    fun isEnabledStatusChange(s: TimeStampModel): Boolean
    fun onClick(s: TimeStampModel, onGoing: Boolean)
    fun onFinished(s: TimeStampModel)
}

@SuppressLint("ClickableViewAccessibility", "ViewConstructor")
class TimestampButton @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
    model: TimeStampModel,
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val DEFAULT_TEXT_SIZE = 15f
        private const val NORMAL_COLOR = 0xFFA6BCD0.toInt()
        private const val HIGHLIGHT_COLOR = 0xFFFFFFFF.toInt()
        private const val NORMAL_BORDER_COLOR = 0xFFA6BCD0.toInt()
        private const val HIGHLIGHT_BORDER_COLOR = 0xFF748A9D.toInt()

        var HIGHLIGHT_BORDER_WIDTH = 0
            private set
    }

    private var listener: TimestampClickListener?
    private val referenceModel: TimeStampModel
    private val normalTextPaint = Paint().apply {
        color = NORMAL_COLOR
        typeface = Typeface.DEFAULT_BOLD
        isAntiAlias = true
    }
    private val highlightTextPaint = Paint().apply {
        color = HIGHLIGHT_COLOR
        typeface = Typeface.DEFAULT_BOLD
        isAntiAlias = true
    }
    private val backgroundPaint = Paint().apply {
        strokeWidth = Geometries.dpToPx(context, 2).toFloat()
        isAntiAlias = true
    }
    private val backgroundPath = Path()
    private val backgroundBounds = RectF()
    private val textBounds = Rect()
    private val onGoingRect = RectF()
    private val onGoingPath = Path()
    private val onGoingPaint = Paint().apply {
        color = 0xFF10CFC9.toInt()
        strokeWidth = Geometries.dpToPx(context, 3).toFloat()
    }
    private val corners: FloatArray
    private val outlineCorners: FloatArray

    private var isOngoing = false
    private var isTouches = false

    private val useText = false

    val isDefaultStamp: Boolean

    init {
        HIGHLIGHT_BORDER_WIDTH = Geometries.dpToPx(context, 3)
        listener = null
        referenceModel = model
        // NOTE: toggleable 일때도 해줘야 하는지, 추후 타임스탬프 편집 기능 추가시 고려 해봐야 함
        isOngoing = model.isToggleable
        isDefaultStamp = referenceModel.isDefaultModel
        setOnClickListener {v ->
            Log.d("artcow", "onclick : ${referenceModel.currentName}")
            sendEvent(false)
        }
        setOnLongClickListener {
            Log.d("artcow", "on long click : ${referenceModel.currentName}")
            sendEvent(true)
            true
        }
        setOnTouchListener { _, event ->
            val listener = listener ?: return@setOnTouchListener true
               when (event.action) {
                   MotionEvent.ACTION_DOWN -> {
                       isTouches = true
                       invalidate()
                   }
                   MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                       isTouches = false
                       invalidate()
                   }
               }
            if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL){
                return@setOnTouchListener listener.isEnabledStatusChange(referenceModel).not()
            }

            return@setOnTouchListener false
        }

        val bounds = Geometries.dpToPx(context, 7).toFloat()
        val out = Geometries.dpToPx(context, 9).toFloat() // 끝이 너무 뭉뚝함 아래가 잘리는건 똑같음
        corners = FloatArray(8) { bounds }
        outlineCorners = FloatArray(8) { out }
    }

    private fun sendEvent(isLong: Boolean) {
        val listener = listener ?: return
        if (listener.isEnabledStatusChange(referenceModel)) {
            val isToggleable = referenceModel.isToggleable
            if (isToggleable) {
                // 토글 가능한 버튼이면 완료, press 전환, 클릭 순서로 보내줌
                listener.onFinished(referenceModel)
                referenceModel.pressed = referenceModel.pressed.not()
                listener.onClick(referenceModel, isToggleable)
            } else {
                // 토글 가능 하지 않다면, 현재 상태에 따라 클릭, 완료 취사 선택
                if (referenceModel.pressed) {
                    referenceModel.pressed = false
                    listener.onFinished(referenceModel)
                } else {
                    listener.onClick(referenceModel, isLong)
                    referenceModel.pressed = isLong
                }
                isOngoing = referenceModel.pressed && isLong
            }
        }

        isTouches = false
        invalidate()
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (changed) {
            val inset = HIGHLIGHT_BORDER_WIDTH.toFloat()
            onGoingRect.apply {
                this.left = -inset
                this.top = -inset
                this.right = width + inset
                // 미세한 오차가 있다. 왜그런지 모르겠음
                // w x h 54dp outline 3dp 인경우 bottom 에 1px 추가 해주어야 함
                this.bottom = width + inset + 1
            }
        }
    }

    fun setOnClickListener(l: TimestampClickListener) {
        listener = l
    }

    fun forceToggle(sendEvent: Boolean = false) {
        if (referenceModel.isToggleable) {
            if (sendEvent) {
                listener?.onFinished(referenceModel)
                referenceModel.pressed = referenceModel.pressed.not()
                listener?.onClick(referenceModel, true)
            } else {
                referenceModel.pressed = referenceModel.pressed.not()
            }
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        backgroundPath.reset()
        onGoingPath.reset()

        if (isOngoing) {
            onGoingPath.addRoundRect(onGoingRect, outlineCorners, Path.Direction.CW)
            canvas?.drawPath(onGoingPath, onGoingPaint)
        }
        // 눌려진 상태
        val isPressed = isTouches || isOngoing
        // drawing background
        val borderWidth = if (isPressed) 0f else backgroundPaint.strokeWidth / 2
        backgroundBounds.apply {
            left = borderWidth
            top =  borderWidth
            right = width.toFloat() - borderWidth
            bottom = height.toFloat() - borderWidth
        }

        backgroundPath.addRoundRect(backgroundBounds, corners, Path.Direction.CW)
        canvas!!.drawPath(backgroundPath, backgroundPaint.apply {
            style = if (isPressed) Paint.Style.FILL else Paint.Style.STROKE
            color = if (isPressed) HIGHLIGHT_BORDER_COLOR else NORMAL_BORDER_COLOR
        })
        // attributes condition of drawing text
        val imageSize: Int
        val translateY: Float
        val translateX: Float
        if (useText) {
            imageSize = Geometries.dpToPx(context, 30)
            translateX = (width - imageSize) / 2f
            translateY = Geometries.dpToPx(context, 4).toFloat()
        } else {
            imageSize = Geometries.dpToPx(context, 40)
            translateX = (width - imageSize) / 2f
            translateY = (width - imageSize) / 2f
        }
        // drawing icon
        val icon = drawableFromIconName(referenceModel.currentIcon, isPressed)
        canvas.translate(translateX, translateY)
        icon.setBounds(0, 0, imageSize, imageSize)
        icon.draw(canvas)
        canvas.translate(-translateX, -translateY)

        // drawing text if using
        if (useText) {
            val cx = width / 2
            val cy = imageSize + Geometries.dpToPx(context, 8).toFloat()
            val text = referenceModel.currentName
            val p = if (isPressed) highlightTextPaint else normalTextPaint
            val maxWidth = width - Geometries.dpToPx(context, 8).toFloat()
            var size = 0
            do {
                p.apply { textSize = DEFAULT_TEXT_SIZE + size-- }
            } while (maxWidth < p.measureText(text))
            p.getTextBounds(text, 0, text.length, textBounds)
            canvas.drawText(
                text,
                cx - textBounds.exactCenterX(),
                cy - textBounds.exactCenterY(),
                p
            )
        }

        if (referenceModel.isToggleable) {
            val thumbSize = Geometries.dpToPx(context, 12)
            val thumbMargin = Geometries.dpToPx(context, 5).toFloat()
            val rotatableThumb = rotatableImage()
            canvas.translate(thumbMargin, thumbMargin)
            rotatableThumb.setBounds(0, 0, thumbSize, thumbSize)
            rotatableThumb.draw(canvas)
        }
    }


    private fun drawableFromIconName(imageName: String, isPressed: Boolean): Drawable {
        val drawable = context.resources.getIdentifier(imageName, "drawable", context.packageName)
        return applyTint(drawable, isPressed)
    }

    private fun rotatableImage() : Drawable {
        return applyTint(R.drawable.ic_img_rotatable_thumb, true)
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun applyTint(drawableId: Int, isPressed: Boolean): Drawable {
        val wrappedDrawable = DrawableCompat.wrap(context.getDrawable(drawableId)!!)
        val mutableDrawable = wrappedDrawable.mutate()
        val color = if (isPressed) HIGHLIGHT_COLOR else NORMAL_COLOR
        DrawableCompat.setTint(mutableDrawable, color)
        return mutableDrawable
    }
}