package com.imedisync.isyncwave.view.therapyMenu.detail

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.AnimationDrawable
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.ListPopupWindow
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager

import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog.Builder.ICustomDialogEventListener
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.waveBatteryInfo
import com.imedisync.isyncwave.databinding.FragmentTherapyDetailBinding
import com.imedisync.isyncwave.model.brain.PbmArrayList
import com.imedisync.isyncwave.model.pbm.TherapyDetailData
import com.imedisync.isyncwave.model.pbm.TherapyNewModel
import com.imedisync.isyncwave.model.pbm.TherapyReservationModel
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveBatteryCallback
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.collections.set
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestResponseModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionStatusModel
import com.imedisync.isyncwave.view.therapyMenu.detail.adapter.PrescriptionSetLIstAdapter

/**
 * 근적외선 led 케어 화면
 */
class TherapyDetailFragment : BaseFragment(),  ObserverListener,
    WaveConnectionStatusListener, ConnectActivity.onKeyBackPressedListener {
    private lateinit var mBinding: FragmentTherapyDetailBinding
    private var therapyDetailData: TherapyDetailData? = null
    private var channelId: String? = null
    private var pbmBasic: String? = null
    private var mediaPlayer: MediaPlayer? = null
    private var mEndPopup: AlertDialog? = null
    private var mTimerValue = 0
    private var timerLeft: Long = 0
    private var requestTime: Long = 0 //흐른 시간
    private var mFreqValue = "0"
    private var mFreqInt = 0
    private var pbmStatus = false
    private var pbmCustom = false
    private var mTherapyID: String? = null
    private var pbmPause = true
    private val checkBox = arrayOfNulls<CheckBox>(19)
    var batteryFlag = false

    private lateinit var bgmSpinner: Array<String>
    private lateinit var modeSpinner: Array<String>

    var settingModePopupWindow: ListPopupWindow? = null
    var timePopupWindow: ListPopupWindow? = null
    var isBgm = false
    var isType = TherapyType.INIT
    var isPause = false
    var mBackPressPopup: AlertDialog? = null

    private val ble = BLEAdapter.sharedInstance()
    private var isBgmCheck: Boolean = false

    private var timerJob: Job? = null
    private var newMeasureFlag = false

   lateinit var timeDialog : AlertDialog.Builder
   lateinit var hzDialog : AlertDialog.Builder
   var therapyData = ""

    ////근적외선 led 케어 모드
    private var therapyMode : TherapyMode = TherapyMode.BASIC
    sealed class TherapyMode {
        object BASIC : TherapyMode() //직접선택
        object DOCTOR :TherapyMode() // 처방모드
    }

    enum class TherapyType {
        INIT,
        ING
    }

    var prescriptionList : List<TherapyReservationModel.ReservationDto> = emptyList()//처방 그룹 리스트
    var selectedPrescription : TherapyReservationModel.ReservationDto? =null//선택된 처방
    var selectedProtocolPosition : Int = 0//진행중인 치료 항목 내용.
    var mTherapyPrescriptionStatusModel : TherapyPrescriptionStatusModel? = null// status 저장 .




    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()

    }

    private fun init() {
        val context = context ?: return
        Global.currentSubTab = Global.SubTab.THERAPY
        Global.currentTab = Global.Tab.EEG
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        if (SharedPreferencesUtil.isTherapyGuide) mBinding.coachGroup.visibility = View.VISIBLE

        mediaPlayer = MediaPlayer.create(context, R.raw.pbm_bgm)
        mediaPlayer!!.isLooping = true

        bgmSpinner = arrayOf(
            getString(R.string.bgm_sub_1),
            getString(R.string.bgm_sub_2)
        )

        modeSpinner = arrayOf(
            getString(R.string.therapy_text_user_select),
            getString(R.string.therapy_text_user_doctor_doctor)
        )
        (context as ConnectActivity).setOnKeyBackPressedListener(this)
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))

        mBinding!!.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_ICON,
            TitleBarLayout.TITLE_BAR_CENTER_TITLE,
            TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null,
            //디버그용 표시
            if(BuildConfig.DEBUG_MODE) {getString(R.string.isync_therapy_title_text)+" (DEBUG MODE)"}
            else {getString(R.string.isync_therapy_title_text)}
            ,
            null
        )

        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.eegInfoTextview.text = String.format(
            requireContext().resources.getString(R.string.isync_eeg_pbm_information),
            mTimerValue
        )
        pbmBasic = "R" //getArguments().getString("pbm_basic", "B");

        val x = "<![CDATA[<font color=\\'#3ebcbd\\'>직접 모드</font>]]><![CDATA[<font color=\\'#ffffff\\'>의 경우, 주파수 및 시간 선택, \"<br>\"BGM을 선택 해 주셔야 합니다.</font>]]>"
        mBinding!!.coachMarkTimeText.text = Html.fromHtml(getString(R.string.therapy_hint_text_select_time), Html.FROM_HTML_MODE_LEGACY)
        mBinding!!.coachMarkStartText.text = Html.fromHtml(getString(R.string.therapy_hint_text_select_start), Html.FROM_HTML_MODE_LEGACY)
        mBinding!!.coachMarkAllText.text = Html.fromHtml(getString(R.string.therapy_hint_text_select_all), Html.FROM_HTML_MODE_LEGACY)

        setCheckBox()

        pbmCustom = true
        for (box in checkBox) box!!.isEnabled = true

        if(BLEAdapter.sharedInstance().deviceLikes == Constants.N100Device){
            checkGetBatteryStatus()
        }

        mBinding.bgmIcon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.selector_bgm_image_disable))
        mBinding.bgmButtonLayout.setOnClickListener {
            this.isBgmCheck = !this.isBgmCheck
            bgm(this.isBgmCheck)
        }

        timeDialog = AlertMessageDialog.Builder(context, object : ICustomDialogEventListener {
            override fun customDialogEvent(mData: String?) {
                val time = mData?.toInt() ?: return
                mBinding!!.eegInfoTextview.text = String.format(requireContext().resources.getString(R.string.isync_eeg_pbm_information),  time )
                if (mTimerValue != time) {
                    newMeasureFlag = true
                    requestTime = 0
                    timerLeft = 0
                }
                mTimerValue = time * 60
                mBinding!!.eegTimeButton.text = mData.toString() + " " + getString(R.string.therapy_hour)
                mBinding!!.timeLayout.isSelected = true
            }
        }).setTherapyLayoutView(LayoutInflater.from(context).inflate(R.layout.therapy_time_picker, null), 50, 1)
            .setTitle(getString(R.string.replay_eeg_signal_sub_title)).setPositiveDismiss(true)
            .setNegativeButton(R.string.common_0002, View.OnClickListener {})
            .setPositiveButton(R.string.common_0001, View.OnClickListener {}).setCancelable(false)

        hzDialog = AlertMessageDialog.Builder(context, object : ICustomDialogEventListener {
            override fun customDialogEvent(mData: String?) {
                var mTemp = mData!!.toInt()
                if (mFreqInt != mTemp) {
                    newMeasureFlag = true
                    requestTime = 0
                }
                mFreqInt = mTemp
                mFreqValue = if (mTemp < 16) {
                    "0" + Integer.toHexString(mTemp)
                } else {
                    Integer.toHexString(mTemp)
                }
                mBinding!!.eegFreqButton.text = getString(R.string.therapy_hz_text) + " " + mTemp + ""
                mBinding!!.selectHzLayout.isSelected = true
            }
        })
            .setTherapyLayoutView(LayoutInflater.from(context).inflate(R.layout.number_picker, null), 45, 1)
            .setTitle(getString(R.string.replay_eeg_signal_sub_title))
            .setPositiveDismiss(true)
            .setNegativeButton(R.string.common_0002, View.OnClickListener {
            })
            .setPositiveButton(R.string.common_0001, View.OnClickListener {
            })
            .setCancelable(false)


    }

    /**
     * 모드 선택 버튼 클릭 후 호출
     */
    public fun settingModeList(view: View?) {
        if (isAdded) {
            modeList()
        }
    }



    /**
     * 모드 선택 popupWindow.
     */
    private fun modeList() {
        mBinding.apply {
            imageViewDownArrow.animate().rotation(-180.0f).duration = 500

            //어두운 view
            val view  = View(context)
            view.setBackgroundColor(Color.BLACK)
            view.background.alpha = 130
            layoutRoot.addView(view)

            //처방 popupWindow
            settingModePopupWindow = setList(userSelectLayout, modeSpinner, userSelectLayout.width, userSelectLayout.height * 2)
            settingModePopupWindow.let {
                it!!.setOnItemClickListener { adapterView, view, position, l ->
                    selectModeTitle.text = modeSpinner[position]
                    when (position) {
                        0 -> {
                            setTherapyMode(TherapyMode.BASIC)
                        }
                        1 -> {
                            setTherapyMode(TherapyMode.DOCTOR)
                        }
                    }
                    it!!.dismiss()

                }
                it!!.setOnDismissListener {
                    imageViewDownArrow.animate().rotation(0.0f).duration = 500
                    layoutRoot.removeView(view)
                }
                it!!.show()
            }
        }
    }


    /**
     * 치료 모드 설정.
     */
    fun setTherapyMode(mode: TherapyMode){
        therapyMode = mode

        when(mode){
            TherapyMode.BASIC -> {
                changeInitState()
                setTherapyModeInit(TherapyMode.BASIC)

            }
            TherapyMode.DOCTOR -> {
                setTherapyModeInit(TherapyMode.DOCTOR)

            }
        }
    }


    /**
     * 치료 모드 설정.
     * init 만 따로 필요 할 듯 한데..개발중
     */
    private fun setTherapyModeInit(mode: TherapyMode){
        therapyMode = mode

        //UI변경
        mBinding.run {
            hzLayout.visibility = View.VISIBLE
            layoutPrescriptionInfomation.visibility = View.GONE
        }


        when(mode){
            TherapyMode.BASIC ->{
                mBinding.apply {
                    //layout
                    layoutElectrode.visibility = View.VISIBLE
                    selectPlaceLayout.visibility = View.VISIBLE
                    //button
                    buttonGroupSetting.visibility = View.GONE
                    selectHzLayout.visibility = View.VISIBLE
                    selectTimeLayout.visibility = View.VISIBLE

                    //string
                    selectModeTitle.text = modeSpinner[0]
                    eegInfoTextview.text = String.format(
                        resources.getString(R.string.isync_eeg_pbm_information),
                        mTimerValue
                    )

                    //image
                    layoutPrescriptionBrain.visibility = View.GONE
                    layoutPrescriptionBrainBlur.visibility = View.GONE
                    imageImpedanceBg.visibility = View.VISIBLE

                }
            }
            TherapyMode.DOCTOR -> {
                mBinding.apply {
                    //layout
                    layoutElectrode.visibility = if(BuildConfig.DEBUG_MODE)View.VISIBLE else View.GONE
                    selectPlaceLayout.visibility = View.GONE
                    //button
                    buttonGroupSetting.visibility = View.VISIBLE
                    selectHzLayout.visibility = View.GONE
                    selectTimeLayout.visibility = View.GONE

                    //string
                    selectModeTitle.text = modeSpinner[1]
                    eegInfoTextview.text = resources.getString(R.string.isync_eeg_pbm_information_mode_doctor)


                    //image
                    layoutPrescriptionBrainBlur.visibility = View.VISIBLE// 테라피모드 선택 화면 뒤에 있어야 해서 분리된 부분
                    layoutPrescriptionBrain.visibility = View.VISIBLE
                    imageImpedanceBg.visibility = View.GONE
                }
            }
        }
    }




    fun checkGetBatteryStatus() {
        mBinding!!.commonPopupTextContentLayout.visibility = View.VISIBLE
        startGetBatteryRemainInfoRead()
    }

    fun clickTimeValue(view: View?) {
        setTimeDataDialog()
    }

    /**
     * 처방 그룹 선택 다이얼로그 open
     */
    fun clickGroupValue(view: View?) {

        var list =  ArrayList<String>()
        for(prescription in prescriptionList){
            prescription.label?.let {
                list.add(it)
            }
        }


        val dialog = AlertMessageDialog.Builder(context, object : ICustomDialogEventListener {
            override fun customDialogEvent(mData: String?) {
                //처방그룹을 선택 후 케어 순서 화면 변경.
                if (mData != null) {
                    setPrescription(mData.toInt())
                }
            }
        })
            .setPickerStringLayoutView((LayoutInflater.from(context).inflate(R.layout.picker_prescription, null) ), list )
            .setNegativeButton(R.string.common_0002, View.OnClickListener {})
            .setPositiveButton(R.string.common_0001, View.OnClickListener {})
            .setCancelable(false)
        dialog.show()

    }



    private fun setList(clickView: View, resourceId: Array<String>, width: Int, height: Int): ListPopupWindow {
        val listPopupWindow = ListPopupWindow(requireContext())
        listPopupWindow!!.isModal = true
        listPopupWindow.width = width
        listPopupWindow.height = height + 10
        listPopupWindow.anchorView = clickView
        if (clickView == mBinding!!.userSelectLayout) {
            listPopupWindow.verticalOffset = CommonUtil.convertDpToPx(3f, requireContext())
            listPopupWindow.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_therapy_mode_dropdown_text, resourceId))
            listPopupWindow.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_cornor_therapy_15_radius))
        } else {
            listPopupWindow.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_therapy_dropdown_text, resourceId))
            listPopupWindow.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_center_grey_therapy_30_button))
        }

        return listPopupWindow
    }

    fun setCheckBox() {
        checkBox[0] = mBinding!!.channel01
        checkBox[1] = mBinding!!.channel02
        checkBox[2] = mBinding!!.channel03
        checkBox[3] = mBinding!!.channel04
        checkBox[4] = mBinding!!.channel05
        checkBox[5] = mBinding!!.channel06
        checkBox[6] = mBinding!!.channel07
        checkBox[7] = mBinding!!.channel08
        checkBox[8] = mBinding!!.channel09
        checkBox[9] = mBinding!!.channel10

        checkBox[10] = mBinding!!.channel11
        checkBox[11] = mBinding!!.channel12
        checkBox[12] = mBinding!!.channel13
        checkBox[13] = mBinding!!.channel14
        checkBox[14] = mBinding!!.channel15
        checkBox[15] = mBinding!!.channel16
        checkBox[16] = mBinding!!.channel17
        checkBox[17] = mBinding!!.channel18
        checkBox[18] = mBinding!!.channel19
    }

    fun setFreqPbm(view: View?) {
        setFreqDataDialog()
    }

    /**
     * PBM 시작
     */
    fun buttonStartPbm(view : View?) {
        val context = context ?: return
        when(therapyMode){
            TherapyMode.DOCTOR->
            {
                if(selectedPrescription == null){
                    CommonUtil.showToast(R.string.select_prescription_group)
                    return
                }

                if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000) {
                    CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
                    if(view == null ){//멀티 처방 프로토콜 2번 째 부터는 자동 시작.
                        //setPrescriptionProtocl(index) //todo: 이거 이상하닷

                        setTherapyDataValue()
                        if (pbmStatus) {
                            mBinding.pbmEnd.visibility = android.view.View.VISIBLE
                            startPbm()
                        }
                    }else{
                        NPMobileAlertDialog.Builder(context)
                            .setLayoutView(android.view.View.inflate(context, R.layout.dialog_common_popup, null))
                            .setTitle(R.string.common_0008)
                            .setMessage(Html.fromHtml(getString(R.string.check_mode_therapy_start_button), Html.FROM_HTML_MODE_LEGACY))
                            .setPositiveButton(R.string.common_0012, android.view.View.OnClickListener {
                            })
                            .setNegativeButton(R.string.select_product_package_type_button, android.view.View.OnClickListener {
                                setTherapyDataValue()
                                if (pbmStatus) {
                                    mBinding.pbmEnd.visibility = android.view.View.VISIBLE
                                    startPbm()
                                    requestTherapyNew()
                                }
                            }).show()
                    }
                }
            }

            TherapyMode.BASIC  ->
            {
                setTherapyDataValue()
                if (pbmStatus) {
                    mBinding.pbmEnd.visibility = android.view.View.VISIBLE
                    startPbm()
                    requestTherapyNew()
                }
            }
        }

        mBinding!!.bgmButtonLayout.isActivated = true
        mBinding!!.bgmButtonLayout.isSelected = false

        bgm(this.isBgmCheck)
    }

    fun showPauseToast(view : View?){
        if (requestTime < 1) return
        isPause = true
        Toast.makeText(context,  R.string.therapy_pause_toast, Toast.LENGTH_LONG).show()

        buttonPausePbm()
    }

    fun buttonPausePbm() {
        pbmPause = true

        if (therapyMode != TherapyMode.DOCTOR) buttonEnable(true)
        mBinding!!.pbmResume.visibility = View.VISIBLE
        mBinding!!.pbmPause.visibility = View.GONE
        requestTherapyStatus()
        stopTimer()
        if (mediaPlayer != null && isBgm) {
            if (mediaPlayer!!.isPlaying) {
                mediaPlayer!!.pause()
            }
        }
        stopAnimation()
        writePbmStopValue()
    }

    fun buttonResumePbm(view: View?) {
        if(setTherapyDataValue()){
            isPause = false
            val also = false.also { pbmPause = it }
            mBinding.pbmResume.visibility = View.GONE
            mBinding.pbmPause.visibility = View.VISIBLE
            Log.d("buttonResumePbm ", timerLeft.toString())

            drawTherapyCountDownTimer()
            if (mediaPlayer != null && isBgm) {
                if (!mediaPlayer!!.isPlaying) {
                    mediaPlayer!!.start()
                }
            }
            startAnimation()
            buttonEnable(false)

            if (newMeasureFlag) requestTherapyNew()
        }
    }

    fun stopPbm(view: View?) {
        val context = context ?: return
        if (requestTime < 1) return

        if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000) {
            if (!pbmPause) buttonPausePbm()
            CommonUtil.lastRealTime = SystemClock.elapsedRealtime()

            NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0008)
                .setMessage(R.string.ongoing_led_care_stop)
                .setPositiveButton(R.string.common_0012, View.OnClickListener {

                })
                .setNegativeButton(R.string.common_0011, View.OnClickListener {
                    isType = TherapyType.INIT

                    mBinding.pbmEnd.visibility = View.GONE
                    mBinding!!.userSelectLayout.isEnabled = true

                    mBinding.selectPlace.text = getString(R.string.select_all_text)
                    stopAnimation()
                    stopTimer()
                    requestTherapyStatus()

                    if (therapyMode != TherapyMode.DOCTOR) {
                        changeInitState()
                    }else{ //TherapyMode.DOCTOR
                        endPrescriptionProtocol()
                    }
                    mBinding.eegInfoTextview.visibility = View.VISIBLE
                    mBinding.remainTime.visibility = View.GONE
                    mBinding.pbmStart.visibility = View.VISIBLE

                    newMeasureFlag = true
                    requestTime = 0
                    timerLeft = 0

                    writePbmStopValue()
                    resetPbmSettingData()
                    pbmPause = true

                    this.isBgmCheck = false

                }).setOnDismissListener {
                    if (isType == TherapyType.ING){
                        if (!isPause) buttonResumePbm(mBinding.pbmResume)
                    }
                }.show()
        }
    }

    private fun startPbm() {
        //todo hana battery issue
        //startGetBatteryRemainInfoRead()
        pbmPause = false
        mBinding.pbmStart.visibility = View.GONE
        mBinding!!.pbmPause.visibility = View.VISIBLE
        mBinding!!.eegInfoTextview.visibility = View.INVISIBLE
        mBinding!!.remainTime.visibility = View.VISIBLE
        mBinding!!.userSelectLayout.isEnabled = false

        if (isBgm) mediaPlayer!!.start()

        drawTherapyCountDownTimer()
        startAnimation()
        pbmCustom = true

        buttonEnable(false)
        for (box in checkBox) box!!.isEnabled = false
    }
    private fun buttonEnable(boolean: Boolean) {
        for (box in checkBox) box!!.isEnabled = boolean
        mBinding!!.hzSelectLayout.isEnabled = boolean
        mBinding!!.timeLayout.isEnabled = boolean
    }

    /**
     * 센서 작동 on
     */
    private fun setTherapyDataValue() : Boolean {
        isType = TherapyType.ING

        var chG1 = ""
        var chG2 = ""
        var chG3 =""
        if (BLEAdapter.sharedInstance().deviceLikes == Constants.N100Device) {
            chG1 =
                ((if (mBinding!!.channel08.isChecked) "1" else "0") + (if (mBinding!!.channel07.isChecked) "1" else "0") + (if (mBinding!!.channel04.isChecked) "1" else "0") + (if (mBinding!!.channel05.isChecked) "1" else "0") + (if (mBinding!!.channel06.isChecked) "1" else "0") + (if (mBinding!!.channel01.isChecked) "1" else "0") + (if (mBinding!!.channel02.isChecked) "1" else "0") + if (mBinding!!.channel03.isChecked) "1" else "0")
            chG2 =
                ((if (mBinding!!.channel16.isChecked) "1" else "0") + (if (mBinding!!.channel15.isChecked) "1" else "0") + (if (mBinding!!.channel14.isChecked) "1" else "0") + (if (mBinding!!.channel13.isChecked) "1" else "0") + (if (mBinding!!.channel12.isChecked) "1" else "0") + (if (mBinding!!.channel11.isChecked) "1" else "0") + (if (mBinding!!.channel10.isChecked) "1" else "0") + if (mBinding!!.channel09.isChecked) "1" else "0")
            chG3 =
                ("00000" + (if (mBinding!!.channel19.isChecked) "1" else "0") + (if (mBinding!!.channel18.isChecked) "1" else "0") + if (mBinding!!.channel17.isChecked) "1" else "0")

        }
        else {//
            chG1 = ((if (mBinding!!.channel03.isChecked) "1" else "0")  //f4
                    + (if (mBinding!!.channel10.isChecked) "1" else "0")  //fp2
                    + (if (mBinding!!.channel11.isChecked) "1" else "0") //f8
                    + (if (mBinding!!.channel16.isChecked) "1" else "0")  //t3

                    + (if (mBinding!!.channel17.isChecked) "1" else "0")  //t5
                    + (if (mBinding!!.channel15.isChecked) "1" else "0")  //o1
                    + (if (mBinding!!.channel19.isChecked) "1" else "0") //f7
                    + (if (mBinding!!.channel18.isChecked) "1" else "0") //fp1
                    )

            chG2 = ((if (mBinding!!.channel13.isChecked) "1" else "0") //cz
                    + (if (mBinding!!.channel01.isChecked) "1" else "0") //f3
                    + (if (mBinding!!.channel02.isChecked) "1" else "0") //fz
                    + (if (mBinding!!.channel09.isChecked) "1" else "0") //o2

                    + (if (mBinding!!.channel08.isChecked) "1" else "0") //t6
                    + (if (mBinding!!.channel06.isChecked) "1" else "0") //p4
                    + (if (mBinding!!.channel12.isChecked) "1" else "0") //c4
                    + (if (mBinding!!.channel07.isChecked) "1" else "0") //t4
                    )

            chG3 = ("00000" + (if (mBinding!!.channel04.isChecked) "1" else "0") //p3
                    + (if (mBinding!!.channel05.isChecked) "1" else "0") //pz
                    + (if (mBinding!!.channel14.isChecked) "1" else "0") //c3
                    )
        }


        val string =
            CommonUtil.binaryToHex(chG1) + CommonUtil.binaryToHex(chG2) + CommonUtil.binaryToHex(chG3)
        Log.d("data", "$chG1 $chG2 $chG3")

        //직접 선택만 센서 선택 안하면 실행하는 부분.
        when(therapyMode){
            TherapyMode.DOCTOR -> {
            }
            TherapyMode.BASIC -> {
                if (chG1 + chG2 + chG3 == "000000000000000000000000") {
                    CommonUtil.setErrorMessageDialog(context,
                        getString(R.string.common_0008),
                        getString(R.string.therapy_select_text_area)
                    )
                    return false
                }
            }
        }
        if (mFreqValue == "0") {
            CommonUtil.setErrorMessageDialog(
                context,
                getString(R.string.common_0008),
                getString(R.string.therapy_select_text_time)
            )
            return false
        }

        if (mTimerValue == 0) {
            CommonUtil.setErrorMessageDialog(
                context,
                getString(R.string.common_0008),
                getString(R.string.therapy_select_time_message)
            )
            return false
        }

        pbmStatus = true
        val newTherapyData = (PbmArrayList.onOffList["start"]
            .toString() + string
                + mFreqValue //"03" //PbmArrayList.frequencyTime.get(therapyDetailData.getResult().getData().getFrequency())
                + "32" //duty 50 고정
                )

        if(therapyData != newTherapyData){
            newMeasureFlag = true
            therapyData = newTherapyData
            requestTime = 0
        }

        writePbmValue(newTherapyData)
        return true
    }

    /**
     * 타이머 작동 부분
     */
    private fun drawTherapyCountDownTimer() {
        val context = context ?: return
        var mTimeSet: Long = 0
        mTimeSet = if (timerLeft > 0) timerLeft
        else (mTimerValue * 60).toLong()
        mBinding.eegRemainTime.text = "${(mTimeSet / 60).toString().padStart(2, '0')}:${(mTimeSet % 60).toString().padStart(2, '0')}"

        if (mTimeSet > 0) {
            startCounter(mTimeSet, ticker = {
                requestTime++
                Log.d("requestTime", requestTime.toString())
                timerLeft = it
                mBinding.eegRemainTime.text = "${(timerLeft / 60).toString().padStart(2, '0')}:${
                    (timerLeft % 60).toString().padStart(2, '0')
                }"
            }, onFinished = {
                isType = TherapyType.INIT
                isPause = false
                mBinding.selectPlace.text = getString(R.string.select_all_text)
                stopAnimation()
                requestTherapyStatus()

                if (therapyMode != TherapyMode.DOCTOR) changeInitState()
                mBinding.eegInfoTextview.visibility = View.VISIBLE
                mBinding.remainTime.visibility = View.GONE
                mBinding.pbmStart.visibility = View.VISIBLE
                writePbmStopValue()
                resetPbmSettingData()

                mBinding.pbmEnd.visibility = View.GONE
                this.isBgmCheck = false
                pbmPause = true

            })
        }
    }

    /**
     * 처방모드 완료 후 초기화 부분
     */
    fun endPrescriptionProtocol(){
        setTherapyModeInit(TherapyMode.DOCTOR)
        //멀티 처방 초기화
        selectedPrescription = null
        selectedProtocolPosition = 0
        for (box in checkBox) box!!.isChecked = false
    }


    private fun startCounter(
        timeInSec: Long,
        ticker: (timeLeft: Long) -> Unit,
        onFinished: () -> Unit
    ) {
        var timer = timeInSec
        timerJob = CoroutineScope(Job() + Dispatchers.Main).launch {
            while (timer > 0) {
                delay(1000)
                timer--
                ticker.invoke(timer)
                if (timer.toInt() == 0) {
                    onFinished.invoke()
                }
            }
        }
    }

    fun resetPbmSettingData() {
        if (isAdded) {
            mBinding.pbmStart.visibility = View.VISIBLE
            mBinding.pbmPause.visibility = View.GONE
            mBinding.pbmResume.visibility = View.GONE
            if (isBgm && mediaPlayer != null) mediaPlayer!!.pause()
            clearAnimation()
            if (therapyMode != TherapyMode.DOCTOR) {
                for (box in checkBox) {
                    box?.isEnabled = true
                    box?.isChecked = false
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    fun startAnimation() {
        for (box in checkBox) {
            if (box!!.isChecked) {
                box.startAnimation(AnimationUtils.loadAnimation(context, R.anim.blink_ani))
            }
        }

        when(therapyMode){
            TherapyMode.DOCTOR -> {
                mBinding?.run {
//                    imagePrescriptionBrainAni.startAnimation(AnimationUtils.loadAnimation(context, R.anim.blink_ani))
                    val animationDrawable = imagePrescriptionBrainAni.drawable as AnimationDrawable
                    animationDrawable.isOneShot = false
                    animationDrawable.start()
                }
            }
            TherapyMode.BASIC -> {
            }
        }
    }

    fun stopAnimation() {
        for (box in checkBox) {
            if (box!!.isChecked) box.clearAnimation()
        }

        when(therapyMode){
            TherapyMode.DOCTOR -> {
                mBinding?.run {
                    val animationDrawable = imagePrescriptionBrainAni.drawable as AnimationDrawable
                    animationDrawable.stop()
                }
            }
            TherapyMode.BASIC -> {
            }
        }
    }


    fun clearAnimation() {
        for (box in checkBox) {
            if (box!!.isChecked) box.clearAnimation()
        }

        when(therapyMode){
            TherapyMode.DOCTOR -> {
                mBinding?.run {
                    val animationDrawable = imagePrescriptionBrainAni.drawable as AnimationDrawable
                    animationDrawable.stop()
                    animationDrawable.selectDrawable(0)
                }
            }
            TherapyMode.BASIC -> {
            }
        }
    }

    private fun batteryDisplayData(level: Int) {
        mBinding!!.commonPopupTextContentLayout.visibility = View.GONE

        batteryFlag = false

        mBinding!!.titleBarLayout.setLeftIcon(level.toString(), 1)
        waveBatteryInfo = level
    }


    private fun showBatteryMessage() {
        NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
            .setTitle(R.string.common_0008)
            .setMessage(R.string.row_battery_message)
            .setPositiveButton(R.string.common_0007, View.OnClickListener {
                (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
                (context as ConnectActivity?)!!.onBackPressed()
            }).show()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume registerReceiver")
        ble.addStatusListener(this)
    }

    override fun onPause() {
        super.onPause()
        //        getContext().unregisterReceiver(mGattUpdateReceiver);
        if (!pbmPause && !mBinding!!.pbmStart.isVisible) buttonPausePbm()
        ble.removeListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
        writePbmStopValue()
        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
    }

    override fun onDestroyView() {
        if (mediaPlayer != null && isBgm) {
            mediaPlayer!!.release()
            mediaPlayer = null
        }
        super.onDestroyView()
    }



    /**
     * 처방 선택 후 작업.
     */
    fun setPrescription(index : Int) {
        mBinding.run {
            prescriptionList.let { prescriptionList ->
                selectedPrescription = prescriptionList.get(index)

                //프로토콜 리스트 UI 적용
                context?.let {
                    val adapter = PrescriptionSetLIstAdapter(it, selectedPrescription!!.dataList , selectedProtocolPosition)
                    recyclerviewPrescriptionList.adapter = adapter
                    recyclerviewPrescriptionList.layoutManager = LinearLayoutManager(it)
                }
                hzLayout.visibility = View.GONE
                layoutPrescriptionInfomation.visibility = View.VISIBLE
                textViewPrescriptionTitle.text = selectedPrescription!!.label

                setPrescriptionProtocl(selectedProtocolPosition)

            }
        }
    }

    /**
     * 처방 protocol 설정.
     */
    fun setPrescriptionProtocl(index : Int) {


        val reservationData = selectedPrescription?.dataList?.get(index)
        if (reservationData != null) {

            mBinding?.run {
                (recyclerviewPrescriptionList.adapter as PrescriptionSetLIstAdapter).setSelectedProtocolPosition(index)
                recyclerviewPrescriptionList.adapter?.notifyDataSetChanged()
            }

            mBinding!!.channel18.isChecked = reservationData!!.fp1.equals("Y")
            mBinding!!.channel10.isChecked = reservationData!!.fp2.equals("Y")
            mBinding!!.channel19.isChecked = reservationData!!.f7.equals("Y")
            mBinding!!.channel01.isChecked = reservationData!!.f3.equals("Y")
            mBinding!!.channel02.isChecked = reservationData!!.fz.equals("Y")
            mBinding!!.channel03.isChecked = reservationData!!.f4.equals("Y")
            mBinding!!.channel11.isChecked = reservationData!!.f8.equals("Y")
            mBinding!!.channel16.isChecked = reservationData!!.t3.equals("Y")
            mBinding!!.channel14.isChecked = reservationData!!.c3.equals("Y")
            mBinding!!.channel13.isChecked = reservationData!!.cz.equals("Y")
            mBinding!!.channel12.isChecked = reservationData!!.c4.equals("Y")
            mBinding!!.channel07.isChecked = reservationData!!.t4.equals("Y")
            mBinding!!.channel17.isChecked = reservationData!!.t5.equals("Y")
            mBinding!!.channel04.isChecked = reservationData!!.p3.equals("Y")
            mBinding!!.channel05.isChecked = reservationData!!.pz.equals("Y")
            mBinding!!.channel06.isChecked = reservationData!!.p4.equals("Y")
            mBinding!!.channel08.isChecked = reservationData!!.t6.equals("Y")
            mBinding!!.channel15.isChecked = reservationData!!.o1.equals("Y")
            mBinding!!.channel09.isChecked = reservationData!!.o2.equals("Y")

            mBinding!!.eegFreqButton.text =
                getString(R.string.therapy_hz_text) + " " + reservationData!!.frequency + ""

            mFreqInt =
                if (reservationData!!.frequency!! > 46) 45 else reservationData!!.frequency!!
            mFreqValue = if (reservationData!!.frequency!! < 16) {
                "0" + Integer.toHexString(mFreqInt)
            } else {
                Integer.toHexString(mFreqInt)
            }
            //db에 직접 데이타 넣었을 경우  안들어갈 수 있음.
            if(BuildConfig.DEBUG_MODE){
                if(reservationData!!.settingTime==0){
                    reservationData!!.settingTime=60
                }
                if(mFreqValue == "00" ){
                    reservationData!!.frequency=1
                    mFreqValue = "01"
                }
            }

            mTimerValue = (reservationData!!.settingTime!! / 60)

//                mBinding!!.eegInfoTextview.text = String.format(
//                    resources.getString(R.string.isync_eeg_pbm_information),
//                    mTimerValue
//                )
            mBinding!!.eegTimeButton.text =
                mTimerValue.toString() + " " + getString(R.string.therapy_minute)
            mBinding!!.selectHzLayout.isSelected = true

            for (box in checkBox) box!!.isEnabled = false

            buttonEnable(false)
            mBinding!!.timeLayout.isSelected = true
        }
    }



    /**
     * /api/therapy/v2/request
     */
    private fun requestTherapyNew() {
        when(therapyMode){
            TherapyMode.BASIC -> {
                val mChannelList: MutableMap<String?, Any?> = HashMap()
                mChannelList["fp1"] = if (mBinding!!.channel18.isChecked) "Y" else "N"
                mChannelList["fp2"] = if (mBinding!!.channel10.isChecked) "Y" else "N"
                mChannelList["f7"] = if (mBinding!!.channel19.isChecked) "Y" else "N"
                mChannelList["f4"] = if (mBinding!!.channel03.isChecked) "Y" else "N"
                mChannelList["fz"] = if (mBinding!!.channel02.isChecked) "Y" else "N"
                mChannelList["f3"] = if (mBinding!!.channel01.isChecked) "Y" else "N"
                mChannelList["f8"] = if (mBinding!!.channel11.isChecked) "Y" else "N"
                mChannelList["t3"] = if (mBinding!!.channel16.isChecked) "Y" else "N"
                mChannelList["c3"] = if (mBinding!!.channel14.isChecked) "Y" else "N"
                mChannelList["cz"] = if (mBinding!!.channel13.isChecked) "Y" else "N"
                mChannelList["c4"] = if (mBinding!!.channel12.isChecked) "Y" else "N"
                mChannelList["t4"] = if (mBinding!!.channel07.isChecked) "Y" else "N"
                mChannelList["t5"] = if (mBinding!!.channel17.isChecked) "Y" else "N"
                mChannelList["p3"] = if (mBinding!!.channel04.isChecked) "Y" else "N"
                mChannelList["pz"] = if (mBinding!!.channel05.isChecked) "Y" else "N"
                mChannelList["p4"] = if (mBinding!!.channel06.isChecked) "Y" else "N"
                mChannelList["t6"] = if (mBinding!!.channel08.isChecked) "Y" else "N"
                mChannelList["o1"] = if (mBinding!!.channel15.isChecked) "Y" else "N"
                mChannelList["o2"] = if (mBinding!!.channel09.isChecked) "Y" else "N"

            }
            TherapyMode.DOCTOR -> {

                val therapyPrescriptionRequestModel = TherapyPrescriptionRequestModel()

                selectedPrescription?.let { selectedPrescription ->
                    therapyPrescriptionRequestModel.dataset = selectedPrescription.dataList
                    therapyPrescriptionRequestModel.recommender = "DOCTOR"
                    therapyPrescriptionRequestModel.therapyMode = "PRESCRIPTION"
                    therapyPrescriptionRequestModel.reservationGroupId =
                        selectedPrescription.id?.toInt()
                    therapyPrescriptionRequestModel.uid = selectedPrescription.uid
                    therapyPrescriptionRequestModel.uuid = selectedPrescription.uuid
                }

            }
        }
        newMeasureFlag = false
    }

    private fun requestTherapyStatus() {

        val status =
            if (timerLeft.toInt() == 0) Constants.RESULT_SUCCESS else Constants.RESULT_ERROR

        val time = requestTime.toInt()


        when(therapyMode){
            TherapyMode.BASIC -> {

            }
            TherapyMode.DOCTOR -> {

                mTherapyPrescriptionStatusModel?.let {

                    it.uid = SharedPreferencesUtil.subDoctorUID


                    var tempTherapyPrescriptionStatusModel = TherapyPrescriptionStatusModel()

                    tempTherapyPrescriptionStatusModel.therapyGroupId = it.therapyGroupId
                    tempTherapyPrescriptionStatusModel.therapyMode = it.therapyMode
                    tempTherapyPrescriptionStatusModel.uid = it.uid

                    //보내는 데이타에 status List 값을 세팅.
                    for (index  in 0..selectedProtocolPosition) {
                        if(selectedProtocolPosition == index){
                            var protocol = it.statusList.get(index)
                            protocol.status = status
                            protocol.therapyTime = time

                            tempTherapyPrescriptionStatusModel.statusList.add(protocol)
                        }else{
                            tempTherapyPrescriptionStatusModel.statusList.add(it.statusList.get(index))
                        }
                    }

                }
            }
        }
    }

    private fun writePbmStopValue() {
        val therapyData = "00"
        writePbmValue(therapyData)
    }

    private fun writePbmValue(pbmData: String) {
        ble.nirLEDCare(pbmData)
    }


    fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4)
                    + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }

    private fun startGetBatteryRemainInfoRead() {
        batteryFlag = true
        Handler(Looper.getMainLooper()).postDelayed({
            mBinding!!.commonPopupTextContentLayout.visibility = View.GONE
        }, 3000)
        ble.batteryStatus(object : WaveBatteryCallback {
            override fun onBatteryLevel(level: Int?): Boolean {
                level ?: return true
                batteryDisplayData(level)
                batteryFlag = false
                return batteryFlag
            }
        })
    }


    override fun update(objects: Array<Any>) {
        pbmCustom = true
        for (box in checkBox) box!!.isEnabled = true
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    private fun setTimeDataDialog() {
        val time = if (mTimerValue == 0) 1 else mTimerValue
        (timeDialog as AlertMessageDialog.Builder).pickerValue(time)
        timeDialog.show()
    }

    private fun setFreqDataDialog() {
        val freq = if (mFreqInt == 0) 1 else mFreqInt
        (hzDialog as AlertMessageDialog.Builder).pickerValue(freq)
        hzDialog.show()
    }

    private fun showTherapyEndPopup() {
        try {
            mEndPopup = NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0008)
                .setMessage(R.string.therapy_backpress_complete)
                .setPositiveButton(R.string.common_0012, View.OnClickListener {
                    if (therapyMode != TherapyMode.DOCTOR) changeInitState()
                    mBinding.userSelectLayout.isEnabled = true
                    mEndPopup!!.dismiss()
//                        mBinding!!s.commonPopupTextContentLayout.visibility = View.VISIBLE
//                        checkGetBatteryStatus()
                })
                .setNegativeButton(R.string.common_0011, View.OnClickListener {
                    mEndPopup!!.dismiss()
                    (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
                    (context as ConnectActivity?)!!.finish()
                }).show()
        } catch (e: NullPointerException) {
        }
    }


    private fun changeInitState() {
        mTimerValue = 0
        mFreqInt = 0

        mFreqValue = "0"

        mBinding.eegFreqButton.text = getString(R.string.therapy_fragment_hz_text)
        mBinding.eegTimeButton.text = getString(R.string.therapy_select_time)
//        mBinding.bgmText.text = getString(R.string.bgm_title)

        mBinding!!.selectHzLayout.isSelected = false
        mBinding!!.selectHzLayout.isEnabled = false

        mBinding!!.selectTimeLayout.isActivated = false
        mBinding!!.selectTimeLayout.isSelected = false
        mBinding!!.timeLayout.isSelected = false

        mBinding!!.eegInfoTextview.visibility = View.VISIBLE
        mBinding!!.remainTime.visibility = View.GONE
        mBinding.userSelectLayout.isEnabled = true

        buttonEnable(true)
        for (box in checkBox) box!!.isChecked = false
        for (box in checkBox) box!!.isEnabled = true

        mBinding!!.eegInfoTextview.text = String.format(
            resources.getString(R.string.isync_eeg_pbm_information),
            0
        )
        this.isBgmCheck = false

    }

    companion object {
        private val TAG = TherapyDetailFragment::class.java.simpleName
    }

    override fun onBackPressed() {
        if (!mBinding.pbmStart.isVisible && requestTime < 1) return

        if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000 || mBackPressPopup == null) {
            CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
            if (!pbmPause) buttonPausePbm()
            val message =
                if (mBinding.pbmStart.isVisible) getString(R.string.therapy_backpress_befor_start) else getString(
                    R.string.ongoing_led_care_end
                )

            mBackPressPopup = NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0008)
                .setMessage(message)
                .setPositiveButton(R.string.common_0012, View.OnClickListener {

                })
                .setNegativeButton(R.string.common_0011, View.OnClickListener {
                    if (mTherapyID != null && requestTime > 0) requestTherapyStatus()

                    (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
                    (context as ConnectActivity?)!!.finish()
                })
                .setOnDismissListener {
                    if (isType == TherapyType.ING) {
                        if (!isPause) buttonResumePbm(mBinding.pbmResume)
                    }
                }.show()
        }
    }

    fun hideGuide(view: View) {
        if (mBinding.coachCheckBox.isChecked) SharedPreferencesUtil.isTherapyGuide = false
        mBinding!!.coachGroup.visibility = View.GONE
    }

    override fun forcePause() {
    }

    fun selectAllPlace(view: View?) {
        if (therapyMode == TherapyMode.BASIC) {
            if (mBinding!!.channel01.isEnabled) {
                if (mBinding!!.selectPlace.text.equals(getString(R.string.select_all_text))) {
                    mBinding!!.selectPlace.setText(getString(R.string.select_cancle_all_text))
                    for (box in checkBox) {
                        box!!.isChecked = true
                    }
                } else {
                    mBinding!!.selectPlace.setText(getString(R.string.select_all_text))
                    for (box in checkBox) {
                        box!!.isChecked = false
                    }
                }
            }
        }
    }

    fun therapyNeverCheckMark(view: View?) {
        Log.d(
            "mBinding.coachCheckBox.isChecked",
            "ischeck" + mBinding.coachCheckBox.isChecked.toString()
        )
        mBinding.coachCheckBox.isChecked = !mBinding.coachCheckBox.isChecked
        Log.d(
            "mBinding.coachCheckBox.isChecked",
            "ischeck change" + mBinding.coachCheckBox.isChecked.toString()
        )

    }

    // WaveConnectionStatusListener

    override fun onDisconnected() {
        if (!pbmPause && !mBinding!!.pbmStart.isVisible) buttonPausePbm()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding =
            DataBindingUtil.inflate(
                inflater,
                R.layout.fragment_therapy_detail,
                container,
                false
            )
        mBinding!!.setFragment(this)

        return mBinding!!.getRoot()
    }


    /**
     * 배경음악 관련
     */
    fun bgm(boolean: Boolean) {
        val context = context ?: return
        mBinding!!.bgmButtonLayout.isSelected = boolean

        if (boolean) {
            if (!mediaPlayer!!.isPlaying && !pbmPause)
                mediaPlayer!!.start()

            mBinding.bgmRadio.text = getString(R.string.bgm_sub_2)
            mBinding.bgmIcon.setImageDrawable(
                ContextCompat.getDrawable(
                    context,
                    R.drawable.selector_bgm_play_image
                )
            )
            mBinding.bgmRadio.setTextColor(ContextCompat.getColor(context, R.color.white))

        } else {
            if (mediaPlayer!!.isPlaying && !pbmPause) mediaPlayer!!.pause()

            mBinding.bgmRadio.text = getString(R.string.bgm_sub_1)
            mBinding.bgmIcon.setImageDrawable(
                ContextCompat.getDrawable(
                    context,
                    R.drawable.selector_bgm_image_disable
                )
            )
            mBinding.bgmRadio.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.color_748a9d
                )
            )

        }
        isBgm = boolean
    }

    fun clickBgmValue(view: View?) {
        bgmList()
        mBinding!!.bgmButtonLayout.isSelected = true
        mBinding!!.bgmButtonLayout.isActivated = false
    }

    private fun bgmList() {

    }

}