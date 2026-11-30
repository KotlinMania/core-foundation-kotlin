// port-lint: tests src/timezone.rs
package io.github.kotlinmania.corefoundation.timezone

import io.github.kotlinmania.corefoundation.date.CFDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TimezoneInlineTests {
    @Test
    fun timezoneComparison() {
        val system = CFTimeZone.system()
        val defaultTz = CFTimeZone.default()
        assertEquals(system, defaultTz)
        assertTrue(system.name().charLen() > 0L)

        val fixed = CFTimeZone.new(3600.0)
        val now = CFDate.now()
        assertEquals(3600.0, fixed.secondsFromGmt(now))

        now.drop()
        fixed.drop()
        defaultTz.drop()
        system.drop()
    }
}
