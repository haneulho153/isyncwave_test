package com.imedisync.isyncwave.signal.filter

import com.imedisync.isyncwave.signal.filters.FilterSet
import org.junit.Assert
import org.junit.Test

class FilterByFilterUnitTest {
    fun getCarValue(): ArrayList<FloatArray> {
        var origin = ArrayList<FloatArray>()
        origin.add(floatArrayOf(78.815094f, -68.95714f, -38.113728f, -84.6727f, -114.626205f))
        origin.add(floatArrayOf(-2.259819f, -24.061f, -24.364368f, -32.142815f, -32.785866f))
        origin.add(floatArrayOf(881.0029f, -785.56006f, -440.4603f, -966.0639f, -1301.7382f))
        origin.add(floatArrayOf(-25.928192f, 19.676857f, 9.597266f, 23.861092f, 33.541546f))
        origin.add(floatArrayOf(-120.20459f, 109.710724f, 62.568665f,  135.16731f,  181.11276f))
        origin.add(floatArrayOf(-25.243515f, 9.944218f, 0.3363638f, 10.998951f, 19.89236f))
        origin.add(floatArrayOf(-136.18309f, 150.8694f, 96.867905f,  188.41824f, 242.00392f))
        origin.add(floatArrayOf(29.948326f, -15.046678f, -3.5756512f, -17.362663f, -28.100994f))
        origin.add(floatArrayOf(35.650753f, -21.520224f, -7.7844934f, -25.459673f, -38.450813f))
        origin.add(floatArrayOf(104.784805f, -84.68489f, -43.834564f, -103.28697f, -142.7068f))
        origin.add(floatArrayOf(60.08673f, -25.495552f, -2.5854158f, -28.604298f, -49.878395f))
        origin.add(floatArrayOf(-106.41145f, 134.74217f, 92.170135f, 169.6055f, 212.44875f))
        origin.add(floatArrayOf(30.112808f, 1.1622276f, 12.332747f, 4.172085f, -5.685528f))
        origin.add(floatArrayOf(-149.63573f, 155.14526f, 96.04642f, 192.92075f, 251.18684f))
        origin.add(floatArrayOf(-81.652374f, 82.226f, 50.03157f, 102.041916f, 133.69588f))
        origin.add(floatArrayOf(-176.14925f, 167.99188f, 98.748245f, 207.6623f, 275.40778f))
        origin.add(floatArrayOf(-426.16046f, 104.22621f, -56.553055f, 101.17413f, 247.6408f))
        origin.add(floatArrayOf(105.077965f, -72.537704f, -31.849426f, -87.13373f, -125.949524f))
        origin.add(floatArrayOf(-75.65092f, 162.1684f, 130.42168f, 208.70454f, 242.99168f))
        return origin
    }

    fun getTransverseValue(): ArrayList<FloatArray> {
        var origin = ArrayList<FloatArray>()
        origin.add(floatArrayOf(802.1878f, -716.6029f, -402.34656f, -881.39124f, -1187.1119f))
        origin.add(floatArrayOf(81.07492f, -44.89614f, -13.749359f, -52.52989f,  -81.84035f))
        origin.add(floatArrayOf(133.92328f, -174.93039f, -121.23227f, -220.56105f, -274.7898f))
        origin.add(floatArrayOf(906.93115f, -805.23694f,  -450.05756f, -989.925f,  -1335.2797f))
        origin.add(floatArrayOf(94.2764f, -90.03386f, -52.971397f,  -111.30621f,  -147.57121f))
        origin.add(floatArrayOf(-94.961075f, 99.7665f, 62.2323f, 124.16836f, 161.2204f))
        origin.add(floatArrayOf(110.939575f, -140.92517f, -96.53154f,  -177.41928f, -222.11156f))
        origin.add(floatArrayOf(-5.7024293f, 6.4735456f, 4.2088423f, 8.09701f, 10.34982f))
        origin.add(floatArrayOf(-69.13405f, 63.164665f, 36.05007f, 77.82729f, 104.25599f))
        origin.add(floatArrayOf(44.698074f, -59.189335f, -41.24915f, -74.68267f, -92.828415f))
        origin.add(floatArrayOf(166.49818f, -160.23772f, -94.755554f, -198.2098f, -262.32715f))
        origin.add(floatArrayOf(179.74854f, -153.98303f, -83.71367f, -188.74866f, -256.87238f))
        origin.add(floatArrayOf(-67.98335f, 72.919266f, 46.014847f, 90.87883f, 117.49097f))
        origin.add(floatArrayOf(94.49687f, -85.765884f, -48.716675f, -105.62038f, -141.71191f))
        origin.add(floatArrayOf(250.01122f, 63.76567f, 155.3013f, 106.48816f, 27.766998f))
        origin.add(floatArrayOf(105.763725f, -161.00616f, -118.08893f, -204.53246f, -248.67722f))
        origin.add(floatArrayOf(180.72888f, -234.7061f, -162.2711f,-295.83826f, -368.94122f))
        origin.add(floatArrayOf(350.50955f, 57.942184f, 186.97473f,  107.53041f, -4.649109f))
        return origin
    }

    fun getBananaValue(): ArrayList<FloatArray> {
        var banana = ArrayList<FloatArray>()
        banana.add(floatArrayOf(104.743286f, -88.634f, -47.710995f, -108.5338f, -148.16776f))
        banana.add(floatArrayOf(-61.578945f, 41.19708f, 17.38176f, 49.320763f, 71.99236f))
        banana.add(floatArrayOf(185.28648f, -176.66548f, -103.83091f, -218.38042f, -289.63766f))
        banana.add(floatArrayOf(-254.71368f, 227.68297f, 127.89584f, 280.05447f, 377.13635f))
        banana.add(floatArrayOf(22.983696f, -34.00522f, -24.700733f, -43.141766f, -52.678226f))
        banana.add(floatArrayOf(-85.330246f, 35.43977f, 2.9217796f, 39.60325f, 69.77075f))
        banana.add(floatArrayOf(236.23598f, -193.48743f, -101.333664f, -236.26659f, -325.2862f))
        banana.add(floatArrayOf(-100.49833f, 5.8234863f, -31.673431f, -1.0422516f, 32.416107f))
        banana.add(floatArrayOf(-802.1878f, 716.6029f, 402.34656f, 881.39124f, 1187.1119f))
        banana.add(floatArrayOf(851.0546f, -770.5134f, -436.88464f, -948.70123f, -1273.6372f))
        banana.add(floatArrayOf(-0.1644826f, -16.208904f, -15.908399f, -21.534748f, -22.415466f))
        banana.add(floatArrayOf(-74.96516f, 73.699936f, 44.182175f, 91.30581f, 120.264f))
        banana.add(floatArrayOf(133.92328f, -174.93039f, -121.23227f, -220.56105f, -274.7898f))
        banana.add(floatArrayOf(-29.771637f, 16.127228f, 4.697769f, 18.812744f, 29.555176f))
        banana.add(floatArrayOf(319.74902f, 30.51596f, 148.72319f, 68.431366f, -35.192047f))
        banana.add(floatArrayOf(-350.50955f, -57.942184f, -186.97473f, -107.53041f, 4.649109f))
        banana.add(floatArrayOf(-224.9894f, 194.3956f, 106.40323f, 238.45428f, 323.81958f))
        banana.add(floatArrayOf(186.43718f, -166.91089f, -93.866135f, -205.32889f, -276.40268f))
        return banana
    }

    fun getOriginValue(): ArrayList<FloatArray> {
        var origin = ArrayList<FloatArray>()
        origin.add(floatArrayOf(42.993565f, -39.929535f, -23.05286f, -49.260468f, -65.73352f))
        origin.add(floatArrayOf(-38.081352f, 4.966606f, -9.303501f, 3.269422f, 16.106823f))
        origin.add(floatArrayOf(845.1814f, -756.5325f, -425.3994f, -930.6517f, -1252.8455f))
        origin.add(floatArrayOf(-61.749725f, 48.704464f, 24.658134f, 59.273327f, 82.434235f))
        origin.add(floatArrayOf(-156.02612f, 138.73833f, 77.62953f, 170.57954f, 230.00545f))
        origin.add(floatArrayOf(-61.06505f, 38.971825f, 15.397232f, 46.411186f, 68.78505f))
        origin.add(floatArrayOf(-172.00462f, 179.897f, 111.92877f, 223.83047f, 290.8966f))
        origin.add(floatArrayOf(-5.8732076f, 13.980929f, 11.485217f, 18.049572f, 20.791695f))
        origin.add(floatArrayOf(-0.17077833f, 7.507384f, 7.276375f, 9.952562f, 10.4418745f))
        origin.add(floatArrayOf(68.96327f, -55.65728f, -28.773697f, -67.87473f, -93.81412f))
        origin.add(floatArrayOf(24.265196f, 3.532054f, 12.475452f, 6.807937f, -0.9857044f))
        origin.add(floatArrayOf(-142.23299f, 163.76978f, 107.231f, 205.01773f, 261.34143f))
        origin.add(floatArrayOf(-5.708725f, 30.189835f, 27.393616f, 39.58432f, 43.20716f))
        origin.add(floatArrayOf(-185.45726f, 184.17287f, 111.107285f, 228.33298f, 300.07953f))
        origin.add(floatArrayOf(-117.47391f, 111.2536f, 65.09244f, 137.45415f, 182.58856f))
        origin.add(floatArrayOf(-211.97078f, 197.01949f, 113.80911f, 243.07452f, 324.30048f))
        origin.add(floatArrayOf(-461.982f, 133.25381f, -41.492188f, 136.58636f, 296.53348f))
        origin.add(floatArrayOf(69.25643f, -43.5101f, -16.788559f, -51.72149f, -77.05684f))
        origin.add(floatArrayOf(-111.47245f, 191.196f, 145.48254f, 244.11678f, 291.88437f))
        return origin
    }

    @Test
    fun successByCarFilter() {
        val carData = FilterSet.carFilteringTest(getOriginValue())
        for (i in getBananaValue().indices) {
            Assert.assertArrayEquals(carData[i].toTypedArray(), getCarValue()[i].toTypedArray())
        }
    }

    @Test
    fun successByBananaFilter() {
        val bananaData = FilterSet.bananaFilteringTest(getOriginValue())
        for (i in getBananaValue().indices) {
            Assert.assertArrayEquals(bananaData[i].toTypedArray(), getBananaValue()[i].toTypedArray())
        }
    }

    @Test
    fun successByTransverseFilter() {
        val transverseData = FilterSet.transverseFilteringTest(getOriginValue())
        for (i in getBananaValue().indices) {
            Assert.assertArrayEquals(transverseData[i].toTypedArray(), getTransverseValue()[i].toTypedArray())
        }
    }
}
