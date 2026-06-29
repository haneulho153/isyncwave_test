package com.imedisync.isyncwave.model.brain

import java.util.*

object PbmArrayList {
    var onOffList: HashMap<String, String> = object : HashMap<String, String>() {
        init {
            put("start", "01")
            put("stop", "00")
        }
    }
    var pbmListMap: HashMap<String, String> = object : HashMap<String, String>() {
        init {
            put("Fp1", "c04003")
            put("Fp2", "606002")
            put("F7", "800103")
            put("F3", "c00403")
            put("Fz", "e05802")
            put("F4", "607000")
            put("F8", "826000")
            put("T3", "000505")
            put("C3", "d80d00")
            put("Cz", "fc0c00")
            put("C4", "6e1800")
            put("T4", "033000")
            put("T5", "100304")
            put("P3", "180604")
            put("Pz", "1c9a00")
            put("P4", "0d9000")
            put("T6", "078000")
            put("O1", "188204")
            put("O2", "0d8200")
            put("AD", "0D8200") //AD = Angry Down
        }
    }
    var pbmPointListMap: HashMap<String, String> = object : HashMap<String, String>() {
        init {
            put("Fp1", "Fp2 F7 F3 Fz Fp1")
            put("Fp2", "Fp1 Fz F4, F8 Fp2")
            put("F7", "Fp1 F3 T3 F7")
            put("F3", "Fp1 F7 C3 Fz F3")
            put("Fz", "Fp1 Fp2 F3 F4 C4 Cz")
            put("F4", "Fp2 Fz F8 C4 F4")
            put("F8", "Fp2 F4 T4 F8")
            put("T3", "F7 C3 T5 T3")
            put("C3", "F3 Fz T3 Cz P3 Pz C3")
            put("Cz", "F3 Fz F4 C3 C4 P3 Pz P4 Cz")
            put("C4", "Fz F4 Cz T4 Pz P4 C4")
            put("T4", "F8 C4 T6 T4")
            put("T5", "T3 P3 O1 T5")
            put("P3", "C3 T5 Pz O1 P3")
            put("Pz", "C4 Cz P3 P4 O1 O2 Pz")
            put("P4", "C4 Pz T6 O2 P4")
            put("T6", "T4 P4 O2 T6")
            put("O1", "T5 P3 Pz O2 O1")
            put("O2", "Pz P4 T6 O1 O2")
            put("AD", "Fp1 Fp2 F7 F3 F4 F8 T3 T4") //AD = Angry Down
        }
    }
}