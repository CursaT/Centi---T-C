package com.centi.app.data

import android.content.Context

/**
 * Stores the API key on the device. Fine for a personal build.
 * Before sharing Centi publicly, move the key to a server (see README).
 */
class KeyStore(context: Context) {
    private val prefs = context.getSharedPreferences("centi", Context.MODE_PRIVATE)

    var apiKey: String
        get() = prefs.getString("api_key", "").orEmpty()
        set(value) {
            prefs.edit().putString("api_key", value.trim()).apply()
        }
}
