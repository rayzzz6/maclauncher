package com.me.maclauncher

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DockManager(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("dock_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val pinnedKey = "pinned_packages"

    // Default dock apps (package name -> optional custom label)
    private val defaultDockApps = listOf(
        "com.termux" to "Termux",
        "com.termux.x11" to "Termux:X11",
        "org.mozilla.firefox" to "Firefox",
        "com.android.documentsui" to "Files",
        "com.winlator" to "Winlator"
    )

    fun getPinnedPackages(): List<String> {
        val json = prefs.getString(pinnedKey, null)
        return if (json != null) {
            gson.fromJson(json, object : TypeToken<List<String>>() {}.type) ?: defaultDockApps.map { it.first }
        } else {
            defaultDockApps.map { it.first }
        }
    }

    fun setPinnedPackages(packages: List<String>) {
        val json = gson.toJson(packages)
        prefs.edit().putString(pinnedKey, json).apply()
    }

    fun isPinned(packageName: String): Boolean {
        return getPinnedPackages().contains(packageName)
    }

    fun togglePin(packageName: String): Boolean {
        val current = getPinnedPackages().toMutableList()
        val isPinned = current.contains(packageName)
        if (isPinned) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        setPinnedPackages(current)
        return !isPinned // return new pinned state
    }

    fun getDefaultDockApps(): List<Pair<String, String>> = defaultDockApps

    fun getDockAppsWithLabels(packageManager: android.content.pm.PackageManager): List<DockApp> {
        val pinned = getPinnedPackages()
        return pinned.map { packageName ->
            val label = try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
            } catch (e: Exception) {
                defaultDockApps.firstOrNull { it.first == packageName }?.second ?: packageName
            }
            DockApp(packageName, label)
        }
    }
}

data class DockApp(
    val packageName: String,
    val label: String
)