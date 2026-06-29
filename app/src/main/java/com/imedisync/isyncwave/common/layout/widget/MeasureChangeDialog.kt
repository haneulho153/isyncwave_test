package com.imedisync.isyncwave.common.layout.widget

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Logger.e
import com.imedisync.isyncwave.common.util.StringUtil
import com.imedisync.isyncwave.signal.status.EyeStatus
import com.imedisync.isyncwave.signal.status.NotchHz
import com.imedisync.isyncwave.signal.status.PlayStatus

class MeasureChangeDialog(context : Context?) : AlertDialog(context) {
    class Builder : AlertDialog.Builder {
        private var mContext : Context? = null
        private var layoutView : View? = null
        private var onCustomDialogEventListener : ICustomDialogEventListener? = null
        private var dialogWidthMargin : Int? = null
        private var dialogHeightMargin : Int? = null

        interface ICustomDialogEventListener {
            fun customDialogEvent(mData : EyeStatus?)
            fun customHZEvent(mData : Int)
        }

        constructor(context : Context?) : super(context,R.style.CustomDialogTransparent) {
            this.mContext = context //            setCancelable(false)
        }

        constructor(context : Context?,onCustomDialogEventListener : ICustomDialogEventListener?) : super(context,R.style.CustomDialogTransparent) {
            this.mContext = context
            this.onCustomDialogEventListener = onCustomDialogEventListener
            setCancelable(true)
        }

        fun setNotchFilterChangeLayoutView(layout : View,hz : Int,widthMargin : Int,heightMargin : Int) : Builder {
            this.layoutView = layout
            dialogWidthMargin = widthMargin
            dialogHeightMargin = heightMargin

            val hz50 = layoutView!!.findViewById<RadioButton>(R.id.ecRadioButton)
            val hz60 = layoutView!!.findViewById<RadioButton>(R.id.eoRadioButton)

            if (hz == 50) hz50.isChecked = true
            else hz60.isChecked = true

            hz50.setOnCheckedChangeListener { _,isChecked ->
                if (isChecked) onCustomDialogEventListener!!.customHZEvent(Constants.NOTCH50)
            }
            hz60.setOnCheckedChangeListener { _,isChecked ->
                if (isChecked) onCustomDialogEventListener!!.customHZEvent(Constants.NOTCH60)
            }

            return this
        }

        fun setLayoutView(layoutView : View?) : Builder {
            this.layoutView = layoutView
            return this
        }

        private var dialog : AlertDialog? = null
        val isShowing : Boolean
            get() = dialog != null && dialog!!.isShowing

        override fun show() : AlertDialog {
            try {
                if (context != null) {
                    if (dialog == null) {
                        dialog = create()
                    }
                    if (layoutView == null) {
                        layoutView = dialog!!.layoutInflater.inflate(R.layout.dialog_alert,null)
                    }
                    dialog!!.setView(layoutView,0,0,0,0)
                    dialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
                    dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
                    dialog!!.window!!.attributes.dimAmount = 0.0f
                    dialog!!.window!!.setGravity(Gravity.TOP or Gravity.LEFT)

                    dialog!!.window!!.attributes.x = dialogWidthMargin!!
                    dialog!!.window!!.attributes.y = dialogHeightMargin!!
                    dialog!!.window!!.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                    dialog!!.show()

                    // Dialog 투명 작업.
                    val view = layoutView!!.findViewById<View>(android.R.id.custom)
                    if (view != null) {
                        view.setBackgroundColor(Color.TRANSPARENT) //                        Log.e("NPMobileAlertDialog", "view setColor")
                    }
                    val view2 = dialog!!.findViewById<View>(android.R.id.custom)
                    if (view2 != null) {
                        view2.setBackgroundColor(Color.TRANSPARENT) //                        Log.e("NPMobileAlertDialog", "view2 setColor")
                        val parent = view2.parent
                        if (parent is View) (parent as View).setBackgroundColor(Color.TRANSPARENT)
                    }

                    if (layoutView!!.findViewById<View?>(R.id.buttonScaleClose) != null) {
                        val closeBtn = layoutView!!.findViewById<View?>(R.id.buttonScaleClose) as AppCompatImageView // Positive Button 셋팅
                        closeBtn.setOnClickListener { v ->
                            dialog!!.dismiss()
                        }
                    }

                }
            } catch (e : Exception) {
                e("",e)
            }
            return dialog!!
        }
    }
}