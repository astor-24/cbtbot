package com.crypax.cbtbot

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val NAME = "cbt_prefs"
    private lateinit var sp: SharedPreferences

    fun init(ctx: Context) {
        if (!::sp.isInitialized) {
            sp = ctx.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)
        }
    }

    var apiKey: String
        get() = sp.getString("api_key", "") ?: ""
        set(v) { sp.edit().putString("api_key", v).apply() }

    var endpoint: String
        get() = sp.getString("endpoint", "https://api.openai.com/v1/chat/completions") ?: ""
        set(v) { sp.edit().putString("endpoint", v).apply() }

    var model: String
        get() = sp.getString("model", "gpt-4o-mini") ?: ""
        set(v) { sp.edit().putString("model", v).apply() }

    var autoAnswer: Boolean
        get() = sp.getBoolean("auto_answer", true)
        set(v) { sp.edit().putBoolean("auto_answer", v).apply() }

    var delayMs: Long
        get() = sp.getLong("delay_ms", 800L)
        set(v) { sp.edit().putLong("delay_ms", v).apply() }
}
