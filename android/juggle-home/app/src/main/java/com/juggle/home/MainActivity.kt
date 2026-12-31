package com.juggle.home

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(19, 27, 45)
        window.navigationBarColor = Color.rgb(19, 27, 45)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.setPadding(dp(22), dp(28), dp(22), dp(18))
        root.setBackgroundColor(Color.rgb(19, 27, 45))

        val title = TextView(this)
        title.text = "Juggle Home"
        title.textSize = 30f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER
        root.addView(title, LinearLayout.LayoutParams(-1, dp(60)))

        val subtitle = TextView(this)
        subtitle.text = "Your apps, all in one place"
        subtitle.textSize = 15f
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.gravity = Gravity.CENTER
        root.addView(subtitle, LinearLayout.LayoutParams(-1, dp(40)))

        val search = EditText(this)
        search.hint = "Search installed apps"
        search.setSingleLine(true)
        search.setTextColor(Color.WHITE)
        search.setHintTextColor(Color.LTGRAY)
        search.setPadding(dp(14), dp(10), dp(14), dp(10))
        root.addView(search, LinearLayout.LayoutParams(-1, dp(52)))

        val appsTitle = TextView(this)
        appsTitle.text = "QUICK LAUNCH"
        appsTitle.setTextColor(Color.rgb(135, 190, 255))
        appsTitle.textSize = 12f
        appsTitle.setPadding(0, dp(24), 0, dp(10))
        root.addView(appsTitle)

        val appList = LinearLayout(this)
        appList.orientation = LinearLayout.VERTICAL
        root.addView(appList, LinearLayout.LayoutParams(-1, 0, 1f))

        val pm = packageManager
        val launchables = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL)
        val sorted = launchables.sortedBy { it.loadLabel(pm).toString().lowercase() }
        fun populate(query: String) {
            appList.removeAllViews()
            val matches = sorted.filter { it.loadLabel(pm).toString().contains(query, ignoreCase = true) }
            for (info in matches.take(40)) {
                val label = info.loadLabel(pm).toString()
                val btn = Button(this)
                btn.text = label
                btn.isAllCaps = false
                btn.setTextColor(Color.WHITE)
                btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(39, 54, 79)))
                btn.setOnClickListener {
                    val intent = pm.getLaunchIntentForPackage(info.activityInfo.packageName)
                    if (intent != null) startActivity(intent)
                }
                appList.addView(btn, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(5) })
            }
            if (matches.isEmpty()) {
                val empty = TextView(this)
                empty.text = "No matching apps"
                empty.setTextColor(Color.LTGRAY)
                empty.setPadding(0, dp(16), 0, 0)
                appList.addView(empty)
            }
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { populate(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        populate("")
        setContentView(root)
    }
}
