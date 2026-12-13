package com.me.maclauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var dockManager: DockManager
    private lateinit var dockContainer: LinearLayout
    private lateinit var appDrawerRecyclerView: RecyclerView
    private lateinit var clockText: TextView
    private val clockHandler = Handler(Looper.getMainLooper())
    private var allApps: List<AppInfo> = emptyList()
    private var dockApps: List<DockApp> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dockManager = DockManager(this)
        dockContainer = findViewById(R.id.dockIconsContainer)
        appDrawerRecyclerView = findViewById(R.id.appDrawerRecyclerView)
        clockText = findViewById(R.id.clockText)

        setupClock()
        loadApps()
        setupAppDrawer()
        updateDock()
    }

    override fun onResume() {
        super.onResume()
        // Refresh in case apps were installed/uninstalled
        loadApps()
        setupAppDrawer()
        updateDock()
    }

    private fun setupClock() {
        clockHandler.post(object : Runnable {
            override fun run() {
                val format = SimpleDateFormat("HH:mm", Locale.getDefault())
                clockText.text = format.format(Date())
                clockHandler.postDelayed(this, 1000)
            }
        })
    }

    private fun loadApps() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.GET_META_DATA)

        val appsMap = mutableMapOf<String, AppInfo>()

        for (resolveInfo in resolveInfos) {
            val packageName = resolveInfo.activityInfo.packageName
            if (!appsMap.containsKey(packageName)) {
                try {
                    val appInfo = pm.getApplicationInfo(packageName, 0)
                    val app = AppInfo.fromApplicationInfo(appInfo, pm)
                    appsMap[packageName] = app
                } catch (e: Exception) {
                    // Ignore apps we can't load
                }
            }
        }

        allApps = appsMap.values.toList().sortedBy { it.label.lowercase() }
    }

    private fun setupAppDrawer() {
        appDrawerRecyclerView.layoutManager = GridLayoutManager(this, 4)
        val adapter = AppDrawerAdapter(
            context = this,
            apps = allApps,
            dockManager = dockManager,
            onAppClick = { app -> launchApp(app.packageName) },
            onAppLongClick = { app -> showPinDialog(app) }
        )
        appDrawerRecyclerView.adapter = adapter
    }

    private fun updateDock() {
        dockApps = dockManager.getDockAppsWithLabels(packageManager)
        dockContainer.removeAllViews()

        val inflater = LayoutInflater.from(this)

        for (dockApp in dockApps) {
            val view = inflater.inflate(R.layout.dock_item, dockContainer, false)
            val iconContainer = view.findViewById<FrameLayout>(R.id.iconContainer)
            val iconView = view.findViewById<ImageView>(R.id.dockIcon)
            val labelView = view.findViewById<TextView>(R.id.dockLabel)

            labelView.text = dockApp.label

            // Load icon
            try {
                val appInfo = packageManager.getApplicationInfo(dockApp.packageName, 0)
                val icon = packageManager.getApplicationIcon(appInfo)
                iconView.setImageDrawable(icon)
            } catch (e: Exception) {
                iconView.setImageResource(android.R.drawable.sym_def_app_icon)
            }

            iconContainer.setOnClickListener {
                launchApp(dockApp.packageName)
            }

            iconContainer.setOnLongClickListener {
                showUnpinDialog(dockApp)
                true
            }

            dockContainer.addView(view)
        }
    }

    private fun launchApp(packageName: String) {
        val pm = packageManager
        val intent = pm.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            startActivity(intent)
        } else {
            Toast.makeText(this, R.string.app_not_installed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPinDialog(app: AppInfo) {
        val isPinned = dockManager.isPinned(app.packageName)
        val message = if (isPinned) getString(R.string.unpin_from_dock) else getString(R.string.pin_to_dock)

        android.app.AlertDialog.Builder(this)
            .setTitle(app.label)
            .setMessage(message)
            .setPositiveButton(android.R.string.yes) { _, _ ->
                val newPinnedState = dockManager.togglePin(app.packageName)
                updateDock()
                val toastMsg = if (newPinnedState) R.string.pinned_to_dock else R.string.unpinned_from_dock
                Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(android.R.string.no, null)
            .show()
    }

    private fun showUnpinDialog(dockApp: DockApp) {
        android.app.AlertDialog.Builder(this)
            .setTitle(dockApp.label)
            .setMessage(getString(R.string.unpin_from_dock))
            .setPositiveButton(android.R.string.yes) { _, _ ->
                dockManager.togglePin(dockApp.packageName)
                updateDock()
                Toast.makeText(this, R.string.unpinned_from_dock, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(android.R.string.no, null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        clockHandler.removeCallbacksAndMessages(null)
    }
}