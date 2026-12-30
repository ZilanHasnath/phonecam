package com.phonecam.data

import android.content.Context
import java.security.SecureRandom

object PairingCode {
    private const val STORE = "phonecam"
    private const val KEY = "code"

    fun get(context: Context): String {
        val prefs = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)
        return prefs.getString(KEY, null)
            ?: create().also { prefs.edit().putString(KEY, it).apply() }
    }

    private fun create() = (100000 + SecureRandom().nextInt(900000)).toString()
}
