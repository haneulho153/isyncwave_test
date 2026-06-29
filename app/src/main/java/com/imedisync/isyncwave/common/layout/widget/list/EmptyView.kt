package com.imedisync.isyncwave.common.layout.widget.list

import android.content.Context
import android.util.AttributeSet
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseRelativeLayout

open class EmptyView : BaseRelativeLayout {
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {}
    constructor(context: Context?) : super(context) {}
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {}
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes) {}

    override val layoutRes: Int
        protected get() = R.layout.view_empty
}