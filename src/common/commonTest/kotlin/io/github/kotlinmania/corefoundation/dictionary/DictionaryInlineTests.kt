// port-lint: tests src/dictionary.rs
package io.github.kotlinmania.corefoundation.dictionary

import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.boolean.CFBoolean
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.string.CFString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DictionaryInlineTests {
    @Test
    fun dictionary() {
        val bar = CFString.fromStaticString("Bar")
        val baz = CFString.fromStaticString("Baz")
        val boo = CFString.fromStaticString("Boo")
        val foo = CFString.fromStaticString("Foo")
        val tru = CFBoolean.trueValue()
        val n42 = CFNumber.from(42)

        val d =
            CFDictionary.fromCFTypePairs(
                listOf(
                    CFDictionaryEntry(bar.asCftype(), boo.asCftype()),
                    CFDictionaryEntry(baz.asCftype(), tru.asCftype()),
                    CFDictionaryEntry(foo.asCftype(), n42.asCftype()),
                ),
            )

        val (v1, v2) = d.getKeysAndValues()
        assertEquals(
            setOf(bar.asCftypeRef().asVoidPtr(), baz.asCftypeRef().asVoidPtr(), foo.asCftypeRef().asVoidPtr()),
            v1.toSet(),
        )
        assertEquals(
            setOf(boo.asCftypeRef().asVoidPtr(), tru.asCftypeRef().asVoidPtr(), n42.asCftypeRef().asVoidPtr()),
            v2.toSet(),
        )

        d.drop()
        listOf(bar, baz, boo, foo).forEach { it.drop() }
        tru.drop()
        n42.drop()
    }

    @Test
    fun mutableDictionary() {
        val bar = CFString.fromStaticString("Bar")
        val baz = CFString.fromStaticString("Baz")
        val boo = CFString.fromStaticString("Boo")
        val foo = CFString.fromStaticString("Foo")
        val tru = CFBoolean.trueValue()
        val n42 = CFNumber.from(42)

        val d = CFMutableDictionary.new<CFString, CFType>()
        val booCf = boo.asCftype()
        val truCf = tru.asCftype()
        val n42Cf = n42.asCftype()
        d.add(bar, booCf)
        d.add(baz, truCf)
        d.add(foo, n42Cf)
        assertEquals(3, d.len())

        val (v1, v2) = d.getKeysAndValues()
        assertEquals(
            setOf(bar.asCftypeRef().asVoidPtr(), baz.asCftypeRef().asVoidPtr(), foo.asCftypeRef().asVoidPtr()),
            v1.toSet(),
        )
        assertEquals(
            setOf(boo.asCftypeRef().asVoidPtr(), tru.asCftypeRef().asVoidPtr(), n42.asCftypeRef().asVoidPtr()),
            v2.toSet(),
        )

        d.remove(baz)
        assertEquals(2, d.len())

        val (v3, v4) = d.getKeysAndValues()
        assertEquals(setOf(bar.asCftypeRef().asVoidPtr(), foo.asCftypeRef().asVoidPtr()), v3.toSet())
        assertEquals(setOf(boo.asCftypeRef().asVoidPtr(), n42.asCftypeRef().asVoidPtr()), v4.toSet())

        d.removeAll()
        assertEquals(0, d.len())

        d.drop()
        listOf(booCf, truCf, n42Cf).forEach { it.drop() }
        listOf(bar, baz, boo, foo).forEach { it.drop() }
        tru.drop()
        n42.drop()
    }

    @Test
    fun dictFindAndContainsKey() {
        val helloKey = CFString.fromStaticString("hello")
        val trueVal = CFBoolean.trueValue()
        val dict = CFDictionary.fromCFTypePairs(listOf(CFDictionaryEntry(helloKey, trueVal)))
        helloKey.drop()
        trueVal.drop()

        val key = CFString.fromStaticString("hello")
        val invalidKey = CFString.fromStaticString("foobar")

        assertTrue(dict.containsKey(key))
        assertFalse(dict.containsKey(invalidKey))

        val value = dict.find(key)!!.value.clone()
        assertEquals(CFBoolean.trueValue(), value)
        assertNull(dict.find(invalidKey))

        value.drop()
        key.drop()
        invalidKey.drop()
        dict.drop()
    }

    @Test
    fun convertImmutableToMutableDict() {
        val foo = CFString.fromStaticString("Foo")
        val trueVal = CFBoolean.trueValue()
        val dict: CFDictionary<CFString, CFBoolean> =
            CFDictionary.fromCFTypePairs(listOf(CFDictionaryEntry(foo, trueVal)))
        foo.drop()
        trueVal.drop()

        val mutDict = CFMutableDictionary.from(dict)
        assertEquals(1L, dict.retainCount())
        assertEquals(1L, mutDict.retainCount())

        assertEquals(1, mutDict.len())
        val lookupFoo = CFString.fromStaticString("Foo")
        assertEquals(CFBoolean.trueValue(), mutDict.get(lookupFoo).value)
        lookupFoo.drop()

        val bar = CFString.fromStaticString("Bar")
        val falseVal = CFBoolean.falseValue()
        mutDict.add(bar, falseVal)
        bar.drop()
        falseVal.drop()

        assertEquals(1, dict.len())
        assertEquals(2, mutDict.len())

        mutDict.drop()
        dict.drop()
    }

    @Test
    fun mutableDictionaryAsImmutable() {
        val mutDict: CFMutableDictionary<CFString, CFBoolean> = CFMutableDictionary.new()
        val bar = CFString.fromStaticString("Bar")
        val falseVal = CFBoolean.falseValue()
        mutDict.add(bar, falseVal)
        bar.drop()
        falseVal.drop()
        assertEquals(1L, mutDict.retainCount())

        val dict = mutDict.toImmutable()
        assertEquals(2L, mutDict.retainCount())
        assertEquals(2L, dict.retainCount())
        val lookupBar = CFString.fromStaticString("Bar")
        assertEquals(CFBoolean.falseValue(), dict.get(lookupBar).value)
        lookupBar.drop()

        dict.drop()
        assertEquals(1L, mutDict.retainCount())
        mutDict.drop()
    }
}
