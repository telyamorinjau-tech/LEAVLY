package com.leavly.demo.section.onboarding

import android.content.Context

/** Persists only a demo flag and fixture identifier. Not a security boundary. */
class DemoSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("leavly-demo-session-v4", Context.MODE_PRIVATE)
    fun activeEmployee(): String? = prefs.getString("employee", null)?.takeIf(DemoEnrollment::isKnown)
    fun begin(employeeId: String): Boolean {
        require(DemoEnrollment.isKnown(employeeId))
        return prefs.edit().putString("employee", employeeId).commit()
    }
    fun end(): Boolean = prefs.edit().remove("employee").commit()
}
