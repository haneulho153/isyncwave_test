package com.imedisync.isyncwave.view.bluetooth.impedance

import android.app.AlertDialog
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.CommonProgress
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentImpedanceCheckBinding
import com.imedisync.isyncwave.model.bluetooth.BluetoothImpedanceResponseModel
import com.imedisync.isyncwave.model.bluetooth.BluetoothImpedanceResponseModel.StatusMode
import com.imedisync.isyncwave.model.myInfo.UserDiseaseInfo
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.Channel
import com.imedisync.isyncwave.signal.device.WaveBatteryCallback
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.signal.device.WaveImpedanceCallback
import com.imedisync.isyncwave.signal.models.ImpedanceModel
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.eeg.BleEEGCheckV2Fragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.Serializable
import java.util.*
import kotlin.collections.ArrayList

class BleImpedanceCheckFragment : BaseFragment(), ConnectActivity.onKeyBackPressedListener,
WaveConnectionStatusListener {
    private var mBinding: FragmentImpedanceCheckBinding? = null
    private val mChannelImpedanceValue = arrayOfNulls<BluetoothImpedanceResponseModel>(19)
    private val mMotorImpedanceValue = arrayOfNulls<BluetoothImpedanceResponseModel>(19)
    private var mDeviceName: String? = null
    private var mDeviceAddress: String? = null
    private var mDiseaseInfo: ArrayList<UserDiseaseInfo>? = ArrayList()
    private val DEFAULT_TIME_SET_VALUE = 5 //5times
    private val DEFAULT_MEASURE_TOTAL_COUNT = 15 //total 15times
    private var TOTAL_MEASURE_SECOND = 1
    private var mIsMeasure = false
    private var impedanceDisplayCount = 0
    val MOTOR_CLICK_INTERVAL: Long = 1500
    private var mLastClickTime: Long = 0
    private var mBackPressPopup: AlertDialog? = null
    private val mDisconnectPopup: AlertDialog? = null

    var mCommonProgress: CommonProgress? = null
    var batteryFlag = false
    var animationFlag = false //화면이 꺼졌을때 animate 효과가 true 인데도 불구하고 isRunning false 로 응답하여 flag 추가

    private val ble = BLEAdapter.sharedInstance()
    private val impedanceModel = ImpedanceModel()

    private enum class IMPEDANCE_DRAW_MODE {
        START_IMPEDANCE_MEASURE_MODE, MEASURING_IMPEDANCE_MODE, TRY_AGAIN_IMPEDANCE_MEASURE_MODE, SUCCESS_MEASURE_IMPEDANCE_MODE
    }

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST BleImpedanceCheckFragment onCreateView:")
        Global.currentTab = Global.Tab.EEG
        impedanceDisplayCount = 0
        mBinding =
                DataBindingUtil.inflate(inflater, R.layout.fragment_impedance_check, container, false)
        mBinding!!.setFragment(this)
        mDeviceName = requireArguments().getString(Constants.EXTRAS_DEVICE_NAME)
        mDeviceAddress = requireArguments().getString(Constants.EXTRAS_DEVICE_ADDRESS)
        if (requireArguments().getSerializable("USER_SYMPTOM_SELECT_LIST") != null) {
            mDiseaseInfo =
                    requireArguments().getSerializable("USER_SYMPTOM_SELECT_LIST") as ArrayList<UserDiseaseInfo>?
        }

        mCommonProgress =
                CommonProgress.Builder(context, CommonProgress.ProgressType.View).setActivity(activity)
                        .build()
        init()
        return mBinding!!.root
    }

    private fun init() {
        batteryFlag = false
        val binding = mBinding ?: return

        if (BLEAdapter.sharedInstance().deviceLikes == Constants.N100Device) {
//            mCommonProgress!!.show()
            startGetBatteryRemainInfoRead()
            binding.eegInfoTextview.text = getString(R.string.impedance_check_title_text)
            binding.motorStartButton.visibility = View.GONE
            binding.motorStartButton.isClickable = true
        }else{
            binding.motorStartButton.isClickable = false
            binding.eegInfoTextview.text = getString(R.string.impedance_check_title_text_n110)
        }

        mBinding!!.titleBarLayout.initTitleBarLayout(
                TitleBarLayout.TITLE_BAR_LEFT_NONE,
                TitleBarLayout.TITLE_BAR_CENTER_TITLE,
                TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null,
                getString(R.string.impedance_check_title),
                null
        )
        mBinding!!.titleBarLayout.setBackGround(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.color_dbe2ed
                )
        )
        mBinding!!.titleBarLayout.setTitleColor(
                ContextCompat.getColor(
                        requireContext(),
                        R.color.color_4e5d6a
                )
        )
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.titleBarLayout.setBackButtonImage()


        //motor test
        mBinding!!.selectScaleRadioGroup.setOnCheckedChangeListener { radioGroup, checkedId ->
            if (checkedId == R.id.selectScaleRadio01) {
                WriteMotorValueData(mBinding!!.selectScaleRadio01.text.toString())
            } else if (checkedId == R.id.selectScaleRadio02) {
                WriteMotorValueData(mBinding!!.selectScaleRadio02.text.toString())
            } else if (checkedId == R.id.selectScaleRadio03) {
                WriteMotorValueData(mBinding!!.selectScaleRadio03.text.toString())
            } else if (checkedId == R.id.selectScaleRadio04) {
                WriteMotorValueData(mBinding!!.selectScaleRadio04.text.toString())
            } else if (checkedId == R.id.selectScaleRadio05) {
                WriteMotorValueData(mBinding!!.selectScaleRadio05.text.toString())
            } else if (checkedId == R.id.selectScaleRadio06) {
                WriteMotorValueData(mBinding!!.selectScaleRadio06.text.toString())
            }
        }
        mBinding!!.eegInfoTextview.isSelected = true
        drawImpedanceButton(IMPEDANCE_DRAW_MODE.START_IMPEDANCE_MEASURE_MODE)

        mBinding!!.eegImpedacneButton.setOnClickListener {
            TOTAL_MEASURE_SECOND = 1
            impedanceDisplayCount = 0
            startImpedanceGetValueNotification()

            //todo hana test
            drawImpedanceButton(IMPEDANCE_DRAW_MODE.MEASURING_IMPEDANCE_MODE)
            initAnimationImpedance()
        }
        mBinding!!.eegTryAgainButton.setOnClickListener {
            TOTAL_MEASURE_SECOND = 1
            impedanceDisplayCount = 0
            DrawImpedanceChannelClear()
            startImpedanceGetValueNotification()
            initAnimationImpedance()
            drawImpedanceButton(IMPEDANCE_DRAW_MODE.MEASURING_IMPEDANCE_MODE)
        }
        if (mBinding!!.motorStartButton.isClickable) {
            mBinding!!.motorStartButton.setOnClickListener { displayMotor() }
            mBinding!!.motorStartButton.visibility = View.GONE
        }
    }

    private fun initAnimationImpedance() {
        mBinding!!.impedanceDotLayout.visibility = View.GONE
        mBinding!!.imageImpedanceBg.background = requireContext().getDrawable(R.drawable.ble_impedance_anim)
        impedanceAnimation = mBinding!!.imageImpedanceBg.background as AnimationDrawable
        if (!animationFlag) {
            impedanceAnimation!!.start()
            animationFlag = true
        }
    }

    private fun drawImpedanceButton(mMode: IMPEDANCE_DRAW_MODE) {
        try {
            CoroutineScope(Dispatchers.Main).launch {
                when (mMode) {
                    IMPEDANCE_DRAW_MODE.START_IMPEDANCE_MEASURE_MODE -> {
                        mBinding!!.eegImpedacneButton.visibility = View.VISIBLE
                        mBinding!!.eegTryAgainButton.visibility = View.GONE
                        mBinding!!.eegStartButton.visibility = View.GONE
                        mBinding!!.impedacneMeasuerInfoText.visibility = View.GONE
                        if (mBinding!!.motorStartButton.isClickable) mBinding!!.motorStartButton.visibility = View.GONE
                    }
                    IMPEDANCE_DRAW_MODE.MEASURING_IMPEDANCE_MODE -> {
                        mBinding!!.eegImpedacneButton.visibility = View.GONE
                        mBinding!!.eegTryAgainButton.visibility = View.GONE
                        mBinding!!.eegStartButton.visibility = View.VISIBLE
                        mBinding!!.eegStartButton.isEnabled = false
                        if (mBinding!!.motorStartButton.isClickable) {
                            mBinding!!.motorStartButton.isEnabled = false
                            mBinding!!.motorStartButton.visibility = View.VISIBLE
                        }
                        mBinding!!.impedacneMeasuerInfoText.text =
                                requireContext().getString(R.string.isync_impedance_measuring)
                        mBinding!!.impedacneMeasuerInfoText.visibility = View.VISIBLE
                    }
                    IMPEDANCE_DRAW_MODE.TRY_AGAIN_IMPEDANCE_MEASURE_MODE -> {
                        mBinding!!.eegImpedacneButton.visibility = View.GONE
                        mBinding!!.eegTryAgainButton.visibility = View.VISIBLE
                        mBinding!!.eegStartButton.visibility = View.VISIBLE
                        mBinding!!.impedacneMeasuerInfoText.text =
                                requireContext().getString(R.string.isync_before_eeg_start_info_message)
                        mBinding!!.impedacneMeasuerInfoText.visibility = View.VISIBLE
                        if (mBinding!!.motorStartButton.isClickable) mBinding!!.motorStartButton.visibility = View.VISIBLE
                    }
                    IMPEDANCE_DRAW_MODE.SUCCESS_MEASURE_IMPEDANCE_MODE -> {
                        mBinding!!.eegTryAgainButton.visibility = View.VISIBLE
                        mBinding!!.eegStartButton.visibility = View.VISIBLE
                        if (mBinding!!.motorStartButton.isClickable) mBinding!!.motorStartButton.visibility = View.GONE
                    }
                }
            }
        } catch (e: NullPointerException) {
        }
    }

    private fun startImpedanceMeasureCountDownTimer() {
        if (TOTAL_MEASURE_SECOND >= DEFAULT_MEASURE_TOTAL_COUNT) {
            stopImpedanceGetValueNotification()
            drawImpedanceButton(IMPEDANCE_DRAW_MODE.TRY_AGAIN_IMPEDANCE_MEASURE_MODE)
            clearDrawData()
        }
    }

    private fun startGetBatteryRemainInfoRead() {
        batteryFlag = true
        ble.batteryStatus(object : WaveBatteryCallback {
            override fun onBatteryLevel(level: Int?): Boolean {
                level ?: return true
                Log.d("batteryStatus", level.toString())
                batteryDisplayData(level)
                return false
            }

        })
    }

    private fun startImpedanceGetValueNotification() {
        mIsMeasure = true
        ble.impedanceSignal(object : WaveImpedanceCallback {
            override fun onImpedanceSignal(data: String?): Boolean {
                data ?: return true
                startImpedanceMeasureCountDownTimer()
                displayData(data!!)
                TOTAL_MEASURE_SECOND += 1
                return mIsMeasure
            }

            override fun onImpedanceFailure() {
                if (ble.isConnected) {
                    startImpedanceGetValueNotification()
                }
            }
        })
    }

    fun stopImpedanceGetValueNotification() {
        ble.stopImpedanceSignal()
    }

    private fun WriteMotorValueData(mData: String = setChannelGroupMotor()) {
        ble.vibrator(mData)
    }

    private fun displayMotor() {
        try {
            if (getMotorButtonClickTimer(mBinding!!.motorStartButton)) {
                if (mBinding!!.motorStartButton.isClickable) {
                    mBinding!!.motorStartButton.background =
                        ContextCompat.getDrawable(requireContext(), R.drawable.ic_disable_motor_start)
                    mBinding!!.motorStartButton.postDelayed({
                        if (isAdded)
                            mBinding!!.motorStartButton.background = ContextCompat.getDrawable(
                                requireContext(),
                                R.drawable.selector_motor_button
                            )
                    }, MOTOR_CLICK_INTERVAL)
                }

                mMotorImpedanceValue[0] = mChannelImpedanceValue[0] //6 01(F3)    Motor01 (01)
                mMotorImpedanceValue[1] = mChannelImpedanceValue[1] //5 02(Fz)    Motor01 (02)
                mMotorImpedanceValue[2] = mChannelImpedanceValue[2] //4 03(F4)    Motor01 (03)


                mMotorImpedanceValue[3] = mChannelImpedanceValue[3] //14 04(P3)   Motor02 (04)
                mMotorImpedanceValue[4] = mChannelImpedanceValue[4] //15 05(Pz)   Motor02 (05)
                mMotorImpedanceValue[5] = mChannelImpedanceValue[5] //16 06(P4)   Motor02 (06)
                mMotorImpedanceValue[6] = mChannelImpedanceValue[6] //12 07(T4)   Motor03 (07)
                mMotorImpedanceValue[7] = mChannelImpedanceValue[7] //17 08(T6)   Motor03 (08)
                mMotorImpedanceValue[8] = mChannelImpedanceValue[8] //19 09(O2)   Motor03 (09)
                mMotorImpedanceValue[9] = mChannelImpedanceValue[9] //2 10(Fp2)   Motor03 (10)
                mMotorImpedanceValue[10] = mChannelImpedanceValue[10] //7 11(F8)    Motor03 (11)


                mMotorImpedanceValue[11] = mChannelImpedanceValue[11] //11 12(C4)   Motor04 (12)
                mMotorImpedanceValue[12] = mChannelImpedanceValue[12] //10 13(Cz)   Motor04 (13)
                mMotorImpedanceValue[13] = mChannelImpedanceValue[13] //9 14(C3)    Motor04 (14)


                mMotorImpedanceValue[14] = mChannelImpedanceValue[14] //18 15(O1)   Motor05 (15)
                mMotorImpedanceValue[15] = mChannelImpedanceValue[15] //8 16(T3)    Motor05 (16)
                mMotorImpedanceValue[16] = mChannelImpedanceValue[16] //13 17(T5)   Motor05 (17)
                mMotorImpedanceValue[17] = mChannelImpedanceValue[17] //1 18(Fp1)   Motor05 (18)
                mMotorImpedanceValue[18] = mChannelImpedanceValue[18] //3 19(F7)    Motor05 (19)

//                for (int i = 0; i < 19; i++) {
//                    Log.d(TAG, "WriteMotorValue i: "+ (i+1) +  "  mMotorImpedanceValue:" + mMotorImpedanceValue[i].getmMode().toString());
//                }
                WriteMotorValueData()
            }
        } catch (e: NullPointerException) {
        }
    }

    private fun setChannelGroupMotor(): String {
        val mMotoValue = intArrayOf(0, 0, 0, 0, 0)
        try {
            //GROUP 1[F3, Fz, F4]
            for (gourp_1 in 0..2) {
                if (mMotorImpedanceValue[gourp_1]!!.getmMode() != StatusMode.SUCCESS) {
                    mMotoValue[4] = 1
                    break
                }
            }
            //GROUP 2[P3, Pz, P4]
            for (group_2 in 3..5) {
                if (mMotorImpedanceValue[group_2]!!.getmMode() != StatusMode.SUCCESS) {
                    mMotoValue[3] = 1
                    break
                }
            }
            //GROUP 3[T4, T6, O2, Fp2, F8]
            for (group_3 in 6..10) {
                if (mMotorImpedanceValue[group_3]!!.getmMode() != StatusMode.SUCCESS) {
                    mMotoValue[2] = 1
                    break
                }
            }

            //GROUP 4[O1, T3, T5, Fp1, F7]
            for (group_4 in 14..17) {
                if (mMotorImpedanceValue[group_4]!!.getmMode() != StatusMode.SUCCESS) {
                    mMotoValue[1] = 1
                    break
                }
            }

            //GROUP 5[C4, Cz, C3]
            for (group_5 in 11..13) {
                if (mMotorImpedanceValue[group_5]!!.getmMode() != StatusMode.SUCCESS) {
                    mMotoValue[0] = 1
                    break
                }
            }
        } catch (e: NullPointerException) {
        }
        return Arrays.toString(mMotoValue).replace("[^0-9]".toRegex(), "")
    }


    private fun batteryDisplayData(mBatteryValue: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            mBinding!!.titleBarLayout.setLeftIcon(mBatteryValue.toString(), 1)
            SharedPreferencesUtil.waveBatteryInfo = mBatteryValue

            batteryFlag = false
//            mCommonProgress!!.hide()
            if (mBatteryValue < Constants.ISYNCWAVE_LOW_BATTERY_LEVEL) {
                showBatteryMessage()
            }
        }
    }


    private fun showBatteryMessage() {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0008)
                .setMessage(R.string.row_battery_message)
                .setPositiveButton(R.string.common_0007, View.OnClickListener { startMainFragment() })
                .show()
    }

    private fun clearDrawData() {
        impedanceModel.restore()
    }

    private fun displayData(mData: String) {
        impedanceDisplayCount++
//        CoroutineScope(Dispatchers.Main).launch {
            if (impedanceDisplayCount == 1) {
                // mBinding!!.motorStartButton.visibility = View.VISIBLE
                if (animationFlag) {
                    impedanceAnimation!!.stop()
                    animationFlag = false
                    mBinding!!.impedanceDotLayout.visibility = View.VISIBLE
                    mBinding!!.imageImpedanceBg.background =
                            requireContext().getDrawable(R.drawable.ic_impedance_background)
                }
            }
//        }
        impedanceModel.addImpedance(mData)
        //ave
        val avg = impedanceModel.averages
        for (i in avg.indices) {
            setImpedanceData(avg[i], i)
        }

        //draw
        DrawImpedanceChannelColor()
        activity?.runOnUiThread {
            mBinding!!.eegStartButton.isEnabled = true
            if (mBinding!!.motorStartButton.isClickable) mBinding!!.motorStartButton.isEnabled = true
        }

        if (TOTAL_MEASURE_SECOND % 5 == 0) clearDrawData()
    }

    private fun setImpedanceData(mValue: Int, num: Int) {
        //3전극
        mChannelImpedanceValue[num] = BluetoothImpedanceResponseModel()
        mChannelImpedanceValue[num]!!.setmImpedanceValue(mValue)
        mChannelImpedanceValue[num]!!.setmMode(setImpedanceColor(mValue.toDouble()))
    }

    private fun setImpedanceColor(mValue: Double): StatusMode {
        //2전극법
//        if(mValue >= 0 && mValue < 100){
//            return BluetoothImpedanceResponseModel.StatusMode.SUCCESS;
//        }else if(mValue >= 100 && mValue < 500){
//            return BluetoothImpedanceResponseModel.StatusMode.MIDDLE;
//        }else {
//            return BluetoothImpedanceResponseModel.StatusMode.FAIL;
//        }
        val like = BLEAdapter.sharedInstance().deviceLikes
        val success = if (like == "N110") 120 else 60
        val middle = if (like == "N110") 200 else 150
        //3전극법
        return if (mValue >= 0 && mValue < success) {
            StatusMode.SUCCESS
        } else if (mValue >= success && mValue < middle) {
            StatusMode.MIDDLE
        } else {
            StatusMode.FAIL
        }
    }

    private fun DrawImpedanceChannelClear() {

        CoroutineScope(Dispatchers.Main).launch {
            mBinding!!.channel01.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel02.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel03.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel04.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel05.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel06.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel07.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel08.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel09.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel10.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel11.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel12.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel13.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel14.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel15.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel16.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel17.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel18.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
            mBinding!!.channel19.background =
                    requireContext().getDrawable(R.drawable.ic_impedance_base)
        }
    }

    private fun DrawImpedanceChannelColor() {
        CoroutineScope(Dispatchers.Main).launch {
            val waveDevice = BLEAdapter.sharedInstance().waveDevice
            waveDevice ?: return@launch
            val impedanceChannels = waveDevice.impedanceChannelIndices
            mBinding!!.channel01.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[0]]!!.getmMode())
            mBinding!!.channel02.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[1]]!!.getmMode())
            mBinding!!.channel03.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[2]]!!.getmMode())


            mBinding!!.channel04.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[3]]!!.getmMode())
            mBinding!!.channel05.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[4]]!!.getmMode())
            mBinding!!.channel06.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[5]]!!.getmMode())


            mBinding!!.channel07.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[6]]!!.getmMode())
            mBinding!!.channel08.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[7]]!!.getmMode())
            mBinding!!.channel09.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[8]]!!.getmMode())
            mBinding!!.channel10.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[9]]!!.getmMode())
            mBinding!!.channel11.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[10]]!!.getmMode())
            mBinding!!.channel12.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[11]]!!.getmMode())
            mBinding!!.channel13.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[12]]!!.getmMode())
            mBinding!!.channel14.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[13]]!!.getmMode())


            mBinding!!.channel15.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[14]]!!.getmMode())
            mBinding!!.channel16.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[15]]!!.getmMode())
            mBinding!!.channel17.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[16]]!!.getmMode())
            mBinding!!.channel18.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[17]]!!.getmMode())
            mBinding!!.channel19.background =
                getDrawbleImpedanceColor(mChannelImpedanceValue[impedanceChannels[18]]!!.getmMode())
        }
    }

    private fun getDrawbleImpedanceColor(mMode: StatusMode?): Drawable? {
        var mReturnDrawableId = R.drawable.ic_impedance_base
        mReturnDrawableId = when (mMode) {
            StatusMode.NONE -> R.drawable.ic_impedance_base
            StatusMode.FAIL -> R.drawable.ic_impedance_red
            StatusMode.MIDDLE -> R.drawable.ic_impedance_orange
            StatusMode.SUCCESS -> R.drawable.ic_impedance_green
            else -> R.drawable.ic_impedance_base
        }
        return ContextCompat.getDrawable(requireActivity(), mReturnDrawableId)
    }

    override fun onResume() {
        super.onResume()
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST onResume")
        ble.addStatusListener(this)
    }

    override fun onPause() {
        super.onPause()
        ble.removeListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        TOTAL_MEASURE_SECOND = 1
        impedanceDisplayCount = 0
        stopImpedanceGetValueNotification()
    }

    fun startBleEEGSignalTestFragment(view: View?) {
        Log.d(TAG, "startBleEEGSignalTestFragment")
        var flag = false
        for (i in mChannelImpedanceValue) {
            if (i != null) {
                if (i.getmMode() == StatusMode.FAIL) {
                    flag = true
                    NPMobileAlertDialog.Builder(context)
                            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                            .setTitle(getString(R.string.common_0008))
                            .setMessage(getString(R.string.impedance_red_dialog))
                            .setPositiveDismiss(true)
                            .setPositiveButton(R.string.common_0011, View.OnClickListener {
                                stopImpedanceGetValueNotification()
                                startBleEEGCheckV2Fragment()
                            })
                            .setNegativeButton(R.string.common_0012, View.OnClickListener {

                            })
                            .setCancelable(false)
                            .show()
                    break
                }
            }
        }
        if (!flag) startBleEEGCheckV2Fragment()
    }

    private fun startBleEEGCheckV2Fragment() {

        CoroutineScope(Dispatchers.IO).launch {
            TOTAL_MEASURE_SECOND = 1
            val mChannelList: MutableMap<String, Any> = HashMap()
            val channels = Channel.DISPLAY_CHANNELS
            val waveDevice = BLEAdapter.sharedInstance().waveDevice
            waveDevice ?: return@launch
            val impedanceChannels = waveDevice.impedanceChannelIndices
            for (i in 0 until channels.size) {
                mChannelList[channels[i].lowercase()] = mChannelImpedanceValue[impedanceChannels[i]]!!.getmImpedanceValue()
            }

            val bleEegCheckV2Fragment = BleEEGCheckV2Fragment()
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            val bundle = Bundle()
            bundle.putString(Constants.EXTRAS_DEVICE_NAME, mDeviceName)
            bundle.putString(Constants.EXTRAS_DEVICE_ADDRESS, mDeviceAddress)
            //        bundle.putSerializable(Constants.EXTRAS_PATIENT_IMPEDANCE_VALUE, (Serializable) mDiseaseInfo);
            bundle.putSerializable(
                    Constants.EXTRAS_PATIENT_IMPEDANCE_VALUE,
                    mChannelList as Serializable
            )
            bleEegCheckV2Fragment.arguments = bundle
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.replace(R.id.ConnectContent_layout, bleEegCheckV2Fragment)
            fragmentTransaction.commit()
        }

    }

    private fun startMainFragment() {
        context ?: return
        val connectActivity = activity ?: return
        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
        connectActivity.finish()
    }

    private fun showBackButtonMessage() {
        if (isVisible) {
            if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000 || mBackPressPopup == null) {
                CommonUtil.lastRealTime = SystemClock.elapsedRealtime()

                mBackPressPopup = NPMobileAlertDialog.Builder(context)
                        .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                        .setTitle(R.string.common_0008)
                        .setMessage(R.string.alert_impedance_end_message)
                        .setPositiveButton(R.string.common_0012, View.OnClickListener {
                            mBackPressPopup!!.dismiss()
                        })
                        .setNegativeButton(R.string.common_0011, View.OnClickListener {
                            mBackPressPopup!!.dismiss()
                            stopImpedanceGetValueNotification()
                            startMainFragment()

                        }).show()
            }
        }
    }

    private fun getMotorButtonClickTimer(view: View): Boolean {
        val currentClickTime = SystemClock.uptimeMillis()
        val elapsedTime = currentClickTime - mLastClickTime
        if (elapsedTime > MOTOR_CLICK_INTERVAL) {
            mLastClickTime = currentClickTime
            return true
        }
        return false
    }

    companion object {
        private val TAG = BleImpedanceCheckFragment::class.java.simpleName
        private var impedanceAnimation: AnimationDrawable? = null
    }

    override fun onBackPressed() {
        showBackButtonMessage();
    }

    override fun forcePause() {
    }

    // WaveConnectionStatusListener
    override fun onDisconnected() {
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST onDisconnected")
        if (mIsMeasure) {
            stopImpedanceGetValueNotification()
            TOTAL_MEASURE_SECOND = 1
            impedanceDisplayCount = 0
            DrawImpedanceChannelClear()
            if (impedanceAnimation != null) {
                if (animationFlag) {
                    impedanceAnimation!!.stop()
                    animationFlag = false
                }
            }
        }
        mBinding!!.eegImpedacneButton.visibility = View.VISIBLE
        if (mBinding!!.motorStartButton.isClickable) mBinding!!.motorStartButton.visibility = View.GONE
        mBinding!!.eegStartButton.visibility = View.GONE
    }
}