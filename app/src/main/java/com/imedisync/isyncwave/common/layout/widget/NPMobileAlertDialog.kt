package com.imedisync.isyncwave.common.layout.widget

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.widget.adapter.SelectProductDialogAdapter
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Logger.e
import com.imedisync.isyncwave.common.util.StringUtil
import java.net.URLEncoder

class NPMobileAlertDialog(context: Context?) : AlertDialog(context) {
    class Builder : AlertDialog.Builder {
        private var mContext: Context? = null
        private var layoutView: View? = null
        private var title: String? = null
        private var message: String? = null
        private var subMessage: String? = null
        private var image: String? = null
        private var positiveButtonText: String? = null
        private var negativeButtonText: String? = null
        private var neutralButtonText: String? = null
        private var positiveButtonOnClickListener: View.OnClickListener? = null
        private var negativeButtonOnClickListener: View.OnClickListener? = null
        private var neutralButtonOnClickListener: View.OnClickListener? = null
        private var inspectionOnClickListener: OnItemClickListener? = null

        private var isPositiveDismiss = true
        private var isNegativeDismiss = true
        private var isNeutralDismiss = true
        private var isBleConnect = false
        private var recyclerView: ArrayList<String>? = null
        private var tag = 0

        private var negativeButtonColor : Int = 0
        private var positiveButtonColor : Int = 0

        enum class ButtonColor {
            Negative, Positive
        }

        interface OnItemClickListener {
            fun onItemClick(position: Int)
        }

        constructor(context: Context?) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            setCancelable(false)
        }

        constructor(context: Context?, bleMode: Boolean) : super(context, R.style.CustomDialogTransparent) {
            this.mContext = context
            setCancelable(false)
            isBleConnect = bleMode
        }

        fun buttonColor(int : Int, color : ButtonColor) : Builder {
            if(color == ButtonColor.Positive) positiveButtonColor = int
            else negativeButtonColor = int
            return this
        }

        fun setArrayList(arrayList: ArrayList<String>): Builder{
            recyclerView = arrayList
            return  this
        }

        override fun setTitle(titleId: Int): Builder {
            return this.setTitle(context!!.resources.getString(titleId))
        }

        override fun setTitle(title: CharSequence): Builder {
            this.title = StringUtil.getNullToSpace(title)
            return this
        }

        fun setSubMessage(message: CharSequence?): Builder {
            subMessage = StringUtil.getNullToSpace(message)
            return this
        }

        override fun setMessage(messageId: Int): Builder {
            return this.setMessage(context!!.resources.getString(messageId))
        }

        override fun setMessage(message: CharSequence): Builder {
            this.message = StringUtil.getNullToSpace(message)
            return this
        }

        fun setImage(message: String?): Builder {
            if(message!=null){
                this.image = URLEncoder.encode(message, "UTF-8")
                this.image = image!!.replace("%3A", ":")
                this.image = image!!.replace("%2F", "/")
            }
            return this
        }

        fun setPositiveButton(
                textId: Int, listener: View.OnClickListener?): Builder {
            return this.setPositiveButton(context!!.resources.getString(textId), listener)
        }

        fun setPositiveButton(
                text: CharSequence, listener: View.OnClickListener?): Builder {
            positiveButtonText = text.toString()
            positiveButtonOnClickListener = listener
            return this
        }

        fun setNegativeButton(
                textId: Int, listener: View.OnClickListener?): Builder {
            return this.setNegativeButton(context!!.resources.getString(textId), listener)
        }

        fun setNegativeButton(
                text: CharSequence, listener: View.OnClickListener?): Builder {
            negativeButtonText = text.toString()
            negativeButtonOnClickListener = listener
            return this
        }

        fun setPositiveInspectionButton(tag:Int, text: CharSequence, listener: OnItemClickListener): Builder {
            this.tag = tag
            positiveButtonText = text.toString()
            inspectionOnClickListener = listener
            return this
        }

        fun setNeutralButton(
                textId: Int, listener: View.OnClickListener?): Builder {
            return this.setNeutralButton(context!!.resources.getString(textId), listener)
        }

        fun setNeutralButton(
                text: CharSequence, listener: View.OnClickListener?): Builder {
            neutralButtonText = text.toString()
            neutralButtonOnClickListener = listener
            return this
        }

        fun setLayoutView(layoutView: View?): Builder {
            this.layoutView = layoutView
            return this
        }

        fun setPositiveDismiss(isDismiss: Boolean): Builder {
            isPositiveDismiss = isDismiss
            return this
        }

        fun setNegativeDismiss(isDismiss: Boolean): Builder {
            isNegativeDismiss = isDismiss
            return this
        }

        fun setNeutralDismiss(isDismiss: Boolean): Builder {
            isNeutralDismiss = isDismiss
            return this
        }

        fun changePositiveBtn(text: CharSequence){
            if (layoutView!!.findViewById<View?>(R.id.dialogPositive_button) != null) {
                val positiveBtn =
                    layoutView!!.findViewById<View>(R.id.dialogPositive_button) as TextView
                positiveBtn.text = text.toString()
                positiveBtn.isClickable = true
            }
        }

        var dialog: AlertDialog? = null
        val isShowing: Boolean
            get() = dialog != null && dialog!!.isShowing

        fun show(windowFlag: Boolean): AlertDialog? {
            try {
                if (context != null) {
                    if (dialog == null) {
                        dialog = create()
                    }
                    //                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//                    dialog.getWindow().setBackgroundDrawable(
//                            new ColorDrawable(android.graphics.Color.TRANSPARENT));
                    if (layoutView == null) {
                        layoutView = dialog!!.layoutInflater.inflate(R.layout.dialog_np_alert, null)
                    }
                    dialog!!.setView(layoutView, 0, 0, 0, 0)
                    dialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
                    dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
                    dialog!!.window!!.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                    dialog!!.show()
                    val editText = layoutView!!.findViewWithTag<View>("editText")

                    // Dialog 투명 작업.
                    val view = layoutView!!.findViewById<View>(android.R.id.custom)
                    if (view != null) {
                        view.setBackgroundColor(Color.TRANSPARENT)
                        Log.e("NPMobileAlertDialog", "view setColor")
                    }
                    val view2 = dialog!!.findViewById<View>(android.R.id.custom)
                    if (view2 != null) {
                        view2.setBackgroundColor(Color.TRANSPARENT)
                        Log.e("NPMobileAlertDialog", "view2 setColor")
                        val parent = view2.parent
                        if (parent is View) (parent as View).setBackgroundColor(Color.TRANSPARENT)
                    }

                    // 제목 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogTitle_textView) != null) {
                        val titleTextView = layoutView!!.findViewById<View>(R.id.dialogTitle_textView) as TextView
                        if (title == null || title!!.length == 0) titleTextView.visibility = View.GONE else {
                            titleTextView.visibility = View.VISIBLE
                            titleTextView.text = StringUtil.getNullToSpace(title)
                        }
                    }

                    // 메시지 셋팅
                    if (!TextUtils.isEmpty(message) && layoutView!!.findViewById<View?>(R.id.dialogMessage_textView) != null) {
                        val messageTextView = layoutView!!.findViewById<View>(R.id.dialogMessage_textView) as TextView
                        messageTextView.text = StringUtil.getNullToSpace(message)
                    }

//                    //Sub 메시지 셋팅
//                    if (!TextUtils.isEmpty(subMessage) && layoutView.findViewById(R.id.dialogSubMessage_textView) !=null ) {
//                        TextView subMessageTextView = (TextView) layoutView.findViewById(R.id.dialogSubMessage_textView);
//                        subMessageTextView.setText(StringUtil.getNullToSpace(this.subMessage));
//                    }
                    if (layoutView!!.findViewById<View?>(R.id.dialogPositive_button) != null) {
                        val positiveBtn = layoutView!!.findViewById<View>(R.id.dialogPositive_button) as TextView
                        if (positiveButtonOnClickListener != null) {
                            // Positive Button 셋팅
                            positiveBtn.text = positiveButtonText
                            positiveBtn.setOnClickListener { v ->
                                positiveButtonOnClickListener!!.onClick(v)
                                if (isPositiveDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            positiveBtn.visibility = View.VISIBLE
                        } else {
                            positiveBtn.visibility = View.GONE
                        }
                    }


                    // Negative Button 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogNegative_button) != null) {
                        val negativeBtn = layoutView!!.findViewById<View>(R.id.dialogNegative_button) as TextView
                        if (negativeButtonOnClickListener != null) {
                            negativeBtn.text = negativeButtonText
                            negativeBtn.setOnClickListener { v ->
                                negativeButtonOnClickListener!!.onClick(v)
                                if (isNegativeDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            negativeBtn.visibility = View.VISIBLE
                        } else {
                            negativeBtn.visibility = View.GONE
                        }
                    }


                    // Neutral Button 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogNeutral_button) != null) {
                        val neutralBtn = layoutView!!.findViewById<View>(R.id.dialogNeutral_button) as TextView
                        if (neutralButtonOnClickListener != null) {
                            if (neutralBtn != null) {
                                neutralBtn.text = neutralButtonText
                                neutralBtn.setOnClickListener { v ->
                                    neutralButtonOnClickListener!!.onClick(v)
                                    if (isNeutralDismiss) {
                                        dialog!!.dismiss()
                                    }
                                    if (editText != null) CommonUtil.hideKeyboard(editText)
                                }
                                neutralBtn.visibility = View.VISIBLE
                            }
                        } else {
                            if (neutralBtn != null) {
                                neutralBtn.visibility = View.GONE
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e("", e)
            }
            return dialog
        }

        override fun show(): AlertDialog {
            try {
                if (context != null) {
                    if (dialog == null) {
                        dialog = create()
                    }
                    //                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//                    dialog.getWindow().setBackgroundDrawable(
//                            new ColorDrawable(android.graphics.Color.TRANSPARENT));
                    if (layoutView == null) {
                        layoutView = dialog!!.layoutInflater.inflate(R.layout.dialog_np_alert, null)
                    }
                    dialog!!.setView(layoutView, -5, 0, -5, 0)
                    dialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
                    dialog!!.window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
                    dialog!!.show()

                    val editText = layoutView!!.findViewWithTag<View>("editText")

                    // Dialog 투명 작업.
                    val view = layoutView!!.findViewById<View>(android.R.id.custom)
                    if (view != null) {
                        view.setBackgroundColor(Color.TRANSPARENT)
                        Log.e("NPMobileAlertDialog", "view setColor")
                    }
                    val view2 = dialog!!.findViewById<View>(android.R.id.custom)
                    if (view2 != null) {
                        view2.setBackgroundColor(Color.TRANSPARENT)
                        Log.e("NPMobileAlertDialog", "view2 setColor")
                        val parent = view2.parent
                        if (parent is View) (parent as View).setBackgroundColor(Color.TRANSPARENT)
                    }

                    // 제목 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogTitle_textView) != null) {
                        val titleTextView = layoutView!!.findViewById<View>(R.id.dialogTitle_textView) as TextView
                        if (title == null || title!!.length == 0) titleTextView.visibility = View.GONE else {
                            titleTextView.visibility = View.VISIBLE
                            titleTextView.text = StringUtil.getNullToSpace(title)
                        }
                    }

                    // 메시지 셋팅
                    if (!TextUtils.isEmpty(message) && layoutView!!.findViewById<View?>(R.id.dialogMessage_textView) != null) {
                        val messageTextView = layoutView!!.findViewById<View>(R.id.dialogMessage_textView) as TextView
                        messageTextView.text = StringUtil.getNullToSpace(message)
                    }

                    val cancel = dialog!!.findViewById<View>(R.id.cancel)
                    if(cancel != null) {
                       cancel.setOnClickListener { dialog!!.dismiss() }
                    }
                    if(image != null) {
                        val messageTextView = layoutView!!.findViewById<View>(R.id.dialogMessageImage) as ImageView?
                        Glide.with(context!!).load(image).into(messageTextView!!)
                    }

                    //list adapter 셋팅
                    if (recyclerView !=null && recyclerView?.size!! > 0 ){
                       var productAdapter = SelectProductDialogAdapter(recyclerView!!)
                        val listText = layoutView!!.findViewById<View>(R.id.recyclerViewList) as RecyclerView
                        listText.layoutManager = LinearLayoutManager(context)
                        listText.adapter = productAdapter
                    }

//                    //Sub 메시지 셋팅
//                    if (!TextUtils.isEmpty(subMessage) && layoutView.findViewById(R.id.dialogSubMessage_textView) !=null ) {
//                        TextView subMessageTextView = (TextView) layoutView.findViewById(R.id.dialogSubMessage_textView);
//                        subMessageTextView.setText(StringUtil.getNullToSpace(this.subMessage));
//                    }
                    if (layoutView!!.findViewById<View?>(R.id.dialogPositive_button) != null) {
                        val positiveBtn = layoutView!!.findViewById<View>(R.id.dialogPositive_button) as TextView
                        if (positiveButtonColor != 0) positiveBtn.setBackgroundResource(positiveButtonColor)
                        if (positiveButtonOnClickListener != null) {
                            // Positive Button 셋팅
                            positiveBtn.text = positiveButtonText
                            positiveBtn.setOnClickListener { v ->
                                positiveButtonOnClickListener!!.onClick(v)
                                if (isPositiveDismiss && !isBleConnect) {
                                    dialog!!.dismiss()
                                } else {
                                    positiveBtn.isClickable = false
//                                    positiveBtn.setOnClickListener(null)
                                    positiveBtn.setText(R.string.scan_connecting)
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            positiveBtn.visibility = View.VISIBLE
                        } else if (inspectionOnClickListener != null) {
                            positiveBtn.text = positiveButtonText
                            positiveBtn.setOnClickListener { v ->
                                inspectionOnClickListener!!.onItemClick(tag)
                                dismiss()
                            }
                            positiveBtn.visibility = View.VISIBLE
                        } else {
                            positiveBtn.visibility = View.GONE
                        }
                    }


                    // Negative Button 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogNegative_button) != null) {
                        val negativeBtn = layoutView!!.findViewById<View>(R.id.dialogNegative_button) as TextView
                        if (negativeButtonColor != 0) negativeBtn.setBackgroundResource(negativeButtonColor)

                        if (negativeButtonOnClickListener != null) {
                            negativeBtn.text = negativeButtonText
                            negativeBtn.setOnClickListener { v ->
                                negativeButtonOnClickListener!!.onClick(v)
                                if (isNegativeDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            negativeBtn.visibility = View.VISIBLE
                        } else {
                            negativeBtn.visibility = View.GONE
                        }
                    }


                    // Neutral Button 셋팅
                    if (layoutView!!.findViewById<View?>(R.id.dialogNeutral_button) != null) {
                        val neutralBtn = layoutView!!.findViewById<View>(R.id.dialogNeutral_button) as TextView
                        if (neutralButtonOnClickListener != null) {
                            neutralBtn.text = neutralButtonText
                            neutralBtn.setOnClickListener { v ->
                                neutralButtonOnClickListener!!.onClick(v)
                                if (isNeutralDismiss) {
                                    dialog!!.dismiss()
                                }
                                if (editText != null) CommonUtil.hideKeyboard(editText)
                            }
                            neutralBtn.visibility = View.VISIBLE
                        } else {
                            neutralBtn.visibility = View.GONE
                        }
                    }
                    if (layoutView!!.findViewById<View?>(R.id.exitButton) != null) {
                        val exit = layoutView!!.findViewById<View>(R.id.exitButton) as ImageView
                        exit.setOnClickListener { dismiss() }
                    }
                }
            } catch (e: Exception) {
                e("", e)
            }
            return dialog!!
        }

        fun dismiss(){
            if (dialog!!.isShowing)
                dialog!!.dismiss()
        }
    }
}