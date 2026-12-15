import com.leavly.demo.section.onboarding.DemoEnrollment
import com.leavly.demo.core.ExchangeRules

fun main() {
    check(DemoEnrollment.resolve("ava@example.com") == "ava")
    check(DemoEnrollment.resolve(" LEO@EXAMPLE.COM ") == "leo")
    check(DemoEnrollment.resolve("maya@example.com") == "maya")
    check(DemoEnrollment.resolve("employee@company.com") == null)
    check(DemoEnrollment.resolve("") == null)
    check(DemoEnrollment.resolve("ava@example.com.evil.test") == null)
    check(DemoEnrollment.emailFor("maya") == "maya@example.com")
    check(!DemoEnrollment.isKnown("unknown"))
    check(!DemoEnrollment.isKnown(null))
    check(DemoEnrollment.sampleEmails.size == 3)
    val initial = ExchangeRules.initial()
    val after = ExchangeRules.switch(initial, DemoEnrollment.resolve("leo@example.com")!!)
    check(after.current == "leo" && after.available("leo") == 40)
    check(after.employees == initial.employees && after.listings == initial.listings && after.receipts.isEmpty())
    println("v0.4 onboarding fixture: 12 assertions passed")
}
