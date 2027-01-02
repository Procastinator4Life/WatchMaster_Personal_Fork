package com.pranshulgg.watchmaster.core.prefs

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object DisplayPrefs {
    private const val FILE = "display_prefs"
    private const val KEY_HIDE_RATINGS = "hide_ratings"

    var hideRatings by mutableStateOf(false)
        private set

    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        hideRatings = context.applicationContext
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(KEY_HIDE_RATINGS, false)
        loaded = true
    }

    fun setHideRatings(context: Context, value: Boolean) {
        hideRatings = value
        context.applicationContext
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HIDE_RATINGS, value)
            .apply()
    }
}