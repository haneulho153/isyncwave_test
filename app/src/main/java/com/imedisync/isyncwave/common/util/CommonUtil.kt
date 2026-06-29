package com.imedisync.isyncwave.common.util

import android.annotation.TargetApi
import android.app.Activity
import android.app.ActivityManager
import android.app.ActivityManager.RunningTaskInfo
import android.app.AlertDialog
import android.content.*
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Point
import android.graphics.drawable.Drawable
import android.media.MediaScannerConnection
import android.media.MediaScannerConnection.MediaScannerConnectionClient
import android.net.ConnectivityManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.*
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.Html
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.style.URLSpan
import android.util.Base64
import android.util.DisplayMetrics
import android.util.Log
import android.util.TypedValue
import android.view.*
import android.view.View.OnTouchListener
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.EventBus
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.Logger.e
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.accessToken
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.clear
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import com.imedisync.isyncwave.view.login.UserStartActivity
import java.io.*
import java.math.BigInteger
import java.text.DecimalFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.*
import java.util.regex.Pattern

object CommonUtil {
    const val DOCUMENTS_DIR = "documents"
    private const val SECOND_TIMEMILLIS: Long = 1000
    private const val MINUTE_TIMEMILLIS = 60 * SECOND_TIMEMILLIS
    private const val HOUR_TIMEMILLIS = 60 * MINUTE_TIMEMILLIS
    private const val HALF_DAY_TIMEMILLIS = 12 * HOUR_TIMEMILLIS
    private const val DAY_TIMEMILLIS = 24 * HOUR_TIMEMILLIS

    var lastRealTime : Long = 0L
    var density = 1f
    var sServerErrorDialog: AlertDialog? = null
    var sAuthFailDialog: AlertDialog? = null
    var sNetworkErrorDialog: AlertDialog? = null
    var sFileErrorDialog: AlertDialog? = null
    private var sIsServerMaintenanceError = false
    private var sToast: Toast? = null
    const val SEC = 60
    const val MIN = 60
    const val HOUR = 24
    const val DAY = 30
    const val WEEK = 7
    const val MIN_CLICK_INTERVAL: Long = 1000  //1S
    var FILE_LIMIT_SIZE: Long = 10485760
    val eventBus = EventBus()
    private var mLastClickTime: Long = 0

    fun changeEDFRegDate(regDate: Long): String {
        val currentDate = Date(regDate)
        val dateFormat = SimpleDateFormat("yy.MM.YY")
        return dateFormat.format(currentDate)
    }


    fun changeDateFormat(regDate: String?, oldDateFormat: String?, newDateFormat: String?): String {
        val dateFormatprev = SimpleDateFormat(oldDateFormat)
        var d: Date? = null
        try {
            d = dateFormatprev.parse(regDate)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val dateFormat = SimpleDateFormat(newDateFormat)
        return dateFormat.format(d)
    }

    val currentDateAndTime: String
        get() {
            val dateFormat = SimpleDateFormat("yyyyMMdd'_'HHmmss", Locale.KOREA)
            val date = Date()
            return dateFormat.format(date)
        }

    val currentDate: String
        get() {
            val formatter = SimpleDateFormat("yyyy.MM.dd", Locale.KOREA)
            val date = Date()
            return formatter.format(date)
        }

    fun changeRegDate(regDate: Long): String {
        val currentDate = Date(regDate)
        val dateFormat = SimpleDateFormat("yyyy.MM.dd")
        return dateFormat.format(currentDate)
    }

    fun changeRegDateHourMin(regDate: Long): String {
        return SimpleDateFormat("hh:mm ").format(Date(regDate))
    }

    /**
     * App 버전명을 반환한다
     *
     * @return App versionName
     */
    val versionName: String
        get() {
            try {
                return packageInfo.versionName
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            return ""
        }

    /**
     * App 버전코드를 반환한다
     *
     * @return App versionCode
     */
    val versionCode: Int
        get() {
            try {
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    packageInfo.longVersionCode.toInt()
                } else packageInfo.versionCode
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            return -1
        }

    /**
     * App packageInfo를 반환한다
     *
     * @return App packageInfo
     * @throws PackageManager.NameNotFoundException
     */
    @get:Throws(PackageManager.NameNotFoundException::class)
    private val packageInfo: PackageInfo
        private get() = GlobalApplication.instance!!.packageManager.getPackageInfo(
                GlobalApplication.instance!!.packageName, 0)

    /**
     * 3G 연결 확인
     *
     * @return
     */
    val isCurrMobileNetwork: Boolean
        get() = isNetworkConnected(ConnectivityManager.TYPE_MOBILE)

    /**
     * WIFI 연결 확인
     *
     * @return
     */
    val isCurrWifiNetwork: Boolean
        get() = isNetworkConnected(ConnectivityManager.TYPE_WIFI)

    /**
     * WIMAX 연결 확인
     *
     * @return
     */
    val isCurrWimaxNetwork: Boolean
        get() = isNetworkConnected(ConnectivityManager.TYPE_WIMAX)

    private fun isNetworkConnected(type: Int): Boolean {
        val connectivityManager = GlobalApplication.instance!!.getSystemService(
                Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.type == type
    }

    /**
     * 네트워크 연결 가능한지 확인
     *
     * @return
     */
    val isCurrNetwork: Boolean
        get() = isCurrMobileNetwork || isCurrWifiNetwork || isCurrWimaxNetwork

    /**
     * 네트워크 타입 반환
     *
     * @param context
     * @return
     */
    fun getConnectivityStatus(context: Context): Int {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo?.type ?: -1
    }

    /**
     * Device Locale 가져오기
     *
     * @return
     */
    @JvmStatic
    val userLocale: Locale
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Locale.getDefault(Locale.Category.DISPLAY)
        } else {
            Locale.getDefault()
        }

    /**
     * Device Language 가져오기
     *
     * @return
     */
    val userLocaleLanguage: String
        get() = userLocale.language

    /**
     * Device Country 가져오기
     *
     * @return
     */
    val userLocaleCountry: String
        get() = userLocale.country

    /**
     * Play Store 이동
     *
     * @param activity
     * @param packageName
     */
    fun checkWifiConnect(): Boolean {
        val cm =  GlobalApplication.instance!!.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }

    fun goPlayStore(activity: Activity?, packageName: String) {
        if (activity != null && !activity.isFinishing) {
            try {
                var intent: Intent
                try {
                    intent = Intent(Intent.ACTION_VIEW)
                    intent.addCategory(Intent.CATEGORY_DEFAULT)
                    intent.data = Uri.parse("market://details?id=$packageName")
                    activity.startActivity(intent)
                } catch (anfe: ActivityNotFoundException) {
                    intent = Intent(Intent.ACTION_VIEW)
                    intent.addCategory(Intent.CATEGORY_DEFAULT)
                    intent.data = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                    activity.startActivity(intent)
                }
            } catch (e: Exception) {
                e("", e)
            }
        }
    }

    fun getPixelFromDp(dp: Int): Int {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp.toFloat(),
                GlobalApplication.instance!!.resources.displayMetrics
        ).toInt()
    }

    /**
     * 웹브라우져 호출
     *
     * @param activity
     * @param url
     */
    fun callWebbrowser(activity: Activity, url: String?) {
        try {
            val browserLaunch = Intent(Intent.ACTION_VIEW)
            browserLaunch.data = Uri.parse(url)
            browserLaunch.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            activity.startActivity(browserLaunch)
        } catch (e: Exception) {
        }
    }

    /**
     * E-mail 연동
     *
     * @param context
     * @param mailAddrs
     * @param title
     */
    fun sendEmail(context: Context, mailAddrs: Array<String?>?, title: String?) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "plain/text"
        intent.putExtra(Intent.EXTRA_EMAIL, mailAddrs) // 받는사람
        intent.putExtra(Intent.EXTRA_SUBJECT, title) // 제목
        context.startActivity(intent)
    }

    /**
     * E-mail 연동
     *
     * @param context
     * @param email
     */
    fun sendEmail(context: Context, email: String?) {
        val uri = Uri.parse(String.format("mailto:%1\$s", email))
        val intent = Intent(Intent.ACTION_SENDTO, uri)
        context.startActivity(intent)
    }

    /**
     * 전화 앱 연동
     *
     * @param activity
     * @param number
     */
    fun callDial(activity: Activity, number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        activity.startActivity(intent)
    }
    /**
     * 전화 연결
     * @param activity
     * @param number
     */
    /*    public static void callPhone(Activity activity, String number) {
        Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number));
        activity.startActivity(intent);
    }*/
    /**
     * 현재 앱이 실행중인지 여부
     *
     * @param context
     * @return
     */
    fun isRunningApplication(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val infos: List<RunningTaskInfo>
        infos = activityManager.getRunningTasks(1)
        for (info in infos) {
            if (info.baseActivity!!.packageName == context.packageName) {
                return true
            }
        }
        return false
    }

    /**
     * 현재 Message 앱이 실행중인지 여부
     *
     * @param context
     * @return
     */
    fun isRunningMessageApplication(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val infos: List<RunningTaskInfo>
        infos = activityManager.getRunningTasks(1)
        for (info in infos) {
            val arrStr = info.baseActivity!!.packageName.split("\\.".toRegex()).toTypedArray()
            for (ii in arrStr.indices) {
                if (arrStr[ii] == "mms") {
                    return true
                }
            }
        }
        return false
    }

    /**
     * 현재 앱이 실행중인지 여부
     *
     * @param context
     * @param className
     * @return
     */
    fun isRunningApplication(context: Context, className: String): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val infos: List<RunningTaskInfo>
        infos = activityManager.getRunningTasks(100)
        for (info in infos) {
            if (info.baseActivity!!.packageName == context.packageName && info.baseActivity!!.className != className) {
                return true
            }
        }
        return false
    }

    /**
     * 현재 앱이 실행중인지 여부
     *
     * @param context
     * @param classNameList
     * @return
     */
    @JvmStatic
    fun isRunningApplication(context: Context, classNameList: List<String?>): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val infos: List<RunningTaskInfo>
        infos = activityManager.getRunningTasks(100)
        for (info in infos) {
            if (info.baseActivity!!.packageName == context.packageName && !classNameList.contains(info.baseActivity!!.className)) {
                return true
            }
        }
        return false
    }

    /**
     * 현재 앱이 실행중인지 여부
     *
     * @param context
     * @param className
     * @return
     */
    fun isTopActivity(context: Context, className: String): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val infos: List<RunningTaskInfo>
        infos = activityManager.getRunningTasks(100)
        for (info in infos) {
            if (info.topActivity!!.className == className) {
                return true
            }
        }
        return false
    }

    fun getTopActivity(context: Context): String {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = manager.getRunningTasks(1)
        val componentName = info[0].topActivity
        val ActivityName = componentName!!.shortClassName.substring(1)
        Log.d("getTopActivity", "$ActivityName ")
        return ActivityName
    }

    /**
     * dimen 값을 가져온다
     *
     * @param resourceId dimen timelineId
     * @return dimen
     */
    fun getDimen(resourceId: Int): Int {
        return GlobalApplication.instance!!.resources.getDimensionPixelSize(resourceId)
    }

    /**
     * 디바이스 디스플레이 사이즈를 반환한다.
     *
     * @return Point
     */
    val displaySize: Point
        get() {
            val point = Point()
            val windowManager = GlobalApplication.instance!!.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            if (windowManager != null) {
                val display = windowManager.defaultDisplay
                display?.getSize(point)
            }
            return point
        }

    /**
     * 디바이스 방향이 Portrait 상태인지 확인한다
     *
     * @return isPortrait
     */
    val isOrientationPortrait: Boolean
        get() = GlobalApplication.instance!!.resources.configuration.orientation ==
                Configuration.ORIENTATION_PORTRAIT

    /**
     * 소프트 키보드를 띄운다
     */
    fun showKeyboard(view: View) {
        view.requestFocus()
        (view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .showSoftInput(view, InputMethodManager.SHOW_FORCED)
    }

    /**
     * 소프트 키보드를 숨긴다
     */
    @JvmStatic
    fun hideKeyboard(view: View) {
        try {
            (view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(view.windowToken, 0)
        } catch (e: Exception) {
        }
    }

    fun isKeyboard(view: View): Boolean {
        try {
            return (view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).isActive
        } catch (e: NullPointerException) {
        }
        return true
    }

    fun hasPermission(permission: String?): Boolean {
        return !(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                GlobalApplication.instance!!.checkSelfPermission(permission!!) !=
                PackageManager.PERMISSION_GRANTED)
    }

    @JvmStatic
    fun showToast(stringResourceId: Int) {
        Handler(Looper.getMainLooper()).post {
            if (sToast == null) {
                sToast = Toast.makeText(GlobalApplication.instance!!, "", Toast.LENGTH_SHORT)
            }
            sToast!!.setText(stringResourceId)
            sToast!!.duration = Toast.LENGTH_SHORT
            sToast!!.show()
        }
    }

    fun showToast(msg: String?, duration: Int) {
        Handler(Looper.getMainLooper()).post {
            if (sToast == null) {
                sToast = Toast.makeText(GlobalApplication.instance!!, "", duration)
            }
            sToast!!.setText(msg)
            sToast!!.duration = duration
            sToast!!.show()
        }
    }

    fun showToastShort(msg: String?) {
        Handler(Looper.getMainLooper()).post {
            if (sToast == null) {
                sToast = Toast.makeText(GlobalApplication.instance!!, "", Toast.LENGTH_SHORT)
            }
            sToast!!.setText(msg)
            sToast!!.duration = Toast.LENGTH_SHORT
            sToast!!.show()
        }
    }

    @JvmStatic
    fun showToastLong(msg: String?) {
        Handler(Looper.getMainLooper()).post {
            if (sToast == null) {
                sToast = Toast.makeText(GlobalApplication.instance!!, "", Toast.LENGTH_LONG)
            }
            sToast!!.setText(msg)
            sToast!!.duration = Toast.LENGTH_LONG
            sToast!!.show()
        }
    }
    /*    public static String getDevicesUUID(Context mContext){
        final TelephonyManager tm = (TelephonyManager) mContext.getSystemService(Context.TELEPHONY_SERVICE);
        final String tmDevice, tmSerial, androidId;
        tmDevice = "" + tm.getDeviceId();
        tmSerial = "" + tm.getSimSerialNumber();
        androidId = "" + Settings.Secure.getString(mContext.getContentResolver(), Settings.Secure.ANDROID_ID);
        UUID deviceUuid = new UUID(androidId.hashCode(), ((long)tmDevice.hashCode() << 32) | tmSerial.hashCode());
        String deviceId = deviceUuid.toString();
        return deviceId;
    }*/
    /**
     * DP 값을 PX 값으로 변경 해 준다.
     */
    fun convertDpToPx(dp: Float, context: Context): Int {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.resources.displayMetrics).toInt()
    }

    /**
     * PX값을 DP 로 변환한다.
     *
     * @param px
     * @param context
     * @return
     */
    fun pxToDp(px: Float, context: Context): Float {
        val resources = context.resources
        val metrics = resources.displayMetrics
        return px / (metrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)
    }

    @JvmStatic
    fun dpToPx(context: Context, dp: Float): Float {
        val displayMetrics = context.resources.displayMetrics
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, displayMetrics).toInt().toFloat()
    }

    /**
     * values colors 에 있는 리소스를 가져온다.
     */
    fun getColorResource(context: Context, id: Int): Int {
        val version = Build.VERSION.SDK_INT
        return if (version >= 23) {
            ContextCompat.getColor(context, id)
        } else {
            context.resources.getColor(id)
        }
    }

    /**
     * display 가로 사이즈를 가져온다.
     */
    fun getScreenWidth(context: Context): Int {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        val size = Point()
        display.getSize(size)
        return size.x
    }

    /**
     * display 세로 사이즈를 가져온다.
     */
    fun getScreenHeight(context: Context): Int {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        val size = Point()
        display.getSize(size)
        return size.y
    }

    fun dp(value: Float): Int {
        return Math.ceil(density * value.toDouble()).toInt()
    }

    /**
     * Drawable 리소스를 가져온다.
     */
    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    fun getDrawable(context: Context, id: Int): Drawable {
        val version = Build.VERSION.SDK_INT
        return if (version >= Build.VERSION_CODES.LOLLIPOP) {
            context.resources.getDrawable(id, context.theme)
        } else {
            context.resources.getDrawable(id)
        }
    }

    /**
     * Color 리소스를 가져온다.
     */
    fun getColor(context: Context, id: Int): Int {
        val version = Build.VERSION.SDK_INT
        return if (version >= 23) {
            ContextCompat.getColor(context, id)
        } else {
            context.resources.getColor(id)
        }
    }

    /**
     * 이미지 회전을 위한 Util
     */
    fun rotateImage(src: Bitmap, degree: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degree)
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    }

    //    public static void runOnUIThread(Runnable runnable) {
    //        runOnUIThread(runnable, 0);
    //    }
    //
    //    public static void runOnUIThread(Runnable runnable, long delay) {
    //        if (delay == 0) {
    //            GlobalApplication.applicationHandler.post(runnable);
    //        } else {
    //            GlobalApplication.applicationHandler.postDelayed(runnable, delay);
    //        }
    //    }
    fun cancelRunOnUIThread(runnable: Runnable?) {
        GlobalApplication.applicationHandler!!.removeCallbacks(runnable!!)
    }

    /**
     * Media Scanning
     *
     * @param fullpath
     */
    fun setMediaScanningToFile(context: Context?, fullpath: String?) {
        ScanListener(context, fullpath)
    }

    /**
     * get file path to local
     *
     * @param context
     * @param uri
     * @return
     */
    @TargetApi(Build.VERSION_CODES.KITKAT)
    fun getPath(context: Context, uri: Uri): String? {
        val isKitKat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT
        if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
            if (isExternalStorageDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":".toRegex()).toTypedArray()
                val type = split[0]
                if ("primary".equals(type, ignoreCase = true)) {
                    return Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                }
            } else if (isDownloadsDocument(uri)) {
                val id = DocumentsContract.getDocumentId(uri)
                if (id != null && id.startsWith("raw:")) {
                    return id.substring(4)
                }
                val contentUriPrefixesToTry = arrayOf(
                        "content://downloads/public_downloads",
                        "content://downloads/my_downloads",
                        "content://downloads/all_downloads"
                )
                for (contentUriPrefix in contentUriPrefixesToTry) {
                    val contentUri = ContentUris.withAppendedId(Uri.parse(contentUriPrefix), java.lang.Long.valueOf(id))
                    try {
                        val path = getDataColumn(context, contentUri, null, null)
                        if (path != null) {
                            return path
                        }
                    } catch (e: Exception) {
                        //return null;
                    }
                }

                // path could not be retrieved using ContentResolver, therefore copy file to accessible cache using streams
                val fileName = getFileName(context, uri)
                val cacheDir = getDocumentCacheDir(context)
                val file = generateFileName(fileName, cacheDir)
                var destinationPath: String? = null
                if (file != null) {
                    destinationPath = file.absolutePath
                    saveFileFromUri(context, uri, destinationPath)
                }
                return destinationPath
            } else if (isMediaDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":".toRegex()).toTypedArray()
                val type = split[0]
                var contentUri: Uri? = null
                if ("image" == type) {
                    contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                } else if ("video" == type) {
                    contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                } else if ("audio" == type) {
                    contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                }
                val selection = "_id=?"
                val selectionArgs = arrayOf(
                        split[1]
                )
                return getDataColumn(context, contentUri, selection, selectionArgs)
            }
        } else if ("content".equals(uri.scheme, ignoreCase = true)) {
            if ("com.google.android.apps.docs.storage.legacy" == uri.authority) {
                try {
                    val mimeType = context.contentResolver.getType(uri)
                    val returnCursor = context.contentResolver.query(uri, null, null, null, null)
                    val nameIndex = returnCursor!!.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE)
                    returnCursor.moveToFirst()
                    val fileName = returnCursor.getString(nameIndex)
                    val fileSize = java.lang.Long.toString(returnCursor.getLong(sizeIndex))
                    val input = context.contentResolver.openInputStream(uri)
                    val filePath = Environment.getExternalStorageDirectory().absolutePath + "/googledrive/notify.PNG"
                    val filedir = File(Environment.getExternalStorageDirectory().absolutePath + "/googledrive")
                    if (!filedir.exists()) {
                        filedir.mkdirs()
                    }
                    val output: OutputStream = FileOutputStream(filePath)
                    val data = ByteArray(1024)
                    var total: Long = 0
                    var count: Int
                    while (input!!.read(data).also { count = it } != -1) {
                        total += count.toLong()
                        output.write(data, 0, count)
                    }
                    output.flush()
                    output.close()
                    input.close()
                    return filePath
                } catch (e: Exception) {
                }
            } else return getDataColumn(context, uri, null, null)
        } else if ("file".equals(uri.scheme, ignoreCase = true)) {
            return uri.path
        }
        return null
    }

    private fun saveFileFromUri(context: Context, uri: Uri, destinationPath: String?) {
        var `is`: InputStream? = null
        var bos: BufferedOutputStream? = null
        try {
            `is` = context.contentResolver.openInputStream(uri)
            bos = BufferedOutputStream(FileOutputStream(destinationPath, false))
            val buf = ByteArray(1024)
            `is`!!.read(buf)
            do {
                bos.write(buf)
            } while (`is`.read(buf) != -1)
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            try {
                `is`?.close()
                bos?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun generateFileName(name: String?, directory: File?): File? {
        var name = name ?: return null
        var file = File(directory, name)
        if (file.exists()) {
            var fileName = name
            var extension = ""
            val dotIndex = name.lastIndexOf('.')
            if (dotIndex > 0) {
                fileName = name.substring(0, dotIndex)
                extension = name.substring(dotIndex)
            }
            var index = 0
            while (file.exists()) {
                index++
                name = "$fileName($index)$extension"
                file = File(directory, name)
            }
        }
        try {
            if (!file.createNewFile()) {
                return null
            }
        } catch (e: IOException) {
            return null
        }
        return file
    }

    fun getDocumentCacheDir(context: Context): File {
        val dir = File(context.cacheDir, DOCUMENTS_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getFileName(context: Context, uri: Uri): String? {
        val mimeType = context.contentResolver.getType(uri)
        var filename: String? = null
        if (mimeType == null && context != null) {
            val path = getPath(context, uri)
            filename = if (path == null) {
                getName(uri.toString())
            } else {
                val file = File(path)
                file.name
            }
        } else {
            val returnCursor = context.contentResolver.query(uri, null, null, null, null)
            if (returnCursor != null) {
                val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                returnCursor.moveToFirst()
                filename = returnCursor.getString(nameIndex)
                returnCursor.close()
            }
        }
        return filename
    }

    fun getName(filename: String?): String? {
        if (filename == null) {
            return null
        }
        val index = filename.lastIndexOf('/')
        return filename.substring(index + 1)
    }

    fun getDataColumn(context: Context, uri: Uri?, selection: String?, selectionArgs: Array<String>?): String? {
        var cursor: Cursor? = null
        val column = "_data"
        val projection = arrayOf(column)
        try {
            cursor = context.contentResolver.query(uri!!, projection, selection, selectionArgs,
                    null)
            if (cursor != null && cursor.moveToFirst()) {
                val column_index = cursor.getColumnIndexOrThrow(column)
                return cursor.getString(column_index)
            }
        } finally {
            cursor?.close()
        }
        return null
    }

    fun isExternalStorageDocument(uri: Uri): Boolean {
        return "com.android.externalstorage.documents" == uri.authority
    }

    fun isDownloadsDocument(uri: Uri): Boolean {
        return "com.android.providers.downloads.documents" == uri.authority
    }

    fun isMediaDocument(uri: Uri): Boolean {
        return "com.android.providers.media.documents" == uri.authority
    }

    /**
     * get file path to local
     *
     * @param context
     * @param pathNameDir
     * @param bitmap
     * @return
     */
    fun saveJPG(context: Context?, pathNameDir: String?, fileName: String, bitmap: Bitmap): String {
        val file: File
        file = File(GlobalApplication.instance!!.filesDir, "$fileName.jpg")
        Log.d("saveJPG", file.path)
        try {
            val output = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)
            output.close()
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return file.path
    }

    private const val K: Long = 1024
    private const val M = K * K
    private const val G = M * K
    private const val T = G * K
    fun convertToStringRepresentation(value: Long): String? {
        //final long[] dividers = new long[] { T, G, M, K, 1 };
        //final String[] units = new String[] {"byte","KB","MB","GB" };
        require(value >= 1) { "Invalid file size: $value" }
        var result: String? = null
        result = if (value < 100) format(value, 1, "byte") else if (value < 100 * 1024) format(value, K, "KB") else if (value < 100 * 1024 * 1024) format(value, M, "MB") else format(value, G, "GB")
        return result
    }

    private fun format(value: Long,
                       divider: Long,
                       unit: String): String {
        val result = if (divider > 1) value.toDouble() / divider.toDouble() else value.toDouble()
        return String.format("%.1f %s", java.lang.Double.valueOf(result), unit)
    }

    fun getAndroidID(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

    /*public static String getIMEI(Context context){
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        return telephonyManager.getDeviceId();
    }*/
    /*public static String getIMSI(Context context){
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        return telephonyManager.getSubscriberId();
    }*/

    /**
     * 숫자 1000자리 콤마
     *
     * @param number
     * @return
     */
    fun numberFormat(number: Long): String {
        return if (number >= 1000 && number < 1000000) {
            if (number >= 1000 && number <= 1009) ((number / 10).toInt() / 100).toString() + "K" else ((number / 10).toInt() / 100.0).toString() + "K"
        } else if (number >= 1000000 && number < 1000000000) {
            if (number >= 1000000 && number < 1010000) ((number / 10000).toInt() / 100).toString() + "M" else ((number / 10000).toInt() / 100.0).toString() + "M"
        } else if (number >= 1000000000) {
            if (number >= 1000000000 && number < 1010000000) ((number / 10000000).toInt() / 100).toString() + "B" else ((number / 10000000).toInt() / 100.0).toString() + "B"
        } else {
            number.toString()
        }
    }

    /**
     * 숫자 1000자리 콤마
     *
     * @param number
     * @return
     */
    fun numberFormatThousand(number: Long): String {
        return if (number >= 1000000 && number < 1000000000) {
            if (number >= 1000000 && number < 1010000) ((number / 10000).toInt() / 100).toString() + "M" else ((number / 10000).toInt() / 100.0).toString() + "M"
        } else if (number >= 1000000000) {
            if (number >= 1000000000 && number < 1010000000) ((number / 10000000).toInt() / 100).toString() + "B" else ((number / 10000000).toInt() / 100.0).toString() + "B"
        } else {
            number.toString()
        }
    }

    /**
     * 숫자 1000자리 콤마
     *
     * @param number
     * @return
     */
    fun numberFormatComma(number: String): String {
        val inValues = number.toLong()
        val Commas = DecimalFormat("#,###")
        return Commas.format(inValues)
    }

    /**
     * 숫자 1000자리 콤마
     *
     * @param number
     * @return
     */
    fun numberFormatCommaInt(number: Long): String {
        val Commas = DecimalFormat("#,###")
        return Commas.format(number)
    }

    fun getStatusBarHeight(context: Context): Int {
        try {
            var result = 0
            val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
            if (resourceId > 0) {
                result = context.resources.getDimensionPixelSize(resourceId)
            }
            return result
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return 0
    }

    /**
     * 에러 팝업 back
     *
     * @param context
     * @param title   에러팝업타이틀
     * @param message 에러팝업메시지
     */
    fun setErrorMessageBackDialog(context: Context?, activity: Activity, title: String?, message: String?) {
        AlertMessageDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(title!!)
                .setMessage(message!!)
                .setPositiveDismiss(true)
                .setPositiveButton(R.string.common_0001, View.OnClickListener { activity.onBackPressed() })
                .setCancelable(false)
                .show()
    }

    /**
     * 에러 팝업
     *
     * @param context
     * @param title   에러팝업타이틀
     * @param message 에러팝업메시지
     */
    @JvmStatic
    fun setErrorMessageDialog(context: Context?, title: String?, message: String?) {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(title!!)
                .setMessage(message!!)
                .setPositiveDismiss(true)
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
//                    ((context is UserStartActivity )as Activity).finish()
                })
                .setCancelable(false)
                .show()
    }

    /**
     * 인증 오류 팝업
     *
     * @param activity
     */
    @JvmStatic
    fun refreshTokenFailReStart(activity: Activity?) {
        if (activity != null && !activity.isFinishing) {
            if (sAuthFailDialog == null) {
                sAuthFailDialog = NPMobileAlertDialog.Builder(activity)
                        .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.dialog_alert, null))
                        .setMessage(R.string.isync_token_fail)
                        .setTitle(R.string.dialog_title_token_access)
                        .setPositiveButton(R.string.common_0001, View.OnClickListener {
                            activity.finishAffinity()
                            clear()
                            val intent = Intent(activity, UserStartActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            activity.startActivity(intent)
                            sAuthFailDialog = null
                        })
                        .setCancelable(false)
                        .show()
            } else {
                if (sAuthFailDialog!!.isShowing) {
                    return
                }
            }
        }
    }

    fun positiveAlertDialog(context: Context, layoutId: Int, titleId: Int, message: String, positiveButtonId: Int,
                            negativeButtonId: Int, positiveOperation: () -> Unit) {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, layoutId, null))
                .setTitle(titleId)
                .setMessage(message)
                .setPositiveButton(positiveButtonId, View.OnClickListener { positiveOperation() })
                .setNegativeButton(negativeButtonId, View.OnClickListener { }).show()
    }

    private fun showAlertDialog(context: Context, layoutId: Int, titleId: Int, message: String, positiveButtonId: Int,
                                negativeButtonId: Int) {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, layoutId, null))
                .setTitle(titleId)
                .setMessage(message)
                .setPositiveButton(positiveButtonId, View.OnClickListener {  })
                .setNegativeButton(negativeButtonId, View.OnClickListener {  }).show()
    }


    /**
     * 인증 오류 팝업
     *
     * @param activity
     */
    //    public static void authFail(final Activity activity, int resultCode) {
    //        if(activity != null && !activity.isFinishing()) {
    //            if(sAuthFailDialog == null) {
    //                String message = null;
    //                if(resultCode == USER_NOT_EXIST){
    //                    message = activity.getResources().getString(R.string.empty_user);
    //                }else if(resultCode == WITHDRAWAL_USER){
    //                    message = activity.getString(R.string.withdrawn_user);
    //                } else if(resultCode == DEViCE_NOT_EXIST){
    //                    message = activity.getString(R.string.common_result_message_0013);
    //                } else if(resultCode == NOT_EXIST){
    //                    message = activity.getString(R.string.empty_user);
    //                }else{
    //                    message = activity.getString(R.string.data_exception_0004);
    //                }
    //                sAuthFailDialog = new NPMobileAlertDialog.Builder(activity)
    //                        .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.layout_common_popup, null))
    //                        .setTitle(R.string.login_notice)
    //                        .setMessage(message)
    //                        .setPositiveButton(R.string.common_0001, new View.OnClickListener() {
    //                            @Override
    //                            public void onClick(View v) {
    //                                SharedPreferencesUtil.setSaveUserEmail(false);
    //                                SharedPreferencesUtil.setUserPassword("");
    //                                SharedPreferencesUtil.setUserKey("");
    //                                SharedPreferencesUtil.setXVCompanyId("");
    //                                SharedPreferencesUtil.setRefreshToken(SharedPreferencesUtil.getServerDomain(), "");
    //                                SharedPreferencesUtil.setServerDomain("");
    //                                SharedPreferencesUtil.setAuthToken("");
    //                                SharedPreferencesUtil.setXVCompanyRole("");
    //                                SharedPreferencesUtil.setXVUserType("");
    //                                activity.finishAffinity();
    //                                Intent intent = new Intent(activity, LoginActivity.class);
    //                                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    //                                activity.startActivity(intent);
    //                                sAuthFailDialog = null;
    //                            }
    //                        })
    //                        .setCancelable(false)
    //                        .show();
    //            } else {
    //                if(sAuthFailDialog.isShowing()) {
    //                    return;
    //                }
    //            }
    //        }
    //    }
    //    public static void serverError(final Activity activity, ResponseModel responseModel) {
    //        sIsServerMaintenanceError = false;
    //        if(activity != null && !activity.isFinishing()) {
    //            if(responseModel != null) {
    //                if(responseModel.getException() != null){
    //                    fileError(activity);
    //                }else if (responseModel.getResultCode() == NetworkConstants.PRODUCT_SERVER_MAINTENANCE_ERROR) {
    //                    sIsServerMaintenanceError = true;
    //                    serverError(activity, sIsServerMaintenanceError);
    //                } else{
    //                    BaseModel baseModel = null;
    //                    try {
    //                        ObjectMapper mapper = JacksonUtil.newInstanceObjectMapper();
    //                        baseModel = mapper.readValue(responseModel.getResultBody(), BaseModel.class);
    //                        if(baseModel.getHeader().getResultCode() == NetworkConstants.SERVER_MAINTENANCE_ERROR) {
    //                            sIsServerMaintenanceError = true;
    //                            serverError(activity, sIsServerMaintenanceError);
    //                        }else if(baseModel.getHeader().getResultCode() == NetworkConstants.USER_NOT_EXIST || baseModel.getHeader().getResultCode() == NetworkConstants.WITHDRAWAL_USER || baseModel.getHeader().getResultCode() == NetworkConstants.DEViCE_NOT_EXIST){
    //                            authFail(activity, baseModel.getHeader().getResultCode());
    //                        }
    //                    } catch (IOException e) {
    //                        Logger.e("", e);
    //                    }
    //                }
    //            }else{
    //                serverError(activity, sIsServerMaintenanceError);
    //            }
    //        }
    //    }
    //    public static void fileError(final Activity activity){
    //        if(activity != null && !activity.isFinishing()) {
    //            if(sFileErrorDialog == null) {
    //                sFileErrorDialog = new NPMobileAlertDialog.Builder(activity)
    //                        .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.layout_common_popup, null))
    //                        .setTitle(R.string.login_notice)
    //                        .setMessage(R.string.upload_file_not_fond_error)
    //                        .setPositiveButton(R.string.common_0001, new View.OnClickListener() {
    //                            @Override
    //                            public void onClick(View v) {
    //                                activity.finish();
    //                                sFileErrorDialog = null;
    //                            }
    //                        })
    //                        .setCancelable(false)
    //                        .show();
    //            } else {
    //                if(sFileErrorDialog.isShowing()) {
    //                    return;
    //                }
    //            }
    //        }
    //    }
    fun serverError(activity: Activity?, isServerMaintenanceError: Boolean) {
        sIsServerMaintenanceError = isServerMaintenanceError
        //        if(activity != null && !activity.isFinishing()) {
//            if(sServerErrorDialog == null) {
//                sServerErrorDialog = new NPMobileAlertDialog.Builder(activity)
//                        //                    .setTitle("")
//                        .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.layout_common_popup, null))
//                        .setMessage(sIsServerMaintenanceError ? R.string.data_exception_0003 : R.string.notification_exception_0001)
//                        .setPositiveButton(R.string.common_0001, new View.OnClickListener() {
//                            @Override
//                            public void onClick(View v) {
//                                if(sIsServerMaintenanceError) {
//                                    try {
//                                        activity.finishAffinity();
//                                    } catch (Exception e) {
//                                        Logger.e("", e);
//                                    }
//                                } else {
//                                    activity.finish();
//                                }
//                                sServerErrorDialog = null;
//                            }
//                        })
//                        .setCancelable(false)
//                        .show();
//            } else {
//                if(sServerErrorDialog.isShowing()) {
//                    return;
//                }
//            }
//        }
    }

    //    public static void networkError(final Activity activity, final View.OnClickListener onClickListener) {
    //        if(activity != null && !activity.isFinishing()) {
    //            if(sNetworkErrorDialog == null) {
    //                sNetworkErrorDialog = new NPMobileAlertDialog.Builder(activity)
    //                        .setTitle(R.string.notifications_0001)
    //                        .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.layout_common_popup, null))
    //                        .setMessage(R.string.data_exception_0002)
    //                        .setPositiveButton(R.string.common_0001, new View.OnClickListener() {
    //                            @Override
    //                            public void onClick(View v) {
    //                                onClickListener.onClick(v);
    //                                sNetworkErrorDialog = null;
    //                            }
    //                        })
    //                        .setCancelable(false)
    //                        .show();
    //            } else {
    //                if(sNetworkErrorDialog.isShowing()) {
    //                    return;
    //                }
    //            }
    //        }
    //    }
    //    public static void showSimpleAlert(final Activity activity, int strRes){
    //        showSimpleAlert(activity, activity.getResources().getString(strRes));
    //    }
    //    public static void showSimpleAlert(final Activity activity, String message){
    //        if(activity != null && !activity.isFinishing()) {
    //            new NPMobileAlertDialog.Builder(activity)
    //                    .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.layout_common_popup, null))
    //                    .setMessage(message)
    //                    .setPositiveButton(R.string.common_0001, new View.OnClickListener() {
    //                        @Override
    //                        public void onClick(View v) {
    //
    //                        }
    //                    })
    //                    .setCancelable(false)
    //                    .show();
    //        }
    //    }
    fun fromHtml(html: String?): Spanned {
        val result: Spanned
        result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY)
        } else {
            Html.fromHtml(html)
        }
        return result
    }

    /**
     * 클립보드에 주소 복사 기능
     *
     * @param context
     * @param link
     */
    fun setClipBoardLink(context: Context, link: String?) {
        if (!TextUtils.isEmpty(link)) {
            val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipData = ClipData.newPlainText("link", link)
            clipboardManager.setPrimaryClip(clipData)
        }
    }

    fun convertLongListToStringList(dataList: List<Long>): ArrayList<String> {
        val result = ArrayList<String>()
        for (data in dataList) {
            result.add("" + data)
        }
        return result
    }

    /**
     * 하위 view 에 대한 enabled 처리
     *
     * @param view
     * @param enabled
     */
    fun setViewAndChildrenEnabled(view: View, enabled: Boolean) {
        view.isEnabled = enabled
        if (view is ViewGroup) {
            val viewGroup = view
            for (i in 0 until viewGroup.childCount) {
                val child = viewGroup.getChildAt(i)
                //child.setEnabled(false);
                setViewAndChildrenEnabled(child, enabled)
            }
        }
    }

    fun getLauncherClassName(context: Context): String? {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        for (resolveInfo in resolveInfos) {
            val pkgName = resolveInfo.activityInfo.applicationInfo.packageName
            if (pkgName.equals(context.packageName, ignoreCase = true)) {
                return resolveInfo.activityInfo.name
            }
        }
        return null
    }

    fun getLocalizedResources(context: Context, locale: Locale?): Resources {
        var resources = context.resources
        var conf = context.resources.configuration
        conf = Configuration(conf)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            conf.setLocale(locale)
            val localizedContext = context.createConfigurationContext(conf)
            resources = localizedContext.resources
        } else {
            conf.locale = Locale("pl")
            val metrics = DisplayMetrics()
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            windowManager.defaultDisplay.getMetrics(metrics)
            resources = Resources(context.assets, metrics, conf)
        }
        return resources
    }

    fun getAllLocalizedString(context: Context, resId: Int): List<String> {
        val strList: MutableList<String> = ArrayList()
        val metrics = DisplayMetrics()
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager.defaultDisplay.getMetrics(metrics)
        val resources = context.resources
        val c = resources.configuration
        val locales = resources.assets.locales
        for (i in locales.indices) {
            c.locale = Locale(locales[i])
            val res = Resources(context.assets, metrics, c)
            val string = res.getString(resId)
            strList.add(string)
        }
        return strList
    }

    fun getThumbFilePath(context: Context, imageId: String): String? {
        val projection = arrayOf(MediaStore.Images.Thumbnails.DATA)
        val contentResolver = context.contentResolver
        val thumbnailCursor = contentResolver.query(
                MediaStore.Images.Thumbnails.EXTERNAL_CONTENT_URI,
                projection,
                MediaStore.Images.Thumbnails.IMAGE_ID + "=?", arrayOf(imageId),
                null)
        return if (thumbnailCursor == null) {
            null
        } else if (thumbnailCursor.moveToFirst()) {
            val thumbnailColumnIndex = thumbnailCursor.getColumnIndex(projection[0])
            val thumbnailPath = thumbnailCursor.getString(thumbnailColumnIndex)
            thumbnailCursor.close()
            thumbnailPath
            //            return Uri.parse(thumbnailPath);
        } else {
            MediaStore.Images.Thumbnails.getThumbnail(contentResolver, imageId.toLong(), MediaStore.Images.Thumbnails.MINI_KIND, null)
            thumbnailCursor.close()
            getThumbFilePath(context, imageId)
        }
    }

    fun getFilePath(context: Context, imageId: String): String? {
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val contentResolver = context.contentResolver
        val cursor = contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                MediaStore.Images.Media._ID + "=?", arrayOf(imageId),
                null)
        if (cursor == null) {
            return null
        } else if (cursor.moveToFirst()) {
            val dataColumnIndex = cursor.getColumnIndex(projection[0])
            val filePath = cursor.getString(dataColumnIndex)
            cursor.close()
            return filePath
            //            return Uri.parse(thumbnailPath);
        }
        return null
    }

    fun isYoutubeUrl(url: String?): Boolean {
        val pattern = "https?:\\/\\/(?:[0-9A-Z-]+\\.)?(?:youtu\\.be\\/|youtube\\.com\\S*[^\\w\\-\\s])([\\w\\-]{11})(?=[^\\w\\-]|$)(?![?=&+%\\w]*(?:['\"][^<>]*>|<\\/a>))[?=&+%\\w]*"
        val compiledPattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE)
        return compiledPattern.matcher(url).find()
    }

    fun setDelayView(view: View, delayTime: Long) {
        view.setOnTouchListener(object : OnTouchListener {
            private val CLICK_ACTION_THRESHOLD = 200
            private var startX = 0f
            private var startY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.x
                        startY = event.y
                    }
                    MotionEvent.ACTION_UP -> {
                        val endX = event.x
                        val endY = event.y
                        if (isAClick(startX, endX, startY, endY)) {
                            Log.e("Touch", "View Click")
                            view.postDelayed({ view.isEnabled = false }, 50)
                            view.postDelayed({ view.isEnabled = true }, delayTime)
                        }
                    }
                }
                v.parent.requestDisallowInterceptTouchEvent(true) //specific to my project
                return false //specific to my project
            }

            private fun isAClick(startX: Float, endX: Float, startY: Float, endY: Float): Boolean {
                val differenceX = Math.abs(startX - endX)
                val differenceY = Math.abs(startY - endY)
                return !(differenceX > CLICK_ACTION_THRESHOLD /* =5 */ || differenceY > CLICK_ACTION_THRESHOLD)
            }
        })
    }

    fun getBlockID(i: Int): String? {
        var strBlockIDBase64: String? = null
        try {
            val strBlockID = "000000000$i"
            strBlockIDBase64 = Base64.encodeToString(strBlockID.substring(strBlockID.length - 5, strBlockID.length).toByteArray(charset("utf-8")), Base64.NO_WRAP)
        } catch (e: UnsupportedEncodingException) {
            e.printStackTrace()
        }
        return strBlockIDBase64
    }

    @JvmStatic
    fun setAccessToken(mAccessTokenModelData: AccessTokenResponseModel) {
        accessToken = mAccessTokenModelData.data!!.accessToken
    }

    fun transStautsBar(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            activity.window.statusBarColor = 0x00000000
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        }
        activity.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    fun changeSystemTitleTranslucent(mContext: Context?, activity: Activity) {
        activity.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        activity.window.statusBarColor = Color.argb(0, 0, 0, 0)
        //        statusbarVisibility(mContext, false);
    }

    fun statusbarVisibility(mContext: Context, setVisibility: Boolean) {
        if (setVisibility) {
            if (Build.VERSION.SDK_INT < 16) {
                (mContext as Activity).window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            } else {
                val decorView = (mContext as Activity).window.decorView
                val uiOptions = View.SYSTEM_UI_FLAG_VISIBLE
                decorView.systemUiVisibility = uiOptions
            }
        } else {
            if (Build.VERSION.SDK_INT < 16) {
                (mContext as Activity).window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                        WindowManager.LayoutParams.FLAG_FULLSCREEN)
            } else {
                val decorView = (mContext as Activity).window.decorView
                val uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN
                decorView.systemUiVisibility = uiOptions
            }
        }
    }

    fun binaryToHex(binaryNumber: String?): String {
        val temp = BigInteger(binaryNumber, 2)
        return String.format(Locale.ENGLISH,"%02X", temp)
    }

    fun changeLocalDate(dtc: String?, format: String?): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        var date: Date? = null
        try {
            date = dateFormat.parse(dtc)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val localFormat = SimpleDateFormat(format)
        dateFormat.timeZone = TimeZone.getDefault()
        Log.d("TimeZone", TimeZone.getDefault().toString() + " ")
        return localFormat.format(date)
    }

    fun changeSelectUTCDate(dataFormatParam: String?, dtc: Date?, flag : String): String {
        var time = SimpleDateFormat(dataFormatParam).format(dtc)

        var dateFormat = SimpleDateFormat(dataFormatParam)
        dateFormat.timeZone = TimeZone.getDefault()

        var date: Date? = null
        val cal = Calendar.getInstance()
        try {
            date = dateFormat.parse(time)
            cal.setTime(date)
            if(flag.equals("START")){
                cal.set(Calendar.HOUR_OF_DAY,0)
                cal.set(Calendar.MINUTE,0)
                cal.set(Calendar.SECOND,0)
            }
            date = Date(cal.getTimeInMillis())
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return dateFormat.format(date)
    }

    fun changeTodayUTCDate(dataFormatParam: String?, dtc: Date?, flag : String): String {
        var time = SimpleDateFormat(dataFormatParam).format(dtc)

        var dateFormat = SimpleDateFormat(dataFormatParam)
        dateFormat.timeZone = TimeZone.getDefault()

        var date: Date? = null
        val cal = Calendar.getInstance()
        try {
            date = dateFormat.parse(time)
            cal.setTime(date)
            if(flag.equals("START")){
                cal.set(Calendar.HOUR_OF_DAY,0)
                cal.set(Calendar.MINUTE,0)
                cal.set(Calendar.SECOND,0)
            }
            date = Date(cal.getTimeInMillis())
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        var newDateFormat = SimpleDateFormat(dataFormatParam)
        newDateFormat.timeZone = TimeZone.getTimeZone("UTC")

        return newDateFormat.format(date)
    }

    fun changeUTCDateText(dataFormatParam: String?, formatParam: String?, dtc: String?): String {
        var time = SimpleDateFormat(dataFormatParam).parse(dtc)
        val dateFormat = SimpleDateFormat(formatParam)
        return dateFormat.format(time)
    }

    fun changeUTCDate(formatParam: String?, dtc: Date?): String {
        var time = SimpleDateFormat(formatParam).format(dtc)

        var dateFormat = SimpleDateFormat(formatParam)
        dateFormat.timeZone = TimeZone.getDefault()
        var date: Date? = null
        try {
            date = dateFormat.parse(time)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        return dateFormat.format(date)
    }

    fun getAge(birthDate: String?): Int {
        val now = LocalDate.now()
        var americanAge = 0
        try {
            val parsedBirthDate = LocalDate.parse(birthDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            americanAge = now.minusYears(parsedBirthDate.year.toLong()).year
            if (parsedBirthDate.plusYears(americanAge.toLong()).isAfter(now)) {
                americanAge = americanAge - 1
            }
        } catch (e: DateTimeParseException) {
        }
        return americanAge
    }

    @JvmStatic
    fun getClick(view: View?): Boolean {
        val currentClickTime = SystemClock.uptimeMillis()
        val elapsedTime = currentClickTime - mLastClickTime
        mLastClickTime = currentClickTime
        return if (elapsedTime > MIN_CLICK_INTERVAL) {
            true
        } else false
    }

    /**
     * Media Scanning for 'kitkat'
     *
     * @author SU
     */
    private class ScanListener(context: Context?, private val path: String?) : MediaScannerConnectionClient {
        private val mMs: MediaScannerConnection
        override fun onMediaScannerConnected() {
            mMs.scanFile(path, null)
        }

        override fun onScanCompleted(path: String, uri: Uri) {
            mMs.disconnect()
        }

        init {
            mMs = MediaScannerConnection(context, this)
            mMs.connect()
        }
    }

    private class URLSpanNoUnderline(url: String?) : URLSpan(url) {
        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
        }
    }

    init {
        density = GlobalApplication.instance!!.resources.displayMetrics.density
    }
}