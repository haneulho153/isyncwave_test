package com.imedisync.isyncwave.common.layout.widget

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.widget.ListPopupWindow
import android.widget.PopupWindow
import com.imedisync.isyncwave.common.util.CommonUtil

class ListPopupView : ListPopupWindow {
    var activity: Activity? = null
    var context: Context? = null

    constructor(context: Context, activity: Activity?) : super(context) {
        this.activity = activity
        this.context = context
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {}
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {}
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes) {}

    override fun show() {
        super.show()
        //        activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        CommonUtil.changeSystemTitleTranslucent(context, activity!!)
    }

    override fun setOnDismissListener(listener: PopupWindow.OnDismissListener?) {
        super.setOnDismissListener(listener)
    }
}