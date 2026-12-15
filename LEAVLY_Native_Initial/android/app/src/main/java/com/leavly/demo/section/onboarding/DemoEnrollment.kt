package com.leavly.demo.section.onboarding

/** Local-only fixture mapping. This does not verify identity or authenticate an employee. */
object DemoEnrollment {
    private val fixtures = linkedMapOf(
        "ava@example.com" to "ava",
        "leo@example.com" to "leo",
        "maya@example.com" to "maya"
    )
    val sampleEmails: List<String> get() = fixtures.keys.toList()
    fun resolve(email: String): String? = fixtures[email.trim().lowercase(java.util.Locale.ROOT)]
    fun emailFor(employeeId: String): String? = fixtures.entries.firstOrNull { it.value == employeeId }?.key
    fun isKnown(employeeId: String?): Boolean = employeeId != null && fixtures.containsValue(employeeId)
}
