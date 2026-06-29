package com.imedisync.isyncwave.common.event

import android.os.Looper
import com.badoo.mobile.util.WeakHandler
import com.squareup.otto.Bus
import com.squareup.otto.ThreadEnforcer

class EventBus  //---------------------------------------------------------------------------------------------
// Constructors
//---------------------------------------------------------------------------------------------
    : Bus(ThreadEnforcer.ANY) {
    //---------------------------------------------------------------------------------------------
    // Override methods
    //---------------------------------------------------------------------------------------------
    override fun post(event: Any) {
        if (event == null) {
            return
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            super.post(event)
        } else {
            //handler.post(() -> EventBus.super.post(event));
            handler.post { super@EventBus.post(event) }
        }
    }

    fun postDelayed(event: Any?, delayed: Int) {
        //handler.postDelayed(() -> EventBus.super.post(event), delayed);
        handler.postDelayed({ super@EventBus.post(event) }, delayed.toLong())
    }

    companion object {
        //---------------------------------------------------------------------------------------------
        // Constants
        //---------------------------------------------------------------------------------------------
        private val handler = WeakHandler(Looper.getMainLooper())
    }
}