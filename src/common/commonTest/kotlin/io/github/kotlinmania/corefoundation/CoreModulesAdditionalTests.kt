package io.github.kotlinmania.corefoundation

import io.github.kotlinmania.corefoundation.characterset.CFCharacterSet
import io.github.kotlinmania.corefoundation.characterset.kCFCharacterSetDecimalDigit
import io.github.kotlinmania.corefoundation.error.CFError
import io.github.kotlinmania.corefoundation.error.kCFErrorDomainPOSIX
import io.github.kotlinmania.corefoundation.machport.CFMachPort
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.set.CFSet
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CoreModulesAdditionalTests {
    @Test
    fun numberConversionsAndOrdering() {
        val i = CFNumber.from(42)
        val l = CFNumber.from(9_000_000_000L)
        val f = CFNumber.from(2.5f)
        val d = CFNumber.from(3.125)

        assertEquals(42, i.toI32())
        assertEquals(9_000_000_000L, l.toI64())
        assertEquals(2.5f, f.toF32())
        assertEquals(3.125, d.toF64())
        assertEquals(Ordering.Less, i.cmp(l))

        listOf(i, l, f, d).forEach { it.drop() }
    }

    @Test
    fun cfErrorDomainCodeAndDescription() {
        val err = CFError.new(kCFErrorDomainPOSIX, 2L)
        assertEquals(2L, err.code())
        assertEquals("NSPOSIXErrorDomain", err.domain().toString())
        assertTrue(err.description().charLen() > 0L)
        assertEquals("a Core Foundation error", err.asRustError().description())
        err.drop()
    }

    @Test
    fun cfSetAndCharacterSetOperations() {
        val a = CFString.new("one")
        val b = CFString.new("two")
        val set = CFSet.fromSlice(listOf(a, b, a))
        assertEquals(2, set.len())
        assertFalse(set.isEmpty())
        assertTrue(set.contains(a))

        val digits = CFCharacterSet.predefined(kCFCharacterSetDecimalDigit)
        assertTrue(digits.containsChar('7'))
        assertFalse(digits.containsChar('Z'))

        val customRange = CFCharacterSet.withCharactersInRange(CFRange('a'.code, 3))
        assertTrue(customRange.containsChar('b'))
        assertFalse(customRange.containsChar('z'))

        assertTrue(CFMachPort.typeId() > 0uL)

        customRange.drop()
        digits.drop()
        set.drop()
        b.drop()
        a.drop()
    }
}
