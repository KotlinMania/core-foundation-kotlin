// port-lint: tests src/propertylist.rs
package io.github.kotlinmania.corefoundation.propertylist

import io.github.kotlinmania.corefoundation.base.CFEqual
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.boolean.CFBoolean
import io.github.kotlinmania.corefoundation.dictionary.CFDictionary
import io.github.kotlinmania.corefoundation.dictionary.CFDictionaryEntry
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.propertylist.kCFPropertyListImmutable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import io.github.kotlinmania.corefoundationsys.propertylist.kCFPropertyListXMLFormat_v1_0 as kCFPropertyListXMLFormatV10

class PropertylistInlineTests {
    @Test
    fun testPropertyListSerialization() {
        val bar = CFString.fromStaticString("Bar")
        val baz = CFString.fromStaticString("Baz")
        val boo = CFString.fromStaticString("Boo")
        val foo = CFString.fromStaticString("Foo")
        val tru = CFBoolean.trueValue()
        val n42 = CFNumber.from(1L shl 33)

        val dict1 =
            CFDictionary.fromCFTypePairs(
                listOf(
                    CFDictionaryEntry(bar.asCftype(), boo.asCftype()),
                    CFDictionaryEntry(baz.asCftype(), tru.asCftype()),
                    CFDictionaryEntry(foo.asCftype(), n42.asCftype()),
                ),
            )

        val data = createData(dict1.asCftypeRef(), kCFPropertyListXMLFormatV10.toLong()).unwrap()
        val (dict2, _) = createWithData(data, kCFPropertyListImmutable.toULong()).unwrap()
        assertEquals(1, CFEqual(dict1.asCftypeRef(), dict2))

        io.github.kotlinmania.corefoundation.base
            .CFRelease(CFTypeRef.fromVoidPtr(dict2))
        data.drop()
        dict1.drop()
        listOf(bar, baz, boo, foo).forEach { it.drop() }
        tru.drop()
        n42.drop()
    }

    @Test
    fun toPropertylistRetainCount() {
        val string = CFString.fromStaticString("alongerstring")
        assertEquals(1L, string.retainCount())

        val propertylist = string.toCFPropertyList()
        assertEquals(2L, string.retainCount())
        assertEquals(2L, propertylist.retainCount())

        string.drop()
        assertEquals(1L, propertylist.retainCount())
        propertylist.drop()
    }

    @Test
    fun downcastString() {
        val str = CFString.fromStaticString("Bar")
        val propertylist = str.toCFPropertyList()
        str.drop()
        val s2 = propertylist.downcast<CFString>()!!
        assertEquals("Bar", s2.toString())
        assertNull(propertylist.downcast<CFBoolean>())
        s2.drop()
        propertylist.drop()
    }

    @Test
    fun downcastBoolean() {
        val propertylist = CFBoolean.trueValue().toCFPropertyList()
        val b = propertylist.downcast<CFBoolean>()
        assertNotNull(b)
        assertNull(propertylist.downcast<CFString>())
        b.drop()
        propertylist.drop()
    }

    @Test
    fun downcastIntoFail() {
        val string = CFString.fromStaticString("alongerstring")
        val propertylist = string.toCFPropertyList()
        assertEquals(2L, string.retainCount())

        assertNull(propertylist.downcastInto<CFBoolean>())
        assertEquals(1L, string.retainCount())
        string.drop()
    }

    @Test
    fun downcastInto() {
        val string = CFString.fromStaticString("alongerstring")
        val propertylist = string.toCFPropertyList()
        assertEquals(2L, string.retainCount())

        val string2 = propertylist.downcastInto<CFString>()!!
        assertEquals("alongerstring", string2.toString())
        assertEquals(2L, string2.retainCount())
        string2.drop()
        string.drop()
    }
}
