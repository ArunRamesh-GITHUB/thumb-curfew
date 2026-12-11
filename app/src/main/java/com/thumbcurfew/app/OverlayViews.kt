package com.thumbcurfew.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes

/** Plain-View covers drawn by [BlockerService]. */
object OverlayViews {
    private const val BACKGROUND = 0xFFF6F6FA.toInt()
    private const val TEXT = 0xFF1C1B22.toInt()
    private const val SUBTEXT = 0xFF5D5B66.toInt()
    private const val ACCENT = 0xFF3D5AFE.toInt()

    fun message(
        context: Context,
        @StringRes title: Int,
        @StringRes body: Int,
        @StringRes action: Int,
        onAction: () -> Unit
    ): View = column(context).apply {
        addView(text(context, title, 24f, TEXT, bold = true))
        addView(text(context, body, 16f, SUBTEXT).withTopMargin(context, 8))
        addView(button(context, action, primary = false, onAction).withTopMargin(context, 28))
    }

    fun tiktokQuestion(context: Context, onYes: () -> Unit, onNo: () -> Unit): View =
        column(context).apply {
            addView(text(context, R.string.overlay_tiktok_title, 26f, TEXT, bold = true))
            addView(text(context, R.string.overlay_tiktok_body, 16f, SUBTEXT).withTopMargin(context, 12))
            addView(button(context, R.string.overlay_tiktok_yes, primary = true, onYes).withTopMargin(context, 32))
            addView(button(context, R.string.overlay_tiktok_no, primary = false, onNo).withTopMargin(context, 12))
            addView(text(context, R.string.overlay_tiktok_off_note, 13f, SUBTEXT).withTopMargin(context, 20))
        }

    private fun column(context: Context) = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setBackgroundColor(BACKGROUND)
        val pad = dp(context, 32)
        setPadding(pad, pad, pad, pad)
        // Swallow every touch so nothing reaches the app underneath.
        isClickable = true
        isFocusable = false
    }

    private fun text(context: Context, @StringRes res: Int, sizeSp: Float, color: Int, bold: Boolean = false) =
        TextView(context).apply {
            setText(res)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun button(context: Context, @StringRes res: Int, primary: Boolean, onClick: () -> Unit) =
        Button(context).apply {
            setText(res)
            isAllCaps = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(if (primary) Color.WHITE else ACCENT)
            background = GradientDrawable().apply {
                cornerRadius = dp(context, 28).toFloat()
                if (primary) setColor(ACCENT) else {
                    setColor(Color.WHITE)
                    setStroke(dp(context, 1), ACCENT)
                }
            }
            minHeight = dp(context, 52)
            val h = dp(context, 24)
            setPadding(h, 0, h, 0)
            stateListAnimator = null
            setOnClickListener { onClick() }
        }

    private fun <T : View> T.withTopMargin(context: Context, topDp: Int): T = apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(context, topDp) }
    }

    private fun dp(context: Context, value: Int) =
        (value * context.resources.displayMetrics.density).toInt()
}
