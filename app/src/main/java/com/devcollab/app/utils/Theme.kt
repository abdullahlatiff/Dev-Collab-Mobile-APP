// Remembers the choice between the dark and the light theme.
package com.devcollab.app.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

private const val KEY_DARK = "dark"

// A file of its own, because logging out empties the "session" file
private fun settings(context: Context) = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

// Dark is the default, whatever the phone's own setting is
fun isDarkTheme(context: Context): Boolean {
    return settings(context).getBoolean(KEY_DARK, true)
}

fun saveTheme(context: Context, isDark: Boolean) {
    settings(context).edit().putBoolean(KEY_DARK, isDark).apply()
    applyTheme(isDark)
}

// Android makes the open screens again, with the colours of values or values-night
fun applyTheme(isDark: Boolean) {
    val mode = if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
    AppCompatDelegate.setDefaultNightMode(mode)
}
