package com.imedisync.isyncwave.signal.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.Geometries.Companion.dpToPx
import com.imedisync.isyncwave.signal.files.RealTimeMarker
import com.imedisync.isyncwave.signal.files.StreamMarker
import com.imedisync.isyncwave.signal.files.TimeStampDataSource


class LineChartRealTimeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : SurfaceView(context, attrs), SurfaceHolder.Callback {

    private var mThread: RenderingThread
    private val renderPaint = Paint()
    private val stampPaint = Paint()
    private val renderPath = (0 until 19).map { Path() }
    private val lineChartAdapters = (0 until 19).map { LineChartAdapter() }
    private val contentRect = (0 until 19).map { RectF() }

    private var timeReference: Long = 0
    private val markers = mutableListOf<StreamMarker>()
    private var visibleMarkers = listOf<TimeStampDataSource>()
    private var visibleWidth: Int = 0

    init {
        renderPaint.apply {
            color = context.getColor(R.color.eeg_graph_line_color)
            strokeWidth = dpToPx(context, 2).toFloat()
            isDither = true
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            pathEffect = CornerPathEffect(2f)
            isAntiAlias = true
        }
        stampPaint.apply {
            textSize = dpToPx(context, 20).toFloat()
            typeface = Typeface.DEFAULT_BOLD
        }
        holder.addCallback(this)
        mThread = RenderingThread()

    }

    fun setTimeStamps(markers: List<StreamMarker>) {
        synchronized(this) {
            //  todo 초반에 흔들리는게 이거 문제가 아니었다
            this.markers.clear()
            this.markers.addAll(markers)
        }
    }

    // Holder callback
    override fun surfaceCreated(holder: SurfaceHolder) {
        setRunning(true)
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        updateContentRect()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        try {
            mThread.setRunning(false)
            mThread.join()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateContentRect() {
        synchronized(holder) {
            // 일괄 100은 좀 아닌것 같은뎅..
            val viewHeight = dpToPx(context, 100)//.toFloat()
            val baseH = (height - paddingTop - paddingBottom).toFloat()
            val individualH = baseH / 19
            val baseY = individualH / 2

            for (i in 0 until 19) {
                val y = (baseY + i * individualH) - viewHeight / 2
                contentRect[i].set(
                    paddingStart.toFloat(), y,
                    (visibleWidth - paddingEnd).toFloat(),
                    viewHeight + y
                )
            }
        }
    }

    private fun populatePath() {
        val isFillInternal = true
        for (i in 0 until 19) {
            val a = lineChartAdapters[i]
            val rect = contentRect[i]
            val scaleHelper = ScaleHelper(a, rect, renderPaint.strokeWidth, isFillInternal)
            val path = Path()
            for (j in 0 until a.count) {
                val x = scaleHelper.getX(a.getX(j))
                val y = scaleHelper.getY(a.getY(j))
                if (j == 0)
                    path.moveTo(x, y)
                else
                    path.lineTo(x, y)
            }
            this.renderPath[i].set(path)
        }
    }

    private fun populateMarker() {
        val adapter = lineChartAdapters.first()
        val markers = markers.map { it }
        val ref = timeReference
        val timeBlock = LongRange(ref - adapter.count * 4, ref)
        val visibleMarkers = mutableListOf<TimeStampDataSource>()
        val begin = timeBlock.first * 0.001f
        val end = timeBlock.last * 0.001f
        val one = visibleWidth.toFloat() / adapter.maxVisibleValueCount
        val width = dpToPx(context, 25)
        for (t in markers) {
            //            if (begin <= t.onSet && t.onSet + t.duration < end) {
            if (begin <= t.onSet && t.onSet < end) {
                // FIXME: 아래 추상화 좀 더 해야함
                val m = RealTimeMarker("0", "", t.getAnnotations().toTypedArray())
                val a = (t.onSet.toFloat() - begin) * 250
                m.setX(a * one)
                m.setW(width.toFloat())
                visibleMarkers.add(m)
            }
        }
        this.visibleMarkers = visibleMarkers
    }

    fun setRunning(r: Boolean) {
        if (r) {
            if (mThread.state == Thread.State.TERMINATED) {
                mThread = RenderingThread()
            }else if(mThread.state == Thread.State.RUNNABLE){
                return
            }
            mThread.setRunning(true)
        } else {
            mThread.setRunning(false)
        }
    }

    private val textBounds = Rect()

    inner class RenderingThread : Thread() {

        private var running = false

        fun setRunning(r: Boolean) {
            val before = running
            running = r
            if (!before && r) {
                start()
            }

        }

        override fun run() {
            super.run()
            var canvas: Canvas?

            while (running) {
                if (!holder.surface.isValid) {
                    running = false
                    break
                }
                synchronized(this@LineChartRealTimeView) {
                    populatePath()
                    populateMarker()
                }

                canvas = holder.lockCanvas()
                if (canvas != null) {
                    try {
                        synchronized(holder) {
                            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                            canvas.drawColor(Color.WHITE)

                            for (i in 0 until 19) {
                                canvas.drawPath(renderPath[i], renderPaint)
                            }
                            for (m in visibleMarkers) {
                                canvas.drawRect(
                                    RectF(m.getL(), 0f, m.getR(), height.toFloat()),
                                    stampPaint.apply { color = 0x826BDAD5.toInt() }
                                )
                                stampPaint.apply { color = 0xFF127C79.toInt() }

                                val text = m.getName().toCharArray().joinToString("\n")
                                val w = m.getR() - m.getL()
                                val cx = m.getR() - (w / 2)
                                val cy = height / 2f
                                var y = 0f
                                val chars = text.toCharArray()
                                val centers = FloatArray(chars.size)
                                var h = 0f
                                for (i in chars.indices) {
                                    val char = chars[i].toString()
                                    stampPaint.getTextBounds(char, 0, 1, textBounds)
                                    centers[i] = textBounds.exactCenterX()
                                    h += textBounds.height()
                                }
                                for (i in chars.indices) {
                                    val c = chars[i].toString()
                                    canvas.drawText(
                                        c, cx - centers[i], (cy - h) + y, stampPaint
                                    )
                                    y += (-stampPaint.ascent() + stampPaint.descent()) / 2
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("artcow", "e... : ${e.localizedMessage}")
                    } finally {
                        holder.unlockCanvasAndPost(canvas)
                    }
                }
            }
        }
    }

    fun addSignal(signals: List<Array<Float>>, referenceTime: Long) {
        synchronized(this) {
            for (i in signals.indices) {
                lineChartAdapters[i].addData(signals[i].toFloatArray())
            }
            this.timeReference = referenceTime
        }
    }

    fun setSignals(signals: List<Array<Float>>) {
        synchronized(this) {
            for (i in signals.indices) {
                lineChartAdapters[i].setData(signals[i].toFloatArray())
            }
        }
    }

    fun setChartHeight(num: Int) {
        synchronized(this) {
            for (i in 0 until 19) {
                lineChartAdapters[i].maxHeight = num.toFloat()
            }
        }
    }

    fun setChartMaxWidth(w: Int) {
        synchronized(this) {
            for (i in 0 until 19) {
                lineChartAdapters[i].setMaxVisibleValueCount(w)
            }
        }
    }

    fun setVisibleWidth(w: Int) {
        visibleWidth = w
        updateContentRect()
    }

}