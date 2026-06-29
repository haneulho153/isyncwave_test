package com.imedisync.isyncwave.common.layout.widget

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.text.Editable
import android.text.InputFilter
import android.text.Spanned
import android.text.TextUtils
import android.text.method.MovementMethod
import android.util.AttributeSet
import android.view.ActionMode
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.textclassifier.TextClassifier
import android.widget.EditText
import android.widget.ListPopupWindow
import android.widget.PopupWindow
import android.widget.TextView
//import androidx.core.widget.RichContentReceiverCompat
import com.imedisync.isyncwave.common.util.CommonUtil

class EmojiEditTextFilter @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : androidx.appcompat.widget.AppCompatEditText(context, attrs) {

    override fun setFilters(filters: Array<out InputFilter>?) {
        var filter = arrayOf(object: InputFilter {
            override fun filter(source: CharSequence?, start: Int, end: Int, dest: Spanned?, dstart: Int, dend: Int): CharSequence? {
                for (index in start until end) {
                    source?.get(index)?.let {
                        val type: Int = Character.getType(it)
                        if (type == Character.SURROGATE.toInt() ||
                            type == Character.NON_SPACING_MARK.toInt() ||
                            type == Character.OTHER_SYMBOL.toInt()) {
                            return ""
                        }
                    }
                }
                return null
            }
        })
        super.setFilters(filter)
    }
}