package com.me.maclauncher

import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isSystemApp: Boolean = false
) {
    companion object {
        fun fromApplicationInfo(info: ApplicationInfo, packageManager: android.content.pm.PackageManager): AppInfo {
            val label = info.loadLabel(packageManager).toString()
            val icon = info.loadIcon(packageManager)
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            return AppInfo(info.packageName, label, icon, isSystem)
        }
    }
}