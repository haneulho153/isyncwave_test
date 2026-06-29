package com.imedisync.isyncwave.common.layout.base

interface TitleBarInterface {
    fun initTitleBarLayout(leftMode: Int, titleMode: Int, rightMode: Int, leftText: String?, titleText: String?, rightText: String?)
    val rightText: String?
}