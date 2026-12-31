package com.juggle.home

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()
    private val navy = Color.rgb(19, 27, 45)
    private val card = Color.rgb(39, 54, 79)
    private val accent = Color.rgb(135, 190, 255)

    private fun heading(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 13f
        setTextColor(accent)
        setPadding(0, dp(22), 0, dp(10))
    }

    private fun appButton(label: String, detail: String, enabled: Boolean = false, action: (() -> Unit)? = null): LinearLayout {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(card))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(card)
                cornerRadius = dp(6).toFloat()
            }
        }
        val name = TextView(this).apply {
            text = label
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val status = TextView(this).apply {
            text = detail
            textSize = 12f
            setTextColor(if (enabled) accent else Color.LTGRAY)
            setPadding(0, dp(3), 0, 0)
        }
        item.addView(name)
        item.addView(status)
        item.isClickable = enabled && action != null
        item.isFocusable = item.isClickable
        if (item.isClickable) item.setOnClickListener { action?.invoke() }
        item.alpha = if (enabled) 1f else 0.88f
        return item
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy

        val scroll = ScrollView(this)
        scroll.setFillViewport(true)
        scroll.setBackgroundColor(navy)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(24))
            setBackgroundColor(navy)
        }
        scroll.addView(root)

        root.addView(TextView(this).apply {
            text = "Juggle Home"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(58)))

        root.addView(TextView(this).apply {
            text = "Your Juggle ecosystem, all in one place"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(38)))

        root.addView(heading("JUGGLE APPS"))
        root.addView(TextView(this).apply {
            text = "Your Juggle services will appear here as they are built."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 0, 0, dp(10))
        })

        val juggleApps = listOf(
            "Juggle Search" to "Search the web",
            "Juggle Mail" to "Email and inbox",
            "Juggle Drive" to "Cloud files and documents",
            "Juggle Photos" to "Photos and albums",
            "Juggle Maps" to "Maps and navigation",
            "Juggle Play Store" to "Discover Juggle apps"
        )
        for ((name, description) in juggleApps) {
            val tile = appButton(name, "IN DEVELOPMENT  ·  $description")
            root.addView(tile, LinearLayout.LayoutParams(-1, dp(68)).apply { bottomMargin = dp(8) })
        }

        root.addView(heading("PHONE APPS"))
        val search = EditText(this).apply {
            hint = "Search installed phone apps"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(52)))

        val appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(appList)

        val pm = packageManager
        val launchables = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            PackageManager.MATCH_ALL
        )
        val sorted = launchables.sortedBy { it.loadLabel(pm).toString().lowercase() }

        fun populate(query: String) {
            appList.removeAllViews()
            val matches = sorted.filter { it.loadLabel(pm).toString().contains(query, ignoreCase = true) }
            for (info in matches.take(100)) {
                val label = info.loadLabel(pm).toString()
                val btn = Button(this).apply {
                    text = label
                    isAllCaps = false
                    setTextColor(Color.WHITE)
                    setBackgroundTintList(android.content.res.ColorStateList.valueOf(card))
                    setOnClickListener {
                        val launchIntent = pm.getLaunchIntentForPackage(info.activityInfo.packageName)
                        if (launchIntent != null) startActivity(launchIntent)
                    }
                }
                appList.addView(btn, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(5) })
            }
            if (matches.isEmpty()) {
                appList.addView(TextView(this).apply {
                    text = "No matching installed apps"
                    setTextColor(Color.LTGRAY)
                    setPadding(0, dp(16), 0, 0)
                })
            }
        }

        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { populate(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        populate("")
        setContentView(scroll)
    }
}
