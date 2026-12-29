package com.ruvo.elite

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView

class MainActivity : Activity() {

    private val bg = Color.rgb(8, 13, 24)
    private val cyan = Color.rgb(0, 217, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(155, 173, 195)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(24, 35, 24, 24)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(text("RUVO ELITE", 30, cyan, true))
        content.addView(text("YOUR PERSONAL AI SYSTEM", 12, muted, false))

        content.addView(space(32))

        content.addView(text("Welcome back.", 25, white, true))
        content.addView(text(
            "Your personal intelligence dashboard.",
            14, muted, false
        ))

        content.addView(space(25))

        content.addView(card(
            "AI BRAIN",
            "Core intelligence system",
            "STATUS: INITIALIZING"
        ))

        content.addView(card(
            "LONG-TERM MEMORY",
            "Personal knowledge and smart recall",
            "STATUS: NOT CONNECTED"
        ))

        content.addView(card(
            "SECURITY",
            "Owner verification and protection",
            "STATUS: SETUP PENDING"
        ))

        content.addView(card(
            "SMART COMMANDS",
            "Apps, search and phone actions",
            "STATUS: SETUP PENDING"
        ))

        content.addView(space(25))
        content.addView(text("RUVO ELITE  •  VERSION 1.0", 12, muted, false))

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun card(title: String, description: String, status: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(19, 29, 45))
        }

        box.addView(text(title, 18, cyan, true))
        box.addView(space(7))
        box.addView(text(description, 14, white, false))
        box.addView(space(10))
        box.addView(text(status, 11, muted, true))

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = 14
        box.layoutParams = params

        return box
    }

    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun space(height: Int): TextView {
        return TextView(this).apply {
            this.height = height
        }
    }
}
