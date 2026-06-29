package com.imedisync.isyncwave.measure

import android.content.Context
import android.content.SharedPreferences
import com.imedisync.isyncwave.signal.status.Mode
import java.util.*
import kotlin.collections.HashMap

class ActiveMeasure private constructor(
    context: Context,
    val patientId: String,
    val patientFirstName: String, val patientLastName: String,
    val chartNo: String,
    val doctorId: String,
) {

    private val p = context.getSharedPreferences(PREFERENCE_NAME_ACTIVE_MEASURER, Context.MODE_PRIVATE)
    private val e = p.edit()

    companion object {
        private const val PREFERENCE_NAME_ACTIVE_MEASURER = "ACTIVE_MEASURER"
        private const val P_ID = "patientId"
        private const val P_F_NAME = "patientFirstName"
        private const val P_L_NAME = "patientLastName"
        private const val C_NO = "chartNo"
        private const val D_ID = "doctorId"

        private const val EC_STAMPS = "cStamps"
        private const val EO_STAMPS = "oStamps"

        fun prevMeasure(context: Context): ActiveMeasure? {
            val p = context.getSharedPreferences(PREFERENCE_NAME_ACTIVE_MEASURER, Context.MODE_PRIVATE)
            val patientId = p.getString(P_ID, null)
            val patientFirstName = p.getString(P_F_NAME, null)
            val patientLastName = p.getString(P_L_NAME, null)
            val chartNo = p.getString(C_NO, null)
            val doctorId = p.getString(D_ID, null)
            return if (patientId != null && patientFirstName != null && chartNo != null && doctorId != null && patientLastName != null ) {
                ActiveMeasure(context, patientId, patientFirstName,patientLastName, chartNo, doctorId)
            } else {
                clear(context)
                null
            }
        }

        fun createNewMeasure(
            context: Context, patientId: String, patientFirstName: String,  patientLastName: String, chartNo: String, doctorId: String,
        ): ActiveMeasure {
            val p = context.getSharedPreferences(PREFERENCE_NAME_ACTIVE_MEASURER, Context.MODE_PRIVATE)
            val e = p.edit()
            e.putString(P_ID, patientId)
            e.putString(P_F_NAME, patientFirstName)
            e.putString(P_L_NAME, patientLastName)
            e.putString(C_NO, chartNo)
            e.putString(D_ID, doctorId)
            e.apply()
            return ActiveMeasure(context, patientId, patientFirstName, patientLastName, chartNo, doctorId)
        }

        fun clear(context: Context) {
            val p = context.getSharedPreferences(PREFERENCE_NAME_ACTIVE_MEASURER, Context.MODE_PRIVATE)
            val e = p.edit()
            e.putString(P_ID, null)
            e.putString(P_F_NAME, null)
            e.putString(P_L_NAME, null)
            e.putString(C_NO, null)
            e.putString(D_ID, null)
            e.putString(EC_STAMPS, null)
            e.putString(EO_STAMPS, null)
            e.apply()
        }
    }


    fun addTimestamp(mode: Mode, stamp: Long) {
        val key = if (mode == Mode.EO) EO_STAMPS else EC_STAMPS
        val stamps = p.getString(key, null)?.split(",")
            ?.map { it.toLong() }?.toMutableList() ?: LongArray(1).toMutableList()

        stamps.add(stamp)
        e.putString(key, stamps.joinToString { it.toString() })
        e.apply()
    }

    fun allSavedStamps(): Map<Mode, List<Long>> {
        val ec = p.getString(EC_STAMPS, null)?.split(",")
            ?.map { it.toLong() } ?: longArrayOf().toList()
        val eo = p.getString(EO_STAMPS, null)?.split(",")
            ?.map { it.toLong() } ?: longArrayOf().toList()
        val map = HashMap<Mode, List<Long>>()
        map[Mode.EC] = ec
        map[Mode.EO] = eo
        return map
    }
}