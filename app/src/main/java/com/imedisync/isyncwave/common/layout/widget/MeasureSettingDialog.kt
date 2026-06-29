package com.imedisync.isyncwave.common.layout.widget

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.*
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.alexzaitsev.meternumberpicker.MeterNumberPicker
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.signal.models.MeasureCycleUnit
import com.imedisync.isyncwave.signal.status.Mode
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.eeg.tab.ShareTabViewModel


class MeasureSettingDialog(context: Context) : DialogFragment() {
    class Builder : AlertDialog.Builder {
        private var mContext: Context? = null
        private var activity: Activity? = null
        private var layoutView: View? = null
        private lateinit var shareTabViewModel: ShareTabViewModel
        private var isInit = true

        private lateinit var timerLayout1: ConstraintLayout
        private lateinit var timerLayout2: ConstraintLayout
        var ecMin = 0
        var eoMin = 0

        constructor(context: Context?, activity: Activity, boolean: Boolean) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            this.activity = activity
            this.isInit = boolean
            setCancelable(false)
        }

        override fun create(): AlertDialog {
            shareTabViewModel =
                ViewModelProvider(activity as ConnectActivity)[ShareTabViewModel::class.java]
            return super.create()
        }

        var dialog: AlertDialog? = null
        val isShowing: Boolean
            get() = dialog != null && dialog!!.isShowing

        private fun checkEcMeasureTime(): Boolean {
            var ecMinCheck =
                layoutView?.findViewById<MeterNumberPicker>(R.id.measureEcMin)?.value?.times(60)
            var ecSec1 =
                layoutView?.findViewById<MeterNumberPicker>(R.id.measureEcSec1)?.value?.times(10)
            var ecSec2 = layoutView?.findViewById<MeterNumberPicker>(R.id.measureEcSec2)?.value
            val interval = layoutView!!.findViewById<MeterNumberPicker>(R.id.setNumberPicker).value

            ecMin = ecMinCheck!!.toInt() + ecSec1!!.toInt() + ecSec2!!.toInt()

            if ((ecMinCheck!!.toInt() + ecSec1!!.toInt() + ecSec2!!.toInt())*interval < 30) {
                Toast.makeText(context, R.string.isync_option_eeg_error_text, Toast.LENGTH_SHORT).show()
                return false
            }
            shareTabViewModel.setEcTime(ecMin)

            return true
        }

        private fun checkEoMeasureTime(): Boolean {
            var eoMinCheck =
                layoutView?.findViewById<MeterNumberPicker>(R.id.measureEoMin)?.value?.times(60)
            var eoSec1 =
                layoutView?.findViewById<MeterNumberPicker>(R.id.measureEoSec1)?.value?.times(10)
            var eoSec2 = layoutView?.findViewById<MeterNumberPicker>(R.id.measureEoSec2)?.value
            var interval = layoutView!!.findViewById<MeterNumberPicker>(R.id.setNumberPicker).value
            eoMin = eoMinCheck!!.toInt() + eoSec1!!.toInt() + eoSec2!!.toInt()

            if ((eoMinCheck!!.toInt() + eoSec1!!.toInt() + eoSec2!!.toInt())*interval < 30) {
                Toast.makeText(context, R.string.isync_option_eeg_error_text, Toast.LENGTH_SHORT)
                    .show()
                return false
            }
            shareTabViewModel.setEoTime(eoMin)
            return true
        }

        override fun show(): AlertDialog {
            if (dialog == null) {
                dialog = create()
            }
            layoutView = dialog!!.layoutInflater.inflate(R.layout.dialog_setting, null)
            dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

            dialog!!.setView(layoutView, 0, 0, 0, 0)
            dialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
            dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
            dialog!!.window!!.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog!!.show()

            layoutView!!.findViewById<View>(android.R.id.custom)
                ?.setBackgroundColor(Color.TRANSPARENT)
            val view2 = dialog!!.findViewById<View>(android.R.id.custom)
            if (view2 != null) {
                view2.setBackgroundColor(Color.TRANSPARENT)
                val parent = view2.parent
                if (parent is View) (parent as View).setBackgroundColor(Color.TRANSPARENT)
            }
            timerLayout1 = layoutView!!.findViewById(R.id.measure_settings_group_2)
            timerLayout2 = layoutView!!.findViewById(R.id.measure_settings_group_3)


            layoutView!!.findViewById<View>(android.R.id.custom)
                ?.setBackgroundColor(Color.TRANSPARENT)
            dialog!!.findViewById<View>(android.R.id.custom)?.setBackgroundColor(Color.TRANSPARENT)

            layoutView!!.findViewById<RadioButton>(R.id.infinityMeasure)
                ?.setOnCheckedChangeListener(onCheckedChangeListener)
            layoutView!!.findViewById<RadioButton>(R.id.timerMeasure)
                ?.setOnCheckedChangeListener(onTimerCheckedChangeListener)

            layoutView!!.findViewById<RadioButton>(R.id.ecFirstRadioButton)
                ?.setOnCheckedChangeListener(onECCheckedChangeListener)
            layoutView!!.findViewById<RadioButton>(R.id.eoFirstRadioButton)
                ?.setOnCheckedChangeListener(onEOCheckedChangeListener)

            if(shareTabViewModel.ecFirst.value!!) layoutView!!.findViewById<RadioButton>(R.id.ecFirstRadioButton).isChecked = true
            else layoutView!!.findViewById<RadioButton>(R.id.eoFirstRadioButton).isChecked = true

            layoutView!!.findViewById<RadioButton>(R.id.infinityMeasure).isChecked =
                SharedPreferencesUtil.setMeasureType
            layoutView!!.findViewById<RadioButton>(R.id.timerMeasure).isChecked =
                !SharedPreferencesUtil.setMeasureType

            val timerVisibility = if (SharedPreferencesUtil.setMeasureType) View.GONE else View.VISIBLE
            timerLayout2.visibility = timerVisibility

            layoutView!!.findViewById<TextView>(R.id.confirm).setOnClickListener { confirm() }
            layoutView!!.findViewById<ImageView>(R.id.close)
                .setOnClickListener { if (isInit) dismiss() }

            timeInit(shareTabViewModel.eoTime.value!!, layoutView?.findViewById(R.id.measureEoMin), layoutView?.findViewById(R.id.measureEoSec1), layoutView?.findViewById(R.id.measureEoSec2))
            timeInit(shareTabViewModel.ecTime.value!!, layoutView?.findViewById(R.id.measureEcMin), layoutView?.findViewById(R.id.measureEcSec1), layoutView?.findViewById(R.id.measureEcSec2))

            layoutView!!.findViewById<CheckBox>(R.id.ecCheckbox).isChecked = shareTabViewModel.ecCheck.value!!
            layoutView!!.findViewById<CheckBox>(R.id.eoCheckbox).isChecked = shareTabViewModel.eoCheck.value!!

            layoutView!!.findViewById<MeterNumberPicker>(R.id.setNumberPicker).value = shareTabViewModel.intervalCount.value!!



            return dialog!!
        }

        private fun timeInit(time: Int, min: MeterNumberPicker?, sec1: MeterNumberPicker?, sec2: MeterNumberPicker?) {
            var mintTime = time / 60
            var sec = String.format("%02d", time - (mintTime * 60))
            var array = sec.split("")

            min?.value = mintTime
            sec1?.value = array[1].toInt()
            sec2?.value = array[2].toInt()
        }

        fun dismiss() {
            if (dialog!!.isShowing) dialog!!.dismiss()
        }

        private var onCheckedChangeListener =
            CompoundButton.OnCheckedChangeListener { compoundButton, b ->
                layoutView!!.findViewById<ImageView>(R.id.infinityMeasureIcon)?.isActivated = b
                if (b) {
                    timerLayout2.visibility = View.GONE
                }

            }
        private var onTimerCheckedChangeListener =
            CompoundButton.OnCheckedChangeListener { compoundButton, b ->
                layoutView!!.findViewById<ImageView>(R.id.timerSettingIcon)?.isActivated = b
                if (b) {
                    timerLayout2.visibility = View.VISIBLE
                }

            }

        private var onECCheckedChangeListener =
            CompoundButton.OnCheckedChangeListener { compoundButton, b ->
                layoutView!!.findViewById<ImageView>(R.id.ecFirstLayout)?.isActivated = b
            }

        private var onEOCheckedChangeListener =
            CompoundButton.OnCheckedChangeListener { compoundButton, b ->
                layoutView!!.findViewById<ImageView>(R.id.eoFirstRadioLayout)?.isActivated = b
            }

        fun confirm() {
            val layoutView = layoutView ?: return
            val ecFirst = layoutView.isEcFirstSelected()
            val isContinuous = layoutView.isInfinityMeasureSelected()
            SharedPreferencesUtil.setMeasureType = isContinuous

            if (isContinuous.not()) {
                if (!isEoOrEcCheckboxSelected(layoutView)) {
                    showToast(R.string.eeg_setting_ec_eo_error)
                    return
                }
                if (ecFirst) {
                    if (!layoutView.isEcCheckboxSelected()) {
                        showToast(R.string.ec_first)
                        return
                    }
                } else {
                    if (!layoutView.isEoCheckboxSelected()){
                        showToast(R.string.eo_first)
                        return
                    }
                }

                if (layoutView.findViewById<CheckBox>(R.id.eoCheckbox)?.isChecked == true) {
                    if(!checkEoMeasureTime()) return
                }
                if (layoutView.findViewById<CheckBox>(R.id.ecCheckbox)?.isChecked == true){
                    if(!checkEcMeasureTime()) return
                }

                shareTabViewModel.setEcCheck(layoutView.isEcCheckboxSelected())
                shareTabViewModel.setEoCheck(layoutView.isEoCheckboxSelected())

                val interval = layoutView.getIntervalCount()
                shareTabViewModel.setIntervalCount(interval)
                shareTabViewModel.timeClear()

                val eoMinLong = eoMin.toLong()
                val ecMinLong = ecMin.toLong()

                if (layoutView.isEcCheckboxSelected() && !layoutView.isEoCheckboxSelected()) {
                    shareTabViewModel.setTime(MeasureCycleUnit(Mode.EC, ecMin.toLong() * interval))
                } else if (!layoutView.isEcCheckboxSelected() && layoutView.isEoCheckboxSelected()) {
                    shareTabViewModel.setTime(MeasureCycleUnit(Mode.EO, eoMin.toLong() * interval))
                } else {
                    repeat(interval) {
                        if (ecFirst) {
                            if (layoutView.isEcCheckboxSelected()) {
                                shareTabViewModel.setTime(MeasureCycleUnit(Mode.EC, ecMinLong))
                            }
                            if (layoutView.isEoCheckboxSelected()) {
                                shareTabViewModel.setTime(MeasureCycleUnit(Mode.EO, eoMinLong))
                            }
                        } else {
                            if (layoutView.isEoCheckboxSelected()) {
                                shareTabViewModel.setTime(MeasureCycleUnit(Mode.EO, eoMinLong))
                            }
                            if (layoutView.isEcCheckboxSelected()) {
                                shareTabViewModel.setTime(MeasureCycleUnit(Mode.EC, ecMinLong))
                            }
                        }
                    }
                }
            }

            shareTabViewModel.setSettingTimeType(isContinuous)
            shareTabViewModel.setEcFirst(ecFirst)
            shareTabViewModel.confirm.value = true

            dismiss()
        }

        private fun isEoOrEcCheckboxSelected(layoutView: View): Boolean {
            return layoutView.isEoCheckboxSelected() || layoutView.isEcCheckboxSelected()
        }

        private fun View.isInfinityMeasureSelected(): Boolean {
            return findViewById<RadioButton>(R.id.infinityMeasure).isChecked
        }

        private fun View.isEcCheckboxSelected(): Boolean {
            return findViewById<CheckBox>(R.id.ecCheckbox).isChecked
        }

        private fun View.isEoCheckboxSelected(): Boolean {
            return findViewById<CheckBox>(R.id.eoCheckbox).isChecked
        }

        private fun View.getIntervalCount(): Int {
            return findViewById<MeterNumberPicker>(R.id.setNumberPicker).value
        }

        private fun View.isEcFirstSelected(): Boolean {
            return findViewById<RadioButton>(R.id.ecFirstRadioButton).isChecked
        }

        private fun showToast(messageId: Int) {
            Toast.makeText(context, messageId, Toast.LENGTH_SHORT).show()
        }
    }
}