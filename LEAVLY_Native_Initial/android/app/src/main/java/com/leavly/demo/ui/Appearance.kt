package com.leavly.demo.ui

enum class AppearanceMode { SYSTEM, LIGHT, DARK;
    fun isDark(systemDark: Boolean): Boolean = when(this) { SYSTEM -> systemDark; LIGHT -> false; DARK -> true }
    companion object {
        fun restore(saved: String?, legacyDark: Boolean?): AppearanceMode = entries.firstOrNull { it.name == saved }
            ?: when(legacyDark) { true -> DARK; false -> LIGHT; null -> SYSTEM }
    }
}
