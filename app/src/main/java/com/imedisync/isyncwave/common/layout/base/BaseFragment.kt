package com.imedisync.isyncwave.common.layout.base

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.main.MainActivity.Companion.setMenuState
import java.util.*

abstract class BaseFragment : Fragment {
    protected var controller: BaseFragmentController? = null
        private set
    @JvmField
    var publisher: PublisherListener? = null
    var className: ArrayList<Any?> = object : ArrayList<Any?>() {
        init {
            add("ReplayEdfChartFragment")
        }
    }

    @SuppressLint("ValidFragment")
    constructor() : super() {
    }

    @SuppressLint("ValidFragment")
    constructor(controller: BaseFragmentController?) {
        this.controller = controller
    }

    abstract override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        CommonUtil.transStautsBar(requireActivity())
        var flag = false
        if (requireActivity().javaClass.getSimpleName().contains("MainActivity")) {
            menuDown(requireContext())
            for (i in className.indices) {
                if (this.javaClass.getSimpleName().contains(className[i].toString())) {
                    setMenuState(false)
                    flag = true
                }
            }
            if (!flag) setMenuState(true)
            try {
                val content = view.findViewById<View>(R.id.container_background)
                content.setOnClickListener { menuDown(requireContext()) }
            } catch (e: NullPointerException) {
            }
        }
    }
}