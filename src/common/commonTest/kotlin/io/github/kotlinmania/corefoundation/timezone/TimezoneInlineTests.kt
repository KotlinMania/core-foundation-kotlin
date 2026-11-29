// port-lint: tests timezone.rs
package io.github.kotlinmania.corefoundation.timezone

// Core Foundation time zone objects.

public class TimezoneInlineTests {
    @kotlin.test.Test
    public fun timezoneComparison() {
        val system = CFTimeZone.system()
        val default = CFTimeZone.default()
        check(system == default)
    }
}
