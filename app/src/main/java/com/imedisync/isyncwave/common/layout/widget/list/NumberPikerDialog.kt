package com.imedisync.isyncwave.common.layout.widget.list

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Logger.e
import com.imedisync.isyncwave.common.util.StringUtil


class NumberPikerDialog(context: Context?) : AlertDialog(context) {
    class Builder : AlertDialog.Builder {
        private var mContext: Context? = null
        private var layoutView: View? = null
        private var title: String? = null
        private var message: String? = null
        private var subMessage: String? = null
        private var positiveButtonText: String? = null
        private var negativeButtonText: String? = null
        private var neutralButtonText: String? = null
        private var positiveButtonOnClickListener: View.OnClickListener? = null
        private var negativeButtonOnClickListener: View.OnClickListener? = null
        private var neutralButtonOnClickListener: View.OnClickListener? = null
        private var isPositiveDismiss = true
        private var isNegativeDismiss = true
        private var isNeutralDismiss = true
        private var onCustomDialogEventListener: ICustomDialogEventListener? = null
        private var dialogWidthMargin : Int? = null
        private var dialogHeightMargin : Int? = null

        enum class Type {
            MINUTE, SECOND
        }

        interface ICustomDialogEventListener {
            fun customDialogEvent(mData: String?)
        }

        constructor(context: Context?) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
//            setCancelable(false)
        }

        constructor(context: Context?, onCustomDialogEventListener: ICustomDialogEventListener?) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            this.onCustomDialogEventListener = onCustomDialogEventListener
            setCancelable(true)
        }

        override fun setTitle(titleId: Int): Builder {
            return this.setTitle(context!!.resources.getString(titleId))
        }

        override fun setTitle(title: CharSequence): Builder {
            this.title = StringUtil.getNullToSpace(title)
            return this
        }

        fun setSubMessage(message: CharSequence?): Builder {
            subMessage = StringUtil.getNullToSpace(message)
            return this
        }

        override fun setMessage(messageId: Int): Builder {
            return this.setMessage(context!!.resources.getString(messageId))
        }

        override fun setMessage(message: CharSequence): Builder {
            this.message = StringUtil.getNullToSpace(message)
            return this
        }

        fun setPositiveButton(
                textId: Int, listener: View.OnClickListener?): Builder {
            return this.setPositiveButton(context!!.resources.getString(textId), listener)
        }

        fun setPositiveButton(
                text: CharSequence, listener: View.OnClickListener?): Builder {
            positiveButtonText = text.toString()
            positiveButtonOnClickListener = listener
            return this
        }

        fun setNegativeButton(
                textId: Int, listener: View.OnClickListener?): Builder {
            return this.setNegativeButton(context!!.resources.getString(textId), listener)
        }

        fun setNegativeButton(
                text: CharSequence, listener: View.OnClickListener?): Builder {
            negativeButtonText = text.toString()
            negativeButtonOnClickListener = listener
            return this
        }

        fun setNeutralButton(
                textId: Int, listener: View.OnClickListener?): Builder {
            return this.setNeutralButton(context!!.resources.getString(textId), listener)
        }

        fun setNeutralButton(
                text: CharSequence, listener: View.OnClickListener?): Builder {
            neutralButtonText = text.toString()
            neutralButtonOnClickListener = listener
            return this
        }

        fun setTherapyLayoutView(layoutView: View): Builder {
            this.layoutView = layoutView
            val picker = layoutView.findViewById<NumberPicker>(R.id.picker)
            picker.maxValue = 45
            picker.minValue = 1
            return this
        }

        fun setScaleLayoutView(chartType : String,layoutView : View,minValue : Int,secValue : Int,widthMargin : Int,heightMargin : Int) : Builder {
            this.layoutView = layoutView
            val picker = layoutView.findViewById<NumberPicker>(R.id.pickerScale)
            var scaleList = if (chartType == Constants.MODE_PPG) {
                listOf("5","10","15","20","25","30","35","40","45","50")
            } else {
                listOf("20","30","50","70","100","150","200","300","500","700")
            }

            picker.maxValue = scaleList.size-1
            picker.minValue = 0
            picker.displayedValues = scaleList.toTypedArray()

            for (i in scaleList.indices) {
                if (secValue.toString().equals(scaleList[i])) {
                    picker.value = i
                    break
                }
            }

            dialogWidthMargin = widthMargin
            dialogHeightMargin = heightMargin

            picker.setOnValueChangedListener { picker,oldVal,newVal ->
                val picker = "${scaleList[picker.value]}"
                onCustomDialogEventListener!!.customDialogEvent(picker)
            }

            return this
        }

        fun setScaleLayoutViewPPG(layoutView: View): Builder {
            this.layoutView = layoutView
            val picker = layoutView.findViewById<NumberPicker>(R.id.pickerScale)
            val scaleList = listOf<String>("5", "10", "15", "20", "25", "30", "35", "40", "45", "50")

            picker.maxValue = 10
            picker.minValue = 0
            picker.displayedValues = scaleList.toTypedArray()

            return this
        }

        fun setIntervalTimeLayoutView(layoutView: View, minValue : Int, widthMargin : Int, heightMargin : Int):Builder{
            this.layoutView = layoutView
            val pickerMinute = layoutView.findViewById<NumberPicker>(R.id.pickerMinute)

            pickerMinute.maxValue = 10
            pickerMinute.minValue = 1
            pickerMinute.value = minValue

            dialogWidthMargin = widthMargin
            dialogHeightMargin = heightMargin

            pickerMinute.setOnValueChangedListener { picker, oldVal, newVal ->
                onCustomDialogEventListener!!.customDialogEvent(pickerMinute.value.toString())

            }
            return this
        }

        fun setMeasureTimeLayoutView(layoutView: View, minValue : Int, secValue : Int, widthMargin : Int, heightMargin : Int):Builder{
            this.layoutView = layoutView
            val pickerMinute = layoutView.findViewById<NumberPicker>(R.id.pickerMinute)
            val pickerSecond = layoutView.findViewById<NumberPicker>(R.id.pickerSecond)
            pickerMinute.maxValue = 30
            pickerMinute.minValue = 0
            pickerMinute.value = minValue

            pickerSecond.maxValue = 59
            pickerSecond.minValue = 0
            pickerSecond.value = secValue

            dialogWidthMargin = widthMargin
            dialogHeightMargin = heightMargin

            pickerMinute.setOnValueChangedListener { picker, oldVal, newVal ->
                val picker = "${pickerMinute.value}:${pickerSecond.value}"
                onCustomDialogEventListener!!.customDialogEvent(picker)

            }
            pickerSecond.setOnValueChangedListener { picker, oldVal, newVal ->
                val picker = "${pickerMinute.value}:${pickerSecond.value}"
                onCustomDialogEventListener!!.customDialogEvent(picker)
            }

            return this
        }

        fun setLayoutView(layoutView: View?): Builder {
            this.layoutView = layoutView
            return this
        }

        fun setPositiveDismiss(isDismiss: Boolean): Builder {
            isPositiveDismiss = isDismiss
            return this
        }

        fun setNegativeDismiss(isDismiss: Boolean): Builder {
            isNegativeDismiss = isDismiss
            return this
        }

        fun setNeutralDismiss(isDismiss: Boolean): Builder {
            isNeutralDismiss = isDismiss
            return this
        }

        private var dialog: AlertDialog? = null
        val isShowing: Boolean
            get() = dialog != null && dialog!!.isShowing

        override fun show(): AlertDialog {
            try {
                if (context != null) {
                    if (dialog == null) {
                        dialog = create()
                    }
                    if (layoutView == null) {
                        layoutView = dialog!!.layoutInflater.inflate(R.layout.dialog_alert, null)
                    }
                    dialog!!.setView(layoutView, 0, 0, 0, 0)
                    dialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
                    dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
                    dialog!!.window!!.attributes.dimAmount = 0.0f
                    dialog!!.window!!.setGravity(Gravity.TOP or Gravity.LEFT)
                    dialog!!.window!!.attributes.x = dialogWidthMargin!!
                    dialog!!.window!!.attributes.y = dialogHeightMargin!!
                    dialog!!.window!!.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                    dialog!!.show()

                    val editText = layoutView!!.findViewWithTag<View>("editText")

                    // Dialog 투명 작업.
                    val view = layoutView!!.findViewById<View>(android.R.id.custom)
                    if (view != null) {
                        view.setBackgroundColor(Color.TRANSPARENT)
//                        Log.e("NPMobileAlertDialog", "view setColor")
                    }
                    val view2 = dialog!!.findViewById<View>(android.R.id.custom)
                    if (view2 != null) {
                        view2.setBackgroundColor(Color.TRANSPARENT)
//                        Log.e("NPMobileAlertDialog", "view2 setColor")
                        val parent = view2.parent
                        if (parent is View) (parent as View).setBackgroundColor(Color.TRANSPARENT)
                    }

                    // 제목 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogTitle_textView) != null) {
                        val titleTextView = layoutView!!.findViewById<View>(R.id.dialogTitle_textView) as TextView
                        if (title == null || title!!.length == 0) titleTextView.visibility = View.GONE else {
                            titleTextView.visibility = View.VISIBLE
                            titleTextView.text = StringUtil.getNullToSpace(title)
                        }
                    }

                    // Close Button 셋팅 - 측정 시간
                    if(layoutView!!.findViewById<View?>(R.id.buttonRecordClose) != null){
                        val closeBtn = layoutView!!.findViewById<View?>(R.id.buttonRecordClose) as AppCompatImageView
                        // Positive Button 셋팅
                        closeBtn.setOnClickListener { v ->
                            dialog!!.dismiss()
                        }
                    }

                    // Close Button 셋팅 - 스케일
                    if(layoutView!!.findViewById<View?>(R.id.buttonScaleClose) != null){
                        val closeBtn = layoutView!!.findViewById<View?>(R.id.buttonScaleClose) as AppCompatImageView
                        // Positive Button 셋팅
                        closeBtn.setOnClickListener { v ->
                            dialog!!.dismiss()
                        }
                    }

                }
            } catch (e: Exception) {
                e("", e)
            }
            return dialog!!
        }
    }
}