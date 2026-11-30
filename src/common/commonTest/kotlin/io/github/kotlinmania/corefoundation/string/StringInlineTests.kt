// port-lint: tests src/string.rs
package io.github.kotlinmania.corefoundation.string

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StringInlineTests {
    @Test
    fun strCmp() {
        val cfstr = CFString.new("hello")
        assertTrue("hello".eq(cfstr))
        assertTrue(cfstr.eq("hello"))
        assertFalse(cfstr.eq("wrong"))
        assertFalse("wrong".eq(cfstr))
        val hello = "hello"
        assertTrue(hello.eq(cfstr))
        assertTrue(cfstr.eq(hello))
        cfstr.drop()
    }

    @Test
    fun stringAndBack() {
        val original = "The quick brown fox jumped over the slow lazy dog."
        val cfstr = CFString.fromStaticString(original)
        val converted = cfstr.toString()
        assertEquals(original, converted)
        assertEquals(original.length.toLong(), cfstr.charLen())
        cfstr.drop()
    }
}
