// port-lint: tests src/date.rs
package io.github.kotlinmania.corefoundation.date

import io.github.kotlinmania.rustlang.core.cmp.Ordering
import kotlin.test.Test
import kotlin.test.assertEquals

class DateInlineTests {
    @Test
    fun dateComparison() {
        val now = CFDate.now()
        val past = CFDate.new(now.absTime() - 1.0)
        assertEquals(Ordering.Greater, now.cmp(past))
        assertEquals(Ordering.Equal, now.cmp(now))
        assertEquals(Ordering.Less, past.cmp(now))
        past.drop()
        now.drop()
    }

    @Test
    fun dateEquality() {
        val now = CFDate.now()
        val sameTime = CFDate.new(now.absTime())
        assertEquals(now, sameTime)
        sameTime.drop()
        now.drop()
    }
}
