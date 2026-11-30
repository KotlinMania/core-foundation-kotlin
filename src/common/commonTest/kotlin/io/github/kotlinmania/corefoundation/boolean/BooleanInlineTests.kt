// port-lint: tests src/boolean.rs
package io.github.kotlinmania.corefoundation.boolean

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class BooleanInlineTests {
    @Test
    fun toAndFromBool() {
        val bFalse = CFBoolean.from(false)
        val bTrue = CFBoolean.from(true)
        assertNotEquals(bFalse, bTrue)
        assertEquals(CFBoolean.falseValue(), bFalse)
        assertEquals(CFBoolean.trueValue(), bTrue)
        assertFalse(bFalse.intoBoolean())
        assertTrue(bTrue.intoBoolean())
        bFalse.drop()
        bTrue.drop()
    }
}
