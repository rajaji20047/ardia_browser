package com.ardia.android.browse

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PopupBlockerMode(val wire: String) {
    Ask("ask"),
    On("on"),
    Off("off"),
    ;

    companion object {
        fun of(wire: String?): PopupBlockerMode = entries.firstOrNull { it.wire == wire } ?: Ask
    }
}

class PopupBlockerStore(context: Context) {
    private val preferences = (context.applicationContext ?: context)
        .getSharedPreferences("ardia-popup-blocker", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(PopupBlockerMode.of(preferences.getString(MODE, null)))
    val mode: StateFlow<PopupBlockerMode> = state.asStateFlow()

    fun set(next: PopupBlockerMode) {
        if (next == state.value) return
        state.value = next
        preferences.edit().putString(MODE, next.wire).apply()
    }

    private companion object {
        const val MODE = "mode"
    }
}
