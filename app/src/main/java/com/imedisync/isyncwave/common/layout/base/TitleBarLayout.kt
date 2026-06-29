package com.imedisync.isyncwave.common.layout.base

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import androidx.core.content.ContextCompat
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.LayoutTitlebarBinding

class TitleBarLayout : BaseRelativeLayout, TitleBarInterface {
    var titleBarLeftMode = 0
    var titleBarTextMode = 0
    var rightButtonMode = 0
    private var mBinding: LayoutTitlebarBinding? = null
    private var listener: TitleBarLayoutListener? = null
    private var therapyTitleBarLayoutListener: TherapyTitleBarLayoutListener? = null
    var mContext: Context? = null

    //---------------------------------------------------------------------------------------------
    // Interface
    //---------------------------------------------------------------------------------------------
    interface TitleBarLayoutListener {
        //        void onLeftClicked();
        //        void onRightClicked();
        fun onLanguageClicked()
        fun onPlayPauseClicked()
        fun onGraphModeChangeClicked()
    }

    interface TherapyTitleBarLayoutListener {
        fun onTherapyAiChangeClicked()
        fun onTherapyDoctorChangeClicked()
    }

    interface TitleBarCenterClickListener {
        fun onCenterClicked()
    }

    //---------------------------------------------------------------------------------------------
    // Constructors
    //---------------------------------------------------------------------------------------------
    constructor(context: Context?) : super(context) {}
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        mBinding = LayoutTitlebarBinding.inflate(inflater, this, true)
        mBinding!!.layout = this
        mContext = context
        mBinding!!.rightTextTextView.setOnClickListener(onTitleClickListener)
        mBinding!!.settingTextView.setOnClickListener(onTitleClickListener)
        mBinding!!.LanguageImageView.setOnClickListener(onTitleClickListener)
        mBinding!!.playImageView.setOnClickListener(onTitleClickListener)
        mBinding!!.ppgImageView.setOnClickListener(onTitleClickListener)
        mBinding!!.titleCenterLayout.setOnClickListener(onTitleClickListener)
        mBinding!!.therapyAi.setOnClickListener(onTitleClickListener)
        mBinding!!.therapyDoctor.setOnClickListener(onTitleClickListener)
    }

    override val layoutRes: Int
        protected get() = R.layout.layout_titlebar

    override fun initTitleBarLayout(leftMode: Int, titleMode: Int, rightMode: Int, leftText: String?, titleText: String?, rightText: String?) {
        titleBarLeftMode = leftMode
        rightButtonMode = rightMode
        titleBarTextMode = titleMode
        setLeftButtonMode(leftMode, leftText)
        setTitleTextMode(titleMode, titleText)
        setRightButtonMode(rightMode, rightText)
        listener = null

//        CommonUtil.statusbarVisibility(getContext(), true);
    }

    //---------------------------------------------------------------------------------------------
    // Public methods
    //---------------------------------------------------------------------------------------------
    override var rightText: String?
        get() = mBinding!!.rightTextTextView.text.toString()
        set(text) {
            mBinding!!.rightTextTextView.visibility = View.VISIBLE
            mBinding!!.rightTextTextView.text = text
        }

    fun setTitleBarLayoutListener(titleBarLayoutListener: TitleBarLayoutListener?) {
        if (listener != null) listener = null
        listener = titleBarLayoutListener
    }

    fun setTherapyTitleBarLayoutListener(mTherapyTitleBarLayoutListener: TherapyTitleBarLayoutListener?) {
        if (therapyTitleBarLayoutListener != null) therapyTitleBarLayoutListener = null
        therapyTitleBarLayoutListener = mTherapyTitleBarLayoutListener
        mBinding!!.therapyTitle.visibility = View.VISIBLE
    }

    fun setLeftButtonMode(mode: Int, leftText: String?) {
        if (mode == TITLE_BAR_LEFT_NONE) {
            mBinding!!.leftBetteryButtonLayout.visibility = View.GONE
        } else if (mode == TITLE_BAR_LEFT_ICON) {
            mBinding!!.leftBetteryButtonLayout.visibility = View.GONE
        }
    }

    fun setTitleBarBackLayoutListener(activity: Activity?) {
        mBinding!!.backButton.setOnClickListener { activity?.onBackPressed() }
    }

    fun setTitleTextMode(mode: Int, title: String?) {
        if (mode == TITLE_BAR_CENTER_TITLE) {
            mBinding!!.textTitleImageView.visibility = View.GONE
            mBinding!!.textTitleTextView.visibility = View.VISIBLE
        } else if (mode == TITLE_BAR_CENTER_TITLE_ICON) {
            mBinding!!.textTitleImageView.visibility = View.VISIBLE
            mBinding!!.textTitleTextView.visibility = View.VISIBLE
        }
        if (title != null) {
            if (title != "null (0)") {
                mBinding!!.textTitleTextView.text = title
                setTitleColor(ContextCompat.getColor(context, R.color.common_white))
            }
        }
    }

    fun setRightButtonMode(mode: Int, text: String?) {
        rightButtonMode = mode
        if (mode == TITLE_BAR_RIGHT_NONE) {
            mBinding!!.rightButtonLayout.visibility = View.GONE
        } else if (mode == TITLE_BAR_RIGHT_LANGUAGE_ICON) {
            mBinding!!.rightButtonLayout.visibility = View.VISIBLE
            mBinding!!.LanguageImageView.visibility = View.VISIBLE
        } else if (mode == TITLE_BAR_RIGHT_PLAY_ICON) {
            mBinding!!.rightButtonLayout.visibility = View.VISIBLE
            mBinding!!.playImageView.visibility = View.VISIBLE
            mBinding!!.ppgImageView.visibility = View.GONE
            mBinding!!.LanguageImageView.visibility = View.GONE
        } else if (mode == TITLE_BAR_RIGHT_PPG_ICON) {
            mBinding!!.rightButtonLayout.visibility = View.VISIBLE
            mBinding!!.playImageView.visibility = View.VISIBLE
            mBinding!!.ppgImageView.visibility = View.VISIBLE
            mBinding!!.LanguageImageView.visibility = View.GONE
        }
    }

    fun setTitleIcon(resId: Drawable?) {
        mBinding!!.textTitleImageView.visibility = View.VISIBLE
        mBinding!!.textTitleImageView.background = resId
    }

    fun setTitleColor(resId: Int) {
        mBinding!!.textTitleTextView.setTextColor(resId)
    }

    @SuppressLint("StringFormatInvalid")
    fun setLeftIcon(level: String, mode: Int) {
        mBinding!!.leftBetteryButtonLayout.visibility = View.VISIBLE
        if (mode == 1) mBinding!!.leftBetteryButtonLayout.background = ContextCompat.getDrawable(context, R.drawable.selector_wave_battery_button) else mBinding!!.leftBetteryButtonLayout.background = ContextCompat.getDrawable(context, R.drawable.selector_wave_battery_button_eeg)
        mBinding!!.waveBatteryText.text = "$level%"
    }

    fun setBackGround(resId: Int) {
        mBinding!!.layoutBackground.setBackgroundColor(resId)
        mBinding!!.searchTitleBarLineView.setBackgroundColor(resId)
    }

    fun setBackButtonImage() {
        mBinding!!.backButton.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ac_btn_grey_back))
    }

    fun setTherapyAIIcon(res: Int) {
        mBinding!!.therapyTitle.background = ContextCompat.getDrawable(context, res)
        mBinding!!.therapyAi.setTextColor(ContextCompat.getColor(context, R.color.color_common_list_title))
        mBinding!!.therapyDoctor.setTextColor(ContextCompat.getColor(context, R.color.white))
    }

    fun setTherapyDoctorIcon(res: Int) {
        mBinding!!.therapyTitle.background = ContextCompat.getDrawable(context, res)
        mBinding!!.therapyAi.setTextColor(ContextCompat.getColor(context, R.color.white))
        mBinding!!.therapyDoctor.setTextColor(ContextCompat.getColor(context, R.color.color_common_list_title))
    }

    fun setBatteryBackground(resId: Int) {
        mBinding!!.leftBetteryButtonLayout.setBackgroundColor(resId)
    }

    fun setRightTextColor(resId: Int) {
        mBinding!!.rightTextTextView.setTextColor(context.resources.getColor(resId))
    }

    fun setLeftText(text: String?) {
        mBinding!!.waveBatteryText.visibility = View.VISIBLE
        mBinding!!.waveBatteryText.text = text
    }

    fun setRightPlayPauseIconChange(resId: Drawable?) {
        mBinding!!.playImageView.background = resId
    }

    fun setRightPPGIconChange(resId: Drawable?) {
        mBinding!!.ppgImageView.background = resId
    }

    var onTitleClickListener = OnClickListener { view ->
        when (view.id) {
            R.id.rightText_textView -> if (listener != null) {
                //listener.onRightClicked();
            }
            R.id.setting_TextView -> if (listener != null) {
                //listener.onRightClicked();
            }
            R.id.Language_ImageView -> if (listener != null) {
                listener!!.onLanguageClicked()
            }
            R.id.play_imageView -> if (listener != null) {
                listener!!.onPlayPauseClicked()
            }
            R.id.ppg_imageView -> if (listener != null) {
                listener!!.onGraphModeChangeClicked()
            }
            R.id.therapy_ai -> if (therapyTitleBarLayoutListener != null) {
                therapyTitleBarLayoutListener!!.onTherapyAiChangeClicked()
            }
            R.id.therapy_doctor -> if (therapyTitleBarLayoutListener != null) {
                therapyTitleBarLayoutListener!!.onTherapyDoctorChangeClicked()
            }
        }
    }

    companion object {
        const val TITLE_BAR_CENTER_TITLE = 0
        const val TITLE_BAR_CENTER_TITLE_ICON = 1
        const val TITLE_BAR_LEFT_NONE = 2
        const val TITLE_BAR_LEFT_ICON = 3
        const val TITLE_BAR_RIGHT_NONE = 4
        const val TITLE_BAR_RIGHT_LANGUAGE_ICON = 5
        const val TITLE_BAR_RIGHT_PLAY_ICON = 6
        const val TITLE_BAR_RIGHT_PPG_ICON = 7
    }
}