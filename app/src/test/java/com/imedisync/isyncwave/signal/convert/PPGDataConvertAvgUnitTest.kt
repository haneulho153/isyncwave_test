package com.imedisync.isyncwave.signal.convert

import com.imedisync.isyncwave.signal.BLESignalLoader
import com.imedisync.isyncwave.signal.files.ASignalWriter
import com.imedisync.isyncwave.signal.files.EdfSignalWriter
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test
import kotlin.reflect.full.companionObjectInstance

class PPGDataConvertAvgUnitTest {
    private val c = BLESignalLoader::class.companionObjectInstance!!
    private val s = ASignalWriter::class.companionObjectInstance!!
    private val ppgAvgFun = c.javaClass.getDeclaredMethod("ppgAvg", List::class.java)
    private val convertToDoubleFun =
        s.javaClass.getDeclaredMethod("convertToDouble", String::class.java)


    @Before
    fun setUp() {
        ppgAvgFun.isAccessible = true
        convertToDoubleFun.isAccessible = true
    }

    @Test
    fun ppgAvgUnder32SamplesTest() {
        val data = DoubleArray(31) { it.toDouble() }.toList()

        val res = ppgAvgFun.invoke(c, data)

        assertEquals(0.0, res)
    }

    @Test
    fun ppgAvgEquals32SamplesTest() {
        val data = DoubleArray(32) { it.toDouble() }.toList()

        val res = ppgAvgFun.invoke(c, data)

        assertEquals(0.0, res)
    }

    @Test
    fun ppgAvgOver32SamplesCase1Test() {
        val data = DoubleArray(33) { (it * it).toDouble() }.toList()

        val res = ppgAvgFun.invoke(c, data)

        assertEquals(621.5, res)
    }

    @Test
    fun ppgAvgOver32SamplesCase2Test() {
        val data = DoubleArray(33) { if (it % 3 == 2) 1.5 else 3.0 }.toList()

        val res = ppgAvgFun.invoke(c, data)

        assertEquals(2.4375, res)
    }

    @Test
    fun redu() {
        val arr = ByteArray(6) { it.toByte() }
        val str1 = arr.take(3).joinToString("") { String.format("%02X", it) }
        val str2 = arr.takeLast(3).joinToString("") { String.format("%02X", it) }
        val a = doubleArrayOf(
            convertToDoubleFun.invoke(s, str1) as Double,
            convertToDoubleFun.invoke(s, str2) as Double,
        )

        println("arr : ${arr.joinToString { it.toString() }}")
        println("arr : ${a.joinToString { it.toString() }}")

        // arr.takeWhile {  }

        val oneTimePPGPacket = DoubleArray(2) { idx ->
            val str = arr.copyOfRange(idx * 3, idx * 3 + 3).joinToString("") { b ->
                String.format("%02X", b)
            }
            convertToDoubleFun.invoke(s, str) as Double
        }.toList()
        println("oneTimePPGPacket : ${oneTimePPGPacket.joinToString { it.toString() }}")
    }

}