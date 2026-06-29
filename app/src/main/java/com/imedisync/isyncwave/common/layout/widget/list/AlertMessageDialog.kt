package com.imedisync.isyncwave.common.layout.widget.list

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Logger.e
import com.imedisync.isyncwave.common.util.StringUtil


class AlertMessageDialog(context: Context?) : AlertDialog(context) {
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

        interface ICustomDialogEventListener {
            fun customDialogEvent(mData: String?)
        }

        constructor(context: Context?) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            setCancelable(false)
        }

        constructor(context: Context?, onCustomDialogEventListener: ICustomDialogEventListener?) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            this.onCustomDialogEventListener = onCustomDialogEventListener
            setCancelable(false)
        }

        fun pickerValue(value : Int){
            val picker = layoutView?.findViewById<com.shawnlin.numberpicker.NumberPicker>(R.id.picker)
            picker?.value = value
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

        fun setTherapyLayoutView(layoutView: View, max : Int, min : Int): Builder {
            this.layoutView = layoutView
            val picker = layoutView.findViewById<com.shawnlin.numberpicker.NumberPicker>(R.id.picker)
            picker.maxValue = max
            picker.minValue = min
            picker.setSelectedTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD))
            return this
        }

        /**
         * string list를 선택하는 picker
         */
        fun setPickerStringLayoutView(layoutView: View,list : ArrayList<String>): Builder {
            this.layoutView = layoutView

            val picker = layoutView.findViewById<com.shawnlin.numberpicker.NumberPicker>(R.id.picker)

            // Set up NumberPicker
            picker.minValue = 0
            picker.maxValue = list.size - 1
            picker.displayedValues = list.toTypedArray()//todo: 스트링 배열로만 변경 해야함

            this.layoutView = layoutView
            picker.setSelectedTypeface(Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD))
            return this
        }


        fun setEEGLayoutView(layoutView: View): Builder {
            this.layoutView = layoutView
            val picker = layoutView.findViewById<NumberPicker>(R.id.pickerMinute)
            picker.maxValue = 45
            picker.minValue = 1
            return this
        }

        fun setMeasureTimeLayoutView(layoutView: View):Builder{
            this.layoutView = layoutView
            val pickerMinute = layoutView.findViewById<NumberPicker>(R.id.pickerMinute)
            val pickerSecond = layoutView.findViewById<NumberPicker>(R.id.pickerSecond)
            pickerMinute.maxValue = 0
            pickerMinute.minValue = 10
            pickerMinute.value = 2

            pickerSecond.maxValue = 0
            pickerSecond.minValue = 59
            pickerSecond.value = 0

            // 30초 이하 선택 시 30 초로 고정 시키기.
            pickerMinute.setOnValueChangedListener { picker, oldVal, newVal ->
                if(newVal == 0){
                    if(pickerSecond.value < 30){
                        pickerSecond.value = 30
                    }
                }
            }

            pickerSecond.setOnValueChangedListener { picker, oldVal, newVal ->
                if(newVal < 30 && pickerMinute.value < 1){
                    pickerSecond.value = 30
                }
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
                    dialog!!.show()


                    val editText = layoutView!!.findViewWithTag<View>("editText")

                    // Dialog 투명 작업.
                    val view = layoutView!!.findViewById<View>(android.R.id.custom)
                    if (view != null) {
                        view.setBackgroundColor(Color.TRANSPARENT)
                        Log.e("NPMobileAlertDialog", "view setColor")
                    }
                    val view2 = dialog!!.findViewById<View>(android.R.id.custom)
                    if (view2 != null) {
                        view2.setBackgroundColor(Color.TRANSPARENT)
                        Log.e("NPMobileAlertDialog", "view2 setColor")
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

                    // 메시지 셋팅
                    if (!TextUtils.isEmpty(message) && layoutView!!.findViewById<View?>(R.id.dialogMessage_textView) != null) {
                        val messageTextView = layoutView!!.findViewById<View>(R.id.dialogMessage_textView) as TextView
                        messageTextView.text = StringUtil.getNullToSpace(message)
                    }

//                    //Sub 메시지 셋팅
//                    if (!TextUtils.isEmpty(subMessage) && layoutView.findViewById(R.id.dialogSubMessage_textView) !=null ) {
//                        TextView subMessageTextView = (TextView) layoutView.findViewById(R.id.dialogSubMessage_textView);
//                        subMessageTextView.setText(StringUtil.getNullToSpace(this.subMessage));
//                    }
                    if (layoutView!!.findViewById<View?>(R.id.dialogPositive_button) != null) {
                        val positiveBtn = layoutView!!.findViewById<View>(R.id.dialogPositive_button) as TextView
                        if (positiveButtonOnClickListener != null) {
                            // Positive Button 셋팅
                            positiveBtn.text = positiveButtonText
                            positiveBtn.setOnClickListener { v ->
                                positiveButtonOnClickListener!!.onClick(v)
                                if (onCustomDialogEventListener != null) {
                                    val mText = layoutView!!.findViewById<com.shawnlin.numberpicker.NumberPicker>(R.id.picker)

                                    val mData = mText.value.toString()
                                    onCustomDialogEventListener!!.customDialogEvent(mData)
                                }
                                if (isPositiveDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            positiveBtn.visibility = View.VISIBLE
                        } else {
                            positiveBtn.visibility = View.GONE
                        }
                    }


                    // Negative Button 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogNegative_button) != null) {
                        val negativeBtn = layoutView!!.findViewById<View>(R.id.dialogNegative_button) as TextView
                        if (negativeButtonOnClickListener != null) {
                            negativeBtn.text = negativeButtonText
                            negativeBtn.setOnClickListener { v ->
                                negativeButtonOnClickListener!!.onClick(v)
                                if (isNegativeDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            negativeBtn.visibility = View.VISIBLE
                        } else {
                            negativeBtn.visibility = View.GONE
                        }
                    }


                    // Neutral Button 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogNeutral_button) != null) {
                        val neutralBtn = layoutView!!.findViewById<View>(R.id.dialogNeutral_button) as TextView
                        if (neutralButtonOnClickListener != null) {
                            neutralBtn.text = neutralButtonText
                            neutralBtn.setOnClickListener { v ->
                                neutralButtonOnClickListener!!.onClick(v)
                                if (isNeutralDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            neutralBtn.visibility = View.VISIBLE
                        } else {
                            neutralBtn.visibility = View.GONE
                        }
                    }

                    // Close Button 셋팅 - 측정 시간
                    if(layoutView!!.findViewById<View?>(R.id.buttonRecordClose) != null){
                        val closeBtn = layoutView!!.findViewById<View?>(R.id.buttonRecordClose) as AppCompatImageView
                        // Positive Button 셋팅
                        closeBtn.setOnClickListener { v ->
                            positiveButtonOnClickListener!!.onClick(v)
                            if (onCustomDialogEventListener != null) {
                                val mTextMinute = layoutView!!.findViewById<NumberPicker>(R.id.pickerMinute)
                                var mMinuteData = mTextMinute.value.toString()
                                val mTextSecond = layoutView!!.findViewById<NumberPicker>(R.id.pickerSecond)
                                val mDataSecond = mTextSecond.value.toString()
                                onCustomDialogEventListener!!.customDialogEvent("$mMinuteData:$mDataSecond")
                            }
                            if (isPositiveDismiss) {
                                dialog!!.dismiss()
                            }
                            if (editText != null) CommonUtil.hideKeyboard(editText)
                        }
                    }

                    // Close Button 셋팅 - 스케일
                    if(layoutView!!.findViewById<View?>(R.id.buttonScaleClose) != null){
                        val closeBtn = layoutView!!.findViewById<View?>(R.id.buttonScaleClose) as AppCompatImageView
                        // Positive Button 셋팅
                        closeBtn.setOnClickListener { v ->
                            positiveButtonOnClickListener!!.onClick(v)
                            if (onCustomDialogEventListener != null) {
                                val mText = layoutView!!.findViewById<NumberPicker>(R.id.pickerScale)
                                var mData = mText.value.toString()
                                onCustomDialogEventListener!!.customDialogEvent(mData)
                            }
                            if (isPositiveDismiss) {
                                dialog!!.dismiss()
                            }
                            if (editText != null) CommonUtil.hideKeyboard(editText)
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