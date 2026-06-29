package com.imedisync.isyncwave.model.brain

import java.util.*
import kotlin.collections.ArrayList

object ChannelModel {
    val channel: ArrayList<String> = arrayListOf("Fp1","Fp2","F7","F3","Fz","F4","F8","T3","C3","Cz","C4","T4","T5","P3","Pz","P4","T6","O1","O2")
    val carChannel: ArrayList<String> = arrayListOf("Fp1-Av","Fp2-Av","F7-Av","F3-Av","Fz-Av","F4-Av","F8-Av","T3-Av","C3-Av","Cz-Av","C4-Av","T4-Av","T5-Av","P3-Av","Pz-Av","P4-Av","T6-Av","O1-Av","O2-Av")
    val longitudinalChannel : ArrayList<String> = arrayListOf("Fp1-F3", "F3-C3","C3-P3","P3-O1","Fp2-F4","F4-C4","C4-P4","P4-O2","Fp1-F7","F7-T3","T3-T5","T5-O1","Fp2-F8","F8-T4","T4-T6","T6-O2","Fz-Cz","Cz-Pz")
    val transverseChannel : ArrayList<String> = arrayListOf("F7-Fp1","Fp1-Fp2","Fp2-F8","F7-F3","F3-Fz","Fz-F4","F4-F8","T3-C3","C3-Cz","Cz-C4","C4-T4","T5-P3","P3-Pz","Pz-P4","P4-T6","T5-O1","O1-O2","O2-T6")

}