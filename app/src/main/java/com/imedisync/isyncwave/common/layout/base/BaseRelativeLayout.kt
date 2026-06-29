package com.imedisync.isyncwave.common.layout.base

import android.annotation.TargetApi
import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.RelativeLayout
import androidx.annotation.LayoutRes

abstract class BaseRelativeLayout : RelativeLayout {
    //---------------------------------------------------------------------------------------------
    // Fields
    //---------------------------------------------------------------------------------------------
    var view: View? = null

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        initView()
    }

    //---------------------------------------------------------------------------------------------
    // Constructors
    //---------------------------------------------------------------------------------------------
    constructor(context: Context?) : super(context) {
        initView()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        initView()
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes) {
        initView()
    }

    //---------------------------------------------------------------------------------------------
    // Override
    //---------------------------------------------------------------------------------------------
    override fun onFinishInflate() {
        super.onFinishInflate()
    }

    //---------------------------------------------------------------------------------------------
    // Private Methods
    //---------------------------------------------------------------------------------------------
    private fun initView() {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        view = inflater.inflate(layoutRes, this, true)
    }

    //---------------------------------------------------------------------------------------------
    // Abstract Methods
    //---------------------------------------------------------------------------------------------
    @get:LayoutRes
    protected abstract val layoutRes: Int
}