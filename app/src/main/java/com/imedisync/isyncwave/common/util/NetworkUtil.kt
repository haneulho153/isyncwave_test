package com.imedisync.isyncwave.common.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.imedisync.isyncwave.model.result.SummaryResultModel

enum class EnumNetwork {
    TRANSPORT_CELLULAR, TRANSPORT_WIFI, TRANSPORT_ETHERNET, TRANSPORT_BLUETOOTH, NONE
}

object NetworkUtil {

    /**
     * api/analysis/v2/wave/summary-report
     * 내용중 EC,EO 선택 함수.
     */
    fun selectedECModel(mResultListModel: SummaryResultModel): SummaryResultModel.ECModel? {

        var ec_eo_ECModel: SummaryResultModel.ECModel?= null

        mResultListModel.data?.run {
            if(ec != null && eo!= null){

                when(ec?.finalAnalysisYn){
                    "Y"->{
                        ec_eo_ECModel = mResultListModel.data!!.ec
                    }
                    "N"->{
                        when(eo?.finalAnalysisYn){
                            "Y"->{
                                ec_eo_ECModel = mResultListModel.data!!.eo
                            }
                            "N"->{
                                ec_eo_ECModel = mResultListModel.data!!.ec //예외적으로 둘다 N이면
                            }
                        }
                    }
                }
            }else{
                ec_eo_ECModel = mResultListModel.data!!.ec ?: mResultListModel.data!!.eo
            }
        }

        return ec_eo_ECModel
    }
}