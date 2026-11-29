// port-lint: tests date.rs
package io.github.kotlinmania.corefoundation.date

import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Equal
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Less

// Core Foundation date objects.

public class DateInlineTests {
    @kotlin.test.Test
    public fun dateComparison() {
        val now = CFDate.now()
        val past = CFDate.new(now.absTime() - 1.0)
        check(now.cmp(past) == Ordering.Greater)
        check(now.cmp(now) == Ordering.Equal)
        check(past.cmp(now) == Ordering.Less)
    }

    @kotlin.test.Test
    public fun dateEquality() {
        val now = CFDate.now()
        val sameTime = CFDate.new(now.absTime())
        check(now == sameTime)
    }
}
