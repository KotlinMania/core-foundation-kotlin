// port-lint: tests src/base.rs
package io.github.kotlinmania.corefoundation.base

import io.github.kotlinmania.corefoundation.boolean.CFBoolean
import io.github.kotlinmania.corefoundation.string.CFString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BaseInlineTests {
    @Test
    fun cftypeInstanceOf() {
        val string = CFString.fromStaticString("foo")
        val cftype = string.asCftype()

        assertTrue(cftype.instanceOf<CFString>())
        assertFalse(cftype.instanceOf<CFBoolean>())

        cftype.drop()
        string.drop()
    }

    @Test
    fun asCftypeRetainCount() {
        val string = CFString.fromStaticString("alongerstring")
        assertEquals(1L, string.retainCount())
        val cftype = string.asCftype()
        assertEquals(2L, cftype.retainCount())
        string.drop()
        assertEquals(1L, cftype.retainCount())
        cftype.drop()
    }

    @Test
    fun intoCftypeRetainCount() {
        val string = CFString.fromStaticString("alongerstring")
        assertEquals(1L, string.retainCount())
        val cftype = string.intoCftype()
        assertEquals(1L, cftype.retainCount())
        cftype.drop()
    }

    @Test
    fun asCftypeAndDowncast() {
        val string = CFString.fromStaticString("alongerstring")
        val cftype = string.asCftype()
        val string2 = cftype.downcast<CFString>()!!
        assertEquals("alongerstring", string2.toString())

        assertEquals(3L, string.retainCount())
        assertEquals(3L, cftype.retainCount())
        assertEquals(3L, string2.retainCount())
        assertNull(cftype.downcast<CFBoolean>())

        string2.drop()
        cftype.drop()
        string.drop()
    }

    @Test
    fun intoCftypeAndDowncastInto() {
        val string = CFString.fromStaticString("alongerstring")
        val cftype = string.intoCftype()
        val string2 = cftype.downcastInto<CFString>()!!
        assertEquals("alongerstring", string2.toString())
        assertEquals(1L, string2.retainCount())
        string2.drop()
    }
}
