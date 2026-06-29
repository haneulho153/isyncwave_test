package com.imedisync.isyncwave.view.resultMenu.replayChart.dialog

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.text.Html
import android.view.*
import android.widget.*
import androidx.constraintlayout.widget.Group
import androidx.lifecycle.ViewModelProvider
import com.alexzaitsev.meternumberpicker.MeterNumberPicker
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.eeg.tab.ShareTabViewModel


class EditHintDialog(context: Context?) : AlertDialog(context) {
    class Builder : AlertDialog.Builder {
        private var mContext: Context? = null
        private var activity: Activity? = null
        private var layoutView: View? = null
        var group : Group? = null


        constructor(context: Context?, activity: Activity) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            this.activity = activity
            setCancelable(false)
        }

        var dialog: AlertDialog? = null
        val isShowing: Boolean
            get() = dialog != null && dialog!!.isShowing


        override fun show(): AlertDialog {
            if (dialog == null) {

                dialog = create()
            }
            layoutView = dialog!!.layoutInflater.inflate(R.layout.dialog_edit_hint, null)
            dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

            dialog!!.setView(layoutView, 0, 0, 0, 0)
            dialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
            dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
            dialog!!.window!!.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

            dialog!!.show()

            layoutView!!.findViewById<View>(android.R.id.custom)
                ?.setBackgroundColor(Color.TRANSPARENT)
            dialog!!.findViewById<View>(android.R.id.custom)?.setBackgroundColor(Color.TRANSPARENT)

            layoutView!!.findViewById<TextView>(R.id.editHintTextView).text = Html.fromHtml(context.getString(R.string.eeg_edit_hint_contents), Html.FROM_HTML_MODE_LEGACY)
            layoutView!!.findViewById<ImageView>(R.id.exit).setOnClickListener {
                dismiss() }
            layoutView!!.findViewById<TextView>(R.id.neverExit).setOnClickListener {
                SharedPreferencesUtil.isEditGuide = false
                dismiss()
            }
            return dialog!!
        }


        fun dismiss() {
            if (dialog!!.isShowing) dialog!!.dismiss()
        }

    }
}