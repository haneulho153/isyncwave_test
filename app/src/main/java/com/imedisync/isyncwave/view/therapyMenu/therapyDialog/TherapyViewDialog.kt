package com.imedisync.isyncwave.view.therapyMenu.therapyDialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.TherapyViewDialogBinding
import com.imedisync.isyncwave.model.pbm.TherapyDataModel
import com.imedisync.isyncwave.model.result.ImpedanceResultModel

class TherapyViewDialog : Dialog {
    private var mBinding: TherapyViewDialogBinding? = null
    private var mContext: Context
    private var mData: ImpedanceResultModel? = null
    private var therapyDataModel = TherapyDataModel()
    private var mPosition = 0

    constructor(context: Context) : super(context) {
        mContext = context
    }

    constructor(context: Context, therapyDataModel: TherapyDataModel) : super(context) {
        mContext = context
        this.therapyDataModel = therapyDataModel
    }

    constructor(context: Context, mModel: ImpedanceResultModel?) : super(context) {
        mContext = context
        mData = mModel
    }

    //---------------------------------------------------------------------------------------------
    // Override methods
    //---------------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.therapy_view_dialog, null, false)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        mBinding!!.setDialog(this)
        setContentView(mBinding!!.getRoot())
        setCanceledOnTouchOutside(false)
        init()
    }

    fun onClick(view : View){
        when(view.id){
            R.id.layout_moveLeft->{
                therapyDataModel.data?.run {
                    if(mPosition > 0){
                        mPosition--
                        init()
                    }
                }
            }
            R.id.layout_moveRight-> {
                therapyDataModel.data?.run {
                    if(mPosition < dataList.size-1){
                        mPosition++
                        init()
                    }
                }
            }
        }
    }

    fun init() {
        if (mData != null) {
            mBinding!!.channel01.text = Integer.toString(mData!!.data!!.fp1)
            mBinding!!.channel02.text = Integer.toString(mData!!.data!!.fp2)
            mBinding!!.channel03.text = Integer.toString(mData!!.data!!.f7)
            mBinding!!.channel04.text = Integer.toString(mData!!.data!!.f3)
            mBinding!!.channel05.text = Integer.toString(mData!!.data!!.fz)
            mBinding!!.channel06.text = Integer.toString(mData!!.data!!.f4)
            mBinding!!.channel07.text = Integer.toString(mData!!.data!!.f8)

            mBinding!!.channel08.text = Integer.toString(mData!!.data!!.t3)
            mBinding!!.channel09.text = Integer.toString(mData!!.data!!.c3)
            mBinding!!.channel10.text = Integer.toString(mData!!.data!!.cz)
            mBinding!!.channel11.text = Integer.toString(mData!!.data!!.c4)
            mBinding!!.channel12.text = Integer.toString(mData!!.data!!.t4)
            mBinding!!.channel13.text = Integer.toString(mData!!.data!!.t5)
            mBinding!!.channel14.text = Integer.toString(mData!!.data!!.p3)
            mBinding!!.channel15.text = Integer.toString(mData!!.data!!.pz)
            mBinding!!.channel16.text = Integer.toString(mData!!.data!!.p4)
            mBinding!!.channel17.text = Integer.toString(mData!!.data!!.t6)
            mBinding!!.channel18.text = Integer.toString(mData!!.data!!.o1)
            mBinding!!.channel19.text = Integer.toString(mData!!.data!!.o2)
        }

        if (therapyDataModel.data != null) {

            therapyDataModel.data?.run {
                var pbmData = dataList[mPosition]
                mBinding?.run {

                    if(dataList.size > 1){
                        when (mPosition) {
                            0 -> {
                                layoutMoveLeft.visibility = View.GONE
                                layoutMoveRight.visibility = View.VISIBLE
                            }
                            dataList.size - 1 -> {
                                layoutMoveLeft.visibility = View.VISIBLE
                                layoutMoveRight.visibility = View.GONE
                            }
                            else -> {
                                layoutMoveLeft.visibility = View.VISIBLE
                                layoutMoveRight.visibility = View.VISIBLE
                            }
                        }
                    }else {
                        layoutMoveLeft.visibility = View.GONE
                        layoutMoveRight.visibility = View.GONE
                    }

                    channel01.isChecked = if (pbmData.fp1 == "Y") true else false
                    channel02.isChecked = if (pbmData.fp2 == "Y") true else false
                    channel03.isChecked = if (pbmData.f7 == "Y") true else false
                    channel04.isChecked = if (pbmData.f3 == "Y") true else false
                    channel05.isChecked = if (pbmData.fz == "Y") true else false
                    channel06.isChecked = if (pbmData.f4 == "Y") true else false
                    channel07.isChecked = if (pbmData.f8 == "Y") true else false
                    channel08.isChecked = if (pbmData.t3 == "Y") true else false
                    channel09.isChecked = if (pbmData.c3 == "Y") true else false
                    channel10.isChecked = if (pbmData.cz == "Y") true else false
                    channel11.isChecked = if (pbmData.c4 == "Y") true else false
                    channel12.isChecked = if (pbmData.t4 == "Y") true else false
                    channel13.isChecked = if (pbmData.t5 == "Y") true else false
                    channel14.isChecked = if (pbmData.p3 == "Y") true else false
                    channel15.isChecked = if (pbmData.pz == "Y") true else false
                    channel16.isChecked = if (pbmData.p4 == "Y") true else false
                    channel17.isChecked = if (pbmData.t6 == "Y") true else false
                    channel18.isChecked = if (pbmData.o1 == "Y") true else false
                    channel19.isChecked = if (pbmData.o2 == "Y") true else false

                    //권장시간
                    if (pbmData.settingTime < 60) {
                        therapyDoctorTimeText.setText(Integer.toString(pbmData.settingTime) + mContext.getString(R.string.therapy_second))
                    } else {
                        if (pbmData.settingTime % 60 == 0) {
                            therapyDoctorTimeText.setText(Integer.toString(pbmData.settingTime / 60) + mContext.getString(R.string.therapy_minute))
                        } else {
                            therapyDoctorTimeText.text = (pbmData.settingTime / 60).toString() + mContext.getString(R.string.therapy_minute) + " " + pbmData.settingTime % 60 + mContext.getString(R.string.therapy_second)
                        }
                    }

                    //진행시간
                    if (pbmData.therapyTime < 60) {
                        therapyTimeText.setText(Integer.toString(pbmData.therapyTime) + mContext.getString(R.string.therapy_second))
                    } else {
                        if (pbmData.therapyTime % 60 == 0) {
                            therapyTimeText.setText(Integer.toString(pbmData.therapyTime / 60) + mContext.getString(R.string.therapy_minute))
                        } else {
                            therapyTimeText.text = (pbmData.therapyTime / 60).toString() + mContext.getString(R.string.therapy_minute) + " " + pbmData.therapyTime % 60 + mContext.getString(R.string.therapy_second)
                        }
                    }
                    //의사 이름
                    val lang = CommonUtil.userLocale.language
                    if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                        therapySupervisorText.text = lastName + " " + firstName
                    } else {
                        therapySupervisorText.text = firstName + " " + lastName
                    }
                    therapyHzrText.setText(Integer.toString(pbmData.frequency) + "Hz")
                    lastTherapyDateText.text = CommonUtil.changeLocalDate(
                        careDate,
                        "YYYY-MM-dd"
                    ) + "." + CommonUtil.changeLocalDate(careDate, "HH:mm")
                }
            }
        }
    }

    fun close(view: View?) {
        dismiss()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
    }
}