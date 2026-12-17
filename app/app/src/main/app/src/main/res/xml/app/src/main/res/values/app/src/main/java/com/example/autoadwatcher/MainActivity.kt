package com.example.autoadwatcher

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("watcher", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }

        layout.addView(TextView(this).apply {
            text = "Auto Ad Watcher"
            textSize = 28f
        })

        val status = TextView(this).apply {
            textSize = 18f
            text = if (prefs.getBoolean("enabled", false))
                "Monitoring: ON" else "Monitoring: OFF"
        }

        val masterSwitch = Switch(this).apply {
            text = "Enable Auto Ad Watcher"
            isChecked = prefs.getBoolean("enabled", false)

            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("enabled", checked).apply()
                status.text = if (checked)
                    "Monitoring: ON" else "Monitoring: OFF"
            }
        }

        layout.addView(masterSwitch)
        layout.addView(status)

        layout.addView(Button(this).apply {
            text = "Accessibility Settings"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        })

        layout.addView(TextView(this).apply {
            text = "Select apps to monitor"
            textSize = 22f
            setPadding(0, 30, 0, 15)
        })

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val apps = packageManager
            .queryIntentActivities(intent, 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString() }

        for (app in apps) {
            val pkg = app.activityInfo.packageName

            layout.addView(CheckBox(this).apply {
                text = app.loadLabel(packageManager)

                isChecked = prefs.getStringSet(
                    "selected_apps", emptySet()
                )?.contains(pkg) == true

                setOnCheckedChangeListener { _, checked ->
                    val selected = prefs.getStringSet(
                        "selected_apps", emptySet()
                    )?.toMutableSet() ?: mutableSetOf()

                    if (checked) selected.add(pkg)
                    else selected.remove(pkg)

                    prefs.edit().putStringSet(
                        "selected_apps", selected
                    ).apply()
                }
            })
        }

        setContentView(ScrollView(this).apply {
            addView(layout)
        })

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }
    }
}
