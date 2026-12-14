# Project: LinuxMac Desktop Launcher

Build a native Android desktop launcher using Kotlin and Jetpack Compose. Not a web app, not a webview.

## Design
- Linux + macOS hybrid look. Deep charcoal/black desktop background.
- Subtle glass-like dock, clean icons, minimal top panel, lightweight animations.
- Light and dark wallpaper/theme support.

## Features (all phases)
1. Full-screen desktop activity.
2. Customizable wallpaper.
3. Top panel with time, date and battery.
4. Bottom macOS-style dock.
5. App drawer with a grid.
6. Discover installed apps with PackageManager.
7. Show real app names and icons.
8. Launch real apps on tap.
9. App search.
10. Favourite shortcuts.
11. Long-press context menus.

## Technical rules
- Kotlin, Jetpack Compose, native Android APIs.
- DataStore for preferences. Efficient icon cache. Lazy grid.
- No background services, no root, no fake icons, no hardcoded app lists, no webview, no unnecessary dependencies.
- Prioritize low RAM, fast startup, smooth scrolling. Avoid heavy blur and shadows.
- Organize into several files and components, never one giant file.

## IMPORTANT CHANGES
- Convert the existing project in this folder from plain Views to Jetpack Compose. Keep package com.me.maclauncher and leave .github/workflows/build.yml unchanged. Delete old Views files, layouts and drawables that are no longer used.
- You cannot build locally (no Android SDK). GitHub Actions builds with Gradle 8.7. Do NOT run gradle. Write code carefully so it compiles first time, and double-check every import.
- Use exactly: AGP 8.4.0, Kotlin 1.9.22, kotlinCompilerExtensionVersion 1.5.10, Compose BOM 2024.02.00, androidx.activity:activity-compose 1.8.2, androidx.datastore:datastore-preferences 1.0.0, compileSdk 34, minSdk 26, targetSdk 34, JDK 17.
- No other libraries. No Gson.
- Manifest: HOME + DEFAULT + LAUNCHER intent filter, plus a queries block for the launcher intent so installed apps are visible. No app icon attribute.
- ONLY do Step 1 now: Compose setup, full-screen desktop with dark wallpaper, top panel (time, date, battery) and an empty dock placeholder. Nothing else. Then list the files you changed.
