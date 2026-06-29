package com.imedisync.isyncwave.common.util

class Mathematics {
    companion object {
        // GCD
        fun greatestCommonDivisor(n1: Int, n2: Int): Int {
            return if (n2 == 0) n1
            else greatestCommonDivisor(n2, n1 % n2)
        }
        // LCM
        fun leastCommonMultiple(n1: Int, n2: Int): Int {
            return (n1 * n2) / 2
        }

        fun remainAtMultiple(mul: Int, max: Int): Int {
            return mul - (max - (max / mul) * mul)
        }
    }
}