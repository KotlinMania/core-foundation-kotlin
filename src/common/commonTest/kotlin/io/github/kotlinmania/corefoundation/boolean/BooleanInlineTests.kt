// port-lint: tests boolean.rs
package io.github.kotlinmania.corefoundation.boolean

import io.github.kotlinmania.rustlang.core.convert.num.from

// A Boolean type.

public class BooleanInlineTests {
    @kotlin.test.Test
    public fun toAndFromBool() {
        val bFalse = CFBoolean.from(false)
        val bTrue = CFBoolean.from(true)
        check(bFalse != bTrue)
        check(bFalse == CFBoolean.falseValue())
        check(bTrue == CFBoolean.trueValue())
        check(!Boolean.from(bFalse))
        check(Boolean.from(bTrue))
    }
}
