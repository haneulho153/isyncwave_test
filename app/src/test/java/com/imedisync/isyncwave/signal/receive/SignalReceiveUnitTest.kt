package com.imedisync.isyncwave.signal.receive

import com.imedisync.isyncwave.common.util.iSyncMeUtil.setPPGDataAve
import com.imedisync.isyncwave.common.util.toDec
import com.imedisync.isyncwave.common.util.toHex
import com.imedisync.isyncwave.signal.BLESignalLoader
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.WaveDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Test
import java.math.BigInteger
import java.util.*

class SignalReceiveUnitTest {

    private lateinit var loader: BLESignalLoader

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        loader = BLESignalLoader.Builder()
            .waveDevice(WaveDevice.deviceFromFirmwareVer(""))
            .build()
    }

    @Test
    fun fd() {
        // [D3 3A A1 C7 20 EE D1 1D 9C 65 06 5C 1C F2 AB 02 DC E1 4B 7E A0 7F 14 5D 7F FF FF 98 62 96 DA D8 A9 0C 40 08 BD 7A E7 ED 79 5F 40 80 A2 0B 3A 7C 33 63 E9 C5 7F 8D D8 6E F3 FC 94 5A 04 75 96 F8 F5 EE 0C 4D 73 DC 47 AA 1A 1B BF 1B AB E4 47 C3 F3 73 9D E0 FA ED E4 06 11 EC EB FB AE B9 B0 30 E2 16 0B F8 CA 93 19 87 99 19 36 44 2E 2E 5D 1F 72 1A CE EA 70 DE 4E BD DB 30 2A F5 AE F6 CC C0 56 0A 59 F0 E3 29 9D 02 C5 EF 72 F6 37 F5 89 0A E6 42 D6 C1 A0 8B AE 23 D8 BB 1D 19 FE 55 A6 E0 70 A4 E2 CB 5F 1B 71 AF 06 A2 3F DD 14 1F D8 41 62 DB 08 D6 65 C4 57 18 EB 50 1B 6A 58 42 9A 21 7D 58 E5 7F FF FF B2 19 4E E1 29 2C FE 6D 30 B7 E8 BD C7 4D FE 3A 0B 0B EE 80 5A 31 3D 61 D4 52 73 EC BC C6 00 3D 3E 00 3D 3A]
        // [DD 14 1F D8 41 62 DB 08 D6 65 C4 57 18 EB 50 1B 6A 58 42 9A 21 7D 58 E5 7F FF FF B2 19 4E E1 29 2C FE 6D 30 B7 E8 BD C7 4D FE 3A 0B 0B EE 80 5A 31 3D 61 D4 52 73 EC BC C6 00 8C DF 0A 85 82 FF AD A6 1A 2A CE F2 4F 3E 10 55 03 37 44 5E 61 EC B9 7F FF FF 06 66 8A 1D 53 C6 EC 44 36 C5 E3 1B DD 7C 85 FC 37 C8 F7 22 D4 1C 21 98 15 B0 CA 1B BA DF F1 D6 FF 07 EE 7F 01 4C B7 E9 A0 A2 E0 7A 77 FD CF 87 F3 79 CE E6 FE 0A 69 F9 D7 32 89 36 33 42 D6 CE 7D E0 DF 38 76 D8 97 D7 DE D0 3B E2 3A C0 E5 DD A2 2F E1 85 1A E4 19 0E 34 30 0D ED 88 F5 49 75 6C AC 4F 3B 03 FF 12 17 03 5B 8B 27 74 E9 D1 7F FF FF F1 6C EF 31 18 66 2A B0 BE 08 E1 D7 D4 22 BF 2B 56 4F F0 0A 42 36 73 00 D9 B5 42 E5 C0 FF 00 3D 3F 00 3D 3D]
        // [0E 34 30 0D ED 88 F5 49 75 6C AC 4F 3B 03 FF 12 17 03 5B 8B 27 74 E9 D1 7F FF FF F1 6C EF 31 18 66 2A B0 BE 08 E1 D7 D4 22 BF 2B 56 4F F0 0A 42 36 73 00 D9 B5 42 E5 C0 FF 40 88 04 4B C6 DD 02 C8 F6 4A AB ED 22 4D 60 0E 78 15 60 D9 99 5E 86 1C 6B 7C 21 36 A4 D8 67 3F A8 3F 22 3D 41 D4 86 DA 64 56 E7 5E 9F E6 2E 58 2A 25 1E F6 D9 4F E9 CF E7 3C CB C5 5D C4 5A 13 05 59 05 1A A2 F5 C4 FE 11 C4 0F FE 63 89 B0 A8 06 CA F6 76 67 7A 37 72 93 41 20 17 2E 7F 8D 34 FA A8 BA B4 25 B1 D2 BC B6 FA AC F0 3F D9 E2 0B 24 5A 19 DB 00 20 14 96 F4 46 67 74 29 EF 46 DD 86 2A 85 99 3D 3E EA 57 76 C4 50 A1 0C EF 72 DB 27 18 12 49 F9 92 79 01 6C F9 90 61 42 C8 A8 E4 57 FF 44 F4 1E DD 53 99 D7 22 44 00 3D 3A 00 3D 38]
        // [19 DB 00 20 14 96 F4 46 67 74 29 EF 46 DD 86 2A 85 99 3D 3E EA 57 76 C4 50 A1 0C EF 72 DB 27 18 12 49 F9 92 79 01 6C F9 90 61 42 C8 A8 E4 57 FF 44 F4 1E DD 53 99 D7 22 44 07 DB 27 0C A6 05 E4 31 BE 57 12 A6 2C 41 FE 23 38 8C 35 8C 2B 68 05 6D 55 A2 0B DB 4D CD 0A C3 15 32 2C A3 79 9A E4 FA AD 39 61 00 72 DB 3F E8 28 F0 08 D2 6E 4E C5 5D 29 1B B5 1C 32 6F F7 13 E2 AB EE 53 21 EB FB 72 08 78 BB CD 7C 69 A2 91 77 84 FB E5 67 CE E3 44 CD CA 0D 9F 9D 7F FF FF 2F 2B 5E 10 C3 D6 E3 4D B2 E8 AC FA 57 64 7C 15 F1 0E 03 A5 C3 02 1F 06 FC F4 E4 68 A3 B4 3D 58 D8 19 23 E2 24 00 4E 47 E4 99 F1 61 38 FA 12 74 13 6B 2B 36 B2 82 7D 95 0D 14 8D 9E 5E 55 80 F3 CB F3 38 49 55 F4 69 1A EA A4 50 00 3D 3A 00 3D 3A]
        val data =
            "D3 3A A1 C7 20 EE D1 1D 9C 65 06 5C 1C F2 AB 02 DC E1 4B 7E A0 7F 14 5D 7F FF FF 98 62 96 DA D8 A9 0C 40 08 BD 7A E7 ED 79 5F 40 80 A2 0B 3A 7C 33 63 E9 C5 7F 8D D8 6E F3 FC 94 5A 04 75 96 F8 F5 EE 0C 4D 73 DC 47 AA 1A 1B BF 1B AB E4 47 C3 F3 73 9D E0 FA ED E4 06 11 EC EB FB AE B9 B0 30 E2 16 0B F8 CA 93 19 87 99 19 36 44 2E 2E 5D 1F 72 1A CE EA 70 DE 4E BD DB 30 2A F5 AE F6 CC C0 56 0A 59 F0 E3 29 9D 02 C5 EF 72 F6 37 F5 89 0A E6 42 D6 C1 A0 8B AE 23 D8 BB 1D 19 FE 55 A6 E0 70 A4 E2 CB 5F 1B 71 AF 06 A2 3F DD 14 1F D8 41 62 DB 08 D6 65 C4 57 18 EB 50 1B 6A 58 42 9A 21 7D 58 E5 7F FF FF B2 19 4E E1 29 2C FE 6D 30 B7 E8 BD C7 4D FE 3A 0B 0B EE 80 5A 31 3D 61 D4 52 73 EC BC C6 00 3D 3E 00 3D 3A"
        val arr = data.split("\\s+".toRegex()).toTypedArray()
        var tmp = 0
        var i = 0
        val older = ArrayList<Double>()
        // for (i in 0 until 224) {
        while (i < 224) {
            for (e in 0..18) {
                val h1 = arr[i + (e * 3) + 0]
                val h2 = arr[i + (e * 3) + 1]
                val h3 = arr[i + (e * 3) + 2]
                // if (tmp < 36) {
                //     println("h1 : [$h1 $h2 $h3]")
                // }
                val eggData = hexToDec(h1 + h2 + h3) as Double
                // println("eggData : [$eggData]")
                older.add(eggData)
                tmp++
            }
            println("-")
            i += 57
        }

        // val arr2 = data.split(" ").toMutableList()
        // val newer = ArrayList<Double>()
        // for (i in 0 until 4) {
        //     for (e in 0 until 19) {
        //         // arr2.subList(0, )
        //         // arr2.remove
        //         for (j in 0 until 3) {
        //             // arr2.removeAt(0)
        //             arr2.removeFirst()
        //         }
        //
        //     }
        // }

        // D3 3A A1, C7 20 EE, D1 1D 9C, 65 06 5C, 1C F2 AB, 02 DC E1, 4B 7E A0, 7F 14 5D, 7F FF FF, 98 62 96, DA D8 A9, 0C 40 08, BD 7A E7, ED 79 5F, 40 80 A2, 0B 3A 7C, 33 63 E9, C5 7F 8D, D8 6E F3,
        // FC 94 5A, 04 75 96, F8 F5 EE, 0C 4D 73, DC 47 AA, 1A 1B BF, 1B AB E4, 47 C3 F3, 73 9D E0, FA ED E4, 06 11 EC, EB FB AE, B9 B0 30, E2 16 0B, F8 CA 93, 19 87 99, 19 36 44, 2E 2E 5D, 1F 72 1A,
        // CE EA 70, DE 4E BD, DB 30 2A, F5 AE F6, CC C0 56, 0A 59 F0, E3 29 9D, 02 C5 EF, 72 F6 37, F5 89 0A, E6 42 D6, C1 A0 8B, AE 23 D8, BB 1D 19, FE 55 A6, E0 70 A4, E2 CB 5F, 1B 71 AF, 06 A2 3F,
        // DD 14 1F, D8 41 62, DB 08 D6, 65 C4 57, 18 EB 50, 1B 6A 58, 42 9A 21, 7D 58 E5, 7F FF FF, B2 19 4E, E1 29 2C, FE 6D 30, B7 E8 BD, C7 4D FE, 3A 0B 0B, EE 80 5A, 31 3D 61, D4 52 73, EC BC C6,
        // 00 3D 3E 00 3D 3A

        // println("older : [${older.joinToString(",") { it.toString() }}]")
        // 1줄
        // h1 : [D3 3A A1]
        // h1 : [C7 20 EE]
        // h1 : [D1 1D 9C]
        // h1 : [65 06 5C]
        // h1 : [1C F2 AB]
        // h1 : [02 DC E1]
        // h1 : [4B 7E A0]
        // h1 : [7F 14 5D]
        // h1 : [7F FF FF]
        // h1 : [98 62 96]
        // h1 : [DA D8 A9]
        // h1 : [0C 40 08]
        // h1 : [BD 7A E7]
        // h1 : [ED 79 5F]
        // h1 : [40 80 A2]
        // h1 : [0B 3A 7C]
        // h1 : [33 63 E9]
        // h1 : [C5 7F 8D]
        // h1 : [D8 6E F3]
        // 2줄
        // h1 : [FC 94 5A]
        // h1 : [04 75 96]
        // h1 : [F8 F5 EE]
        // h1 : [0C 4D 73]
        // h1 : [DC 47 AA]
        // h1 : [1A 1B BF]
        // h1 : [1B AB E4]
        // h1 : [47 C3 F3]
        // h1 : [73 9D E0]
        // h1 : [FA ED E4]
        // h1 : [06 11 EC]
        // h1 : [EB FB AE]
        // h1 : [B9 B0 30]
        // h1 : [E2 16 0B]
        // h1 : [F8 CA 93]
        // h1 : [19 87 99]
        // h1 : [19 36 44]
    }

    private fun hexToDec(hex: String): Number {
        val h = hex.uppercase(Locale.getDefault())
        // Check if high bit is set.
        val isNegative = h.startsWith("8") || h.startsWith("9") ||
                h.startsWith("A") || h.startsWith("B") ||
                h.startsWith("C") || h.startsWith("D") ||
                h.startsWith("E") || h.startsWith("F")
        return if (isNegative) {
            // Negative number
            val subtrahend = BigInteger.ONE.shiftLeft(h.length * 4)
            // (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000 / 2496)
            BigInteger(h, 16).subtract(subtrahend).toLong() * 0.000217213
        } else {
            // Positive number
            // (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000 / 2496)
            BigInteger(h, 16).toLong() * 0.000217213
        }
    }

    @Test
    fun bytesTest() {
        // [39, -110, -9, 124, 112, -71, 127, -4, 0, -21, 35, 44, 39, -71, -100, 43, 34, -2, -119, -44, -26, -127, 110, 9, -128, 0, 0, -89, -44, -34, -123, 111, -41, 35, 40, -128, 111, -111, 10, 49, 82, -63, 86, 121, 12, 54, -92, 75, 22, -25, 38, 53, 7, -5, 69, -107, -17, 72, -109, 102, 42, -64, -62, 38, -1, 41, 8, 111, 25, -4, 101, 14, -3, -121, 71, -28, -32, 112, -38, 67, 125, -100, -13, 4, 6, 105, 45, -21, -40, -78, 68, 48, -116, 45, -125, 6, -19, -91, 5, -49, 16, -27, -19, -84, 25, -72, 86, -102, -30, -94, -120, -47, 67, -94, 88, -122, -46, -21, 13, 125, -47, 99, -18, 24, 12, 40, -44, -3, -81, -22, -63, -1, 75, 7, -97, 77, -69, 51, -47, 89, 119, 109, 26, 29, 116, 61, 38, 62, 100, -50, -19, 120, 8, -43, 45, 16, -110, 56, -82, -44, -117, -31, -118, 51, 97, -55, 109, 119, -66, -120, -65, 49, -56, -41, 53, -128, -104, 57, 64, 12, -3, -66, -99, -19, -35, 107, 14, -36, 6, -6, -14, -40, -13, 61, -119, -83, 104, -39, 30, -101, 83, 24, -12, -29, 17, 67, -61, 21, 20, 85, 16, -76, -44, 25, 30, -64, 34, -58, -95, -28, -54, -36, 18, -8, 81, 42, 81, -48, 0, 0, 0, 0, 0, 0]
        // [27 92 F7 7C 70 B9 7F FC 00 EB 23 2C 27 B9 9C 2B 22 FE 89 D4 E6 81 6E 09 80 00 00 A7 D4 DE 85 6F D7 23 28 80 6F 91 0A 31 52 C1 56 79 0C 36 A4 4B 16 E7 26 35 07 FB 45 95 EF 48 93 66 2A C0 C2 26 FF 29 08 6F 19 FC 65 0E FD 87 47 E4 E0 70 DA 43 7D 9C F3 04 06 69 2D EB D8 B2 44 30 8C 2D 83 06 ED A5 05 CF 10 E5 ED AC 19 B8 56 9A E2 A2 88 D1 43 A2 58 86 D2 EB 0D 7D D1 63 EE 18 0C 28 D4 FD AF EA C1 FF 4B 07 9F 4D BB 33 D1 59 77 6D 1A 1D 74 3D 26 3E 64 CE ED 78 08 D5 2D 10 92 38 AE D4 8B E1 8A 33 61 C9 6D 77 BE 88 BF 31 C8 D7 35 80 98 39 40 0C FD BE 9D ED DD 6B 0E DC 06 FA F2 D8 F3 3D 89 AD 68 D9 1E 9B 53 18 F4 E3 11 43 C3 15 14 55 10 B4 D4 19 1E C0 22 C6 A1 E4 CA DC 12 F8 51 2A 51 D0 00 00 00 00 00 00]
        val bytes = byteArrayOf(
            39, -110, -9, 124, 112, -71, 127, -4, 0, -21,
            35, 44, 39, -71, -100, 43, 34, -2, -119, -44,
            -26, -127, 110, 9, -128, 0, 0, -89, -44, -34,
            -123, 111, -41, 35, 40, -128, 111, -111, 10, 49,
            82, -63, 86, 121, 12, 54, -92, 75, 22, -25,
            38, 53, 7, -5, 69, -107, -17, 72, -109, 102,
            42, -64, -62, 38, -1, 41, 8, 111, 25, -4,
            101, 14, -3, -121, 71, -28, -32, 112, -38, 67,
            125, -100, -13, 4, 6, 105, 45, -21, -40, -78,
            68, 48, -116, 45, -125, 6, -19, -91, 5, -49,
            16, -27, -19, -84, 25, -72, 86, -102, -30, -94,
            -120, -47, 67, -94, 88, -122, -46, -21, 13, 125,
            -47, 99, -18, 24, 12, 40, -44, -3, -81, -22,
            -63, -1, 75, 7, -97, 77, -69, 51, -47, 89,
            119, 109, 26, 29, 116, 61, 38, 62, 100, -50,
            -19, 120, 8, -43, 45, 16, -110, 56, -82, -44,
            -117, -31, -118, 51, 97, -55, 109, 119, -66, -120,
            -65, 49, -56, -41, 53, -128, -104, 57, 64, 12,
            -3, -66, -99, -19, -35, 107, 14, -36, 6, -6,
            -14, -40, -13, 61, -119, -83, 104, -39, 30, -101,
            83, 24, -12, -29, 17, 67, -61, 21, 20, 85,
            16, -76, -44, 25, 30, -64, 34, -58, -95, -28,
            -54, -36, 18, -8, 81, 42, 81, -48, 0, 0,
            0, 0, 0, 0
        )
        val toHex = bytes.toHex(" ")
        println("toHex 1\t: [$toHex]")

        val direct = bytes.map { String.format("%02X", it) }.toMutableList()
        direct.removeFirst()
        direct.removeFirst()
        direct.removeFirst()
        val dStr = direct.joinToString(" ") { it }

        println("dStr \t: [$dStr]")
    }

    @Test
    fun realTimeFilterTest() {
        // 이 테스트는 수치의 유사성만 확인 하는 용도로 만듦
        // 정확한 데이터 체크는 안되었다.
        val data =
            "D3 3A A1 C7 20 EE D1 1D 9C 65 06 5C 1C F2 AB 02 DC E1 4B 7E A0 7F 14 5D 7F FF FF 98 62 96 DA D8 A9 0C 40 08 BD 7A E7 ED 79 5F 40 80 A2 0B 3A 7C 33 63 E9 C5 7F 8D D8 6E F3 FC 94 5A 04 75 96 F8 F5 EE 0C 4D 73 DC 47 AA 1A 1B BF 1B AB E4 47 C3 F3 73 9D E0 FA ED E4 06 11 EC EB FB AE B9 B0 30 E2 16 0B F8 CA 93 19 87 99 19 36 44 2E 2E 5D 1F 72 1A CE EA 70 DE 4E BD DB 30 2A F5 AE F6 CC C0 56 0A 59 F0 E3 29 9D 02 C5 EF 72 F6 37 F5 89 0A E6 42 D6 C1 A0 8B AE 23 D8 BB 1D 19 FE 55 A6 E0 70 A4 E2 CB 5F 1B 71 AF 06 A2 3F DD 14 1F D8 41 62 DB 08 D6 65 C4 57 18 EB 50 1B 6A 58 42 9A 21 7D 58 E5 7F FF FF B2 19 4E E1 29 2C FE 6D 30 B7 E8 BD C7 4D FE 3A 0B 0B EE 80 5A 31 3D 61 D4 52 73 EC BC C6 00 3D 3E 00 3D 3A"
        val data2 =
            "DD 14 1F D8 41 62 DB 08 D6 65 C4 57 18 EB 50 1B 6A 58 42 9A 21 7D 58 E5 7F FF FF B2 19 4E E1 29 2C FE 6D 30 B7 E8 BD C7 4D FE 3A 0B 0B EE 80 5A 31 3D 61 D4 52 73 EC BC C6 00 8C DF 0A 85 82 FF AD A6 1A 2A CE F2 4F 3E 10 55 03 37 44 5E 61 EC B9 7F FF FF 06 66 8A 1D 53 C6 EC 44 36 C5 E3 1B DD 7C 85 FC 37 C8 F7 22 D4 1C 21 98 15 B0 CA 1B BA DF F1 D6 FF 07 EE 7F 01 4C B7 E9 A0 A2 E0 7A 77 FD CF 87 F3 79 CE E6 FE 0A 69 F9 D7 32 89 36 33 42 D6 CE 7D E0 DF 38 76 D8 97 D7 DE D0 3B E2 3A C0 E5 DD A2 2F E1 85 1A E4 19 0E 34 30 0D ED 88 F5 49 75 6C AC 4F 3B 03 FF 12 17 03 5B 8B 27 74 E9 D1 7F FF FF F1 6C EF 31 18 66 2A B0 BE 08 E1 D7 D4 22 BF 2B 56 4F F0 0A 42 36 73 00 D9 B5 42 E5 C0 FF 00 3D 3F 00 3D 3D"

        val eegOriginAll = (0..19).map { ArrayList<Double>() } as ArrayList
        val eegFilteringAll = (0..19).map { ArrayList<Double>() } as ArrayList

        val olds = ArrayList<Double>()
        val old = olderFilter(data, eegOriginAll, eegFilteringAll)
        val old2 = olderFilter(data2, eegOriginAll, eegFilteringAll)

        for (i in 0 until 19) {
            for (j in 0 until old.size) {
                olds.add(old[j][i])
            }
        }

        for (i in 0 until 19) {
            for (j in 0 until old.size) {
                olds.add(old2[j][i])
            }
        }

        val news = ArrayList<Double>()

        var cnt = 0
        val l = BLESignalLoader.Builder().waveDevice(WaveDevice.deviceFromFirmwareVer("")).build()
        l.setListener(object : BLESignalLoader.SignalListener {
            override fun listen(
                containers: Array<FileSignalLoader.SignalContainer>,
                signalType: BLESignalLoader.SignalType, t: Long
            ) {
                for (i in 0 until 19) {
                    val c = containers[i]
                    for (j in 0 until 4) {
                        news.add(c.signals[j].toDouble())
                    }
                }
                cnt++
                // 수치를 보기 위해선 아래 주석을 풀어야 함
                // if (cnt == 2) {
                //     for (i in 0 until news.size) {
                //         println("idx : $i, n : ${news[i]}, o : ${olds[i]}")
                //     }
                // }
            }
        })
        l.onBioSignal(data.replace(" ", "").decodeHex())
        l.onBioSignal(data2.replace(" ", "").decodeHex())
    }

    private fun olderFilter(
        d: String,
        eegOriginAll: ArrayList<ArrayList<Double>>,
        eegFilteringAll: ArrayList<ArrayList<Double>>,
    ): LinkedList<List<Double>> {

        val chartQueue = LinkedList<List<Double>>()
        val addIndexArr =
            arrayOf(3, 4, 5, 13, 14, 15, 11, 16, 18, 1, 6, 10, 9, 8, 17, 7, 12, 0, 2)

        val arr = d.split("\\s+".toRegex()).toTypedArray()
        var i = 0
        while (i < 224) {
            val eegList = ArrayList<Double>()
            val eegSortList = arrayOfNulls<Double>(19)
            for (e in 0..18) {
                // 변환
                var eggData =
                    (arr[i + (e * 3) + 0] + arr[i + (e * 3) + 1] + arr[i + (e * 3) + 2]).toDec() as Double
                val eegOriginList = eegOriginAll[e]
                val eegFilterlist = eegFilteringAll[e]

                if (eegOriginList.size < 5) {
                    eegOriginList.add(eggData)
                    eegFilterlist.add(eggData)
                } else {
                    eegOriginList.add(eggData)

                    val notchSendData = ArrayList<Double>(3)
                    notchSendData.add(0, eegFilterlist[eegFilterlist.size - 4])
                    notchSendData.add(1, eegFilterlist[eegFilterlist.size - 3])
                    notchSendData.add(2, eegFilterlist[eegFilterlist.size - 2])
                    notchSendData.add(3, eegFilterlist[eegFilterlist.size - 1])

                    val realSendData = ArrayList<Double>(4)
                    realSendData.add(0, eegOriginList[eegOriginList.size - 5])
                    realSendData.add(1, eegOriginList[eegOriginList.size - 4])
                    realSendData.add(2, eegOriginList[eegOriginList.size - 3])
                    realSendData.add(3, eegOriginList[eegOriginList.size - 2])
                    realSendData.add(4, eegOriginList[eegOriginList.size - 1])

                    val notchData = notchFilter(notchSendData, realSendData).toDouble()
                    eegFilterlist.add(notchData)
                    eggData = notchData
                }
                eegSortList[addIndexArr[e]] = eggData
            }

            eegSortList.forEach { double ->
                eegList.add(double!!)
            }

            chartQueue.add(eegList)
            i += 57
        }
        return chartQueue
    }

    private fun notchFilter(
        notchSampleData: ArrayList<Double>,
        realSampleData: ArrayList<Double>
    ): Float {
        val ACoef = floatArrayOf(
            0.84131.toFloat(),
            (-0.21298).toFloat(),
            1.69610.toFloat(),
            (-0.21298).toFloat(),
            0.84131.toFloat()
        )
        val BCoef = floatArrayOf(
            1.0000.toFloat(),
            (-0.23084).toFloat(),
            1.66087.toFloat(),
            (-0.19298).toFloat(),
            0.70089.toFloat()
        )

        return ACoef[0] * realSampleData[4].toFloat() + ACoef[1] * realSampleData[3].toFloat() + ACoef[2] * realSampleData[2].toFloat() + ACoef[3] * realSampleData[1].toFloat() + ACoef[4] * realSampleData[0].toFloat() - BCoef[1] * notchSampleData[3].toFloat() - BCoef[2] * notchSampleData[2].toFloat() - BCoef[3] * notchSampleData[1].toFloat() - BCoef[4] * notchSampleData[0].toFloat()
    }


    @Test
    fun ppgAvgTest() {
        val data = doubleArrayOf(
            1.0, 2.0, 2.0, 3.0, 4.0,
            1.0, 2.0, 2.0, 3.0, 4.0,
            1.0, 2.0, 2.0, 3.0, 4.0,
            // 1.0, 2.0, 2.0, 3.0, 4.0,
            // 1.0, 2.0, 2.0, 3.0, 4.0,
            // 1.0, 2.0, 2.0, 3.0, 4.0,
            // 1.0, 2.0, 2.0, 3.0, 4.0,
            // 1.0, 2.0, 2.0, 3.0, 4.0,
        ).toList()

        val res = setPPGDataAve(data)
        println("res : $res")
    }

}

fun String.decodeHex(): ByteArray {
    check(length % 2 == 0) { "Must have an even length" }
    return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}



