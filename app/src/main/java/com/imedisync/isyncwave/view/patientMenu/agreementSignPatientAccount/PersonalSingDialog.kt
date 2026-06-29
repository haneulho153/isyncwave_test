package com.imedisync.isyncwave.view.patientMenu.agreementSignPatientAccount

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.github.gcacace.signaturepad.views.SignaturePad
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.OnSingleClickListener
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.databinding.DialogPersonalInfoSignBinding
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

class PersonalSingDialog(private val mContext: Context, mUserName: String, mDate: String, mSignDrawListener: PersonalSingDialogListener?) : Dialog(mContext) {
    private lateinit var mBinding: DialogPersonalInfoSignBinding
    private var mOnItemDrawListener: PersonalSingDialogListener? = null
    private val mSignName: String
    private val mSignDate: String
    private var mSaveFile: File? = null
    private var isSign : Boolean = false

    interface PersonalSingDialogListener {
        fun OnDrawSingListener(mFile: File?)
        fun OnCloseListener()
    }

    //---------------------------------------------------------------------------------------------
    // Override methods
    //---------------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_personal_info_sign, null, false)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        mBinding.nameText.text = String.format(context.resources.getString(R.string.personal_agreement_sign), mSignName)
        mBinding.dataText.text = mSignDate
        mBinding.setDialog(this)
        setContentView(mBinding.getRoot())
        setCanceledOnTouchOutside(false)
        init()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
    }

    //---------------------------------------------------------------------------------------------
    // Implements methods (View)
    //---------------------------------------------------------------------------------------------
    //---------------------------------------------------------------------------------------------
    // Public methods
    //---------------------------------------------------------------------------------------------
    //---------------------------------------------------------------------------------------------
    // private methods
    //---------------------------------------------------------------------------------------------
    private fun init() {
        initView()
    }

    private fun initView() {
        mBinding.signaturePad.setOnSignedListener(object : SignaturePad.OnSignedListener {
            override fun onStartSigning() {
                isSign = true
            }
            override fun onSigned() {
                isSign = true
            }
            override fun onClear() {

            }
        })

        mBinding.dialogNegativeButton.setOnClickListener(singleClickListener)
        mBinding.dialogPositiveButton.setOnClickListener(singleClickListener)
        mBinding.personalSignCloseButton.setOnClickListener(singleClickListener)
    }

    var singleClickListener: View.OnClickListener = object : View.OnClickListener {
        override fun onClick(v: View?) {
            when (v?.id) {
                R.id.dialogNegative_button -> {
                    isSign = false
                    mBinding.signaturePad.clear()
                }
                R.id.dialogPositive_button -> {
                    if(isSign){
                        val signatureBitmap = mBinding.signaturePad.signatureBitmap
                        if (addJpgSignatureToGallery(signatureBitmap)) {
                            mOnItemDrawListener!!.OnDrawSingListener(mSaveFile)
                            mBinding.dialogPositiveButton.isEnabled = false
                            //                    Toast.makeText(getContext(), "Signature saved into the Gallery", Toast.LENGTH_SHORT).show();
                        } else {
                            mOnItemDrawListener!!.OnCloseListener()
                            //                    Toast.makeText(getContext(), "Unable to store the signature", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        AlertMessageDialog.Builder(context)
                                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                                .setTitle(context.getString(R.string.common_0008))
                                .setMessage(context.getString(R.string.personal_info_agreement_sign_draw_error))
                                .setPositiveDismiss(true)
                                .setPositiveButton(R.string.common_0001, View.OnClickListener {})
                                .setCancelable(false)
                                .show()
                    }

                }
                R.id.personalSignCloseButton -> {
                    mOnItemDrawListener!!.OnCloseListener()
                }
            }
        }
    }


    fun addJpgSignatureToGallery(signature: Bitmap): Boolean {
        var result = false
        try {
            mSaveFile = File(getAlbumStorageDir("SignaturePad"), String.format("Signature_%d.jpg", System.currentTimeMillis()))
            saveBitmapToJPG(signature, mSaveFile)
            scanMediaFile(mSaveFile!!)
            result = true
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return result
    }

    private fun scanMediaFile(photo: File) {
        val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
        val contentUri = Uri.fromFile(photo)
        mediaScanIntent.data = contentUri
        context.sendBroadcast(mediaScanIntent)
    }

    fun getAlbumStorageDir(albumName: String?): File {
        // Get the directory for the user's public pictures directory.
        //File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), albumName);
        val mFile = File(context.filesDir, albumName)
        if (!mFile.mkdirs()) {
            Log.e("SignaturePad", "Directory not created")
        }
        return mFile
    }

    @Throws(IOException::class)
    fun saveBitmapToJPG(bitmap: Bitmap, photo: File?) {
        val newBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(newBitmap)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        val stream: OutputStream = FileOutputStream(photo)
        newBitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        stream.close()
    }

    init {
        mOnItemDrawListener = mSignDrawListener
        mSignName = mUserName
        mSignDate = mDate
    }
}