package com.phonecam.ui

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.camera.view.PreviewView
import com.phonecam.R

class MainScreen(context: Context) : FrameLayout(context) {
    val preview = PreviewView(context)

    val switchButton = Button(context).apply { setText(R.string.switch_camera) }

    private val status = TextView(context).apply {
        textSize = 20f
        setTextColor(Color.WHITE)
        setBackgroundColor(0x99000000.toInt())
        setPadding(48, 24, 48, 24)
    }

    init {
        addView(preview)
        addView(status, wrapped(Gravity.TOP or Gravity.START))
        addView(switchButton, wrapped(Gravity.BOTTOM or Gravity.END))
    }

    fun showStatus(text: String) {
        status.text = text
    }

    private fun wrapped(gravity: Int) =
        LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, gravity)
}
