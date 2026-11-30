// port-lint: tests src/array.rs
package io.github.kotlinmania.corefoundation.array

import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.downcast
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ArrayInlineTests {
    @Test
    fun toUntypedCorrectRetainCount() {
        val elem = CFNumber.from(4).intoCftype()
        val array = CFArray.fromCftypes(listOf(elem))
        elem.drop()
        assertEquals(1L, array.retainCount())

        val untypedArray = array.toUntyped()
        assertEquals(2L, array.retainCount())
        assertEquals(2L, untypedArray.retainCount())

        array.drop()
        assertEquals(1L, untypedArray.retainCount())
        untypedArray.drop()
    }

    @Test
    fun intoUntyped() {
        val elem = CFNumber.from(4).intoCftype()
        val array = CFArray.fromCftypes(listOf(elem))
        elem.drop()
        val array2 = array.toUntyped()
        assertEquals(2L, array.retainCount())

        val untypedArray = array.intoUntyped()
        assertEquals(2L, untypedArray.retainCount())

        array2.drop()
        assertEquals(1L, untypedArray.retainCount())
        untypedArray.drop()
    }

    @Test
    fun borrow() {
        val string = CFString.fromStaticString("alongerstring")
        assertEquals(1L, string.retainCount())
        val arr: CFArray<CFString> = CFArray.fromCftypes(listOf(string))
        string.drop()

        val p = arr.get(0)!!
        assertEquals(1L, p.value.retainCount())

        val x = arr.get(0)!!.value.clone()
        assertEquals(2L, x.retainCount())
        assertEquals("alongerstring", x.toString())

        arr.drop()
        assertEquals(1L, x.retainCount())
        x.drop()
    }

    @Test
    fun iterUntypedArray() {
        val cfString = CFString.fromStaticString("alongerstring")
        val cloned = cfString.clone()
        val array = CFArray.fromCftypes(listOf(cloned)).intoUntyped()
        cloned.drop()

        val cfStrings =
            array
                .iter()
                .asSequence()
                .map { ptr ->
                    CFString.wrapUnderGetRule(CFStringRef.fromVoidPtr(ptr.value))
                }.toList()
        val strings = cfStrings.map { it.toString() }
        assertEquals(3L, cfString.retainCount())
        assertEquals(listOf("alongerstring"), strings)

        cfStrings.forEach { it.drop() }
        array.drop()
        cfString.drop()
    }

    @Test
    fun shouldBoxAndUnbox() {
        val n0 = CFNumber.from(0)
        val n1 = CFNumber.from(1)
        val n2 = CFNumber.from(2)
        val n3 = CFNumber.from(3)
        val n4 = CFNumber.from(4)
        val n5 = CFNumber.from(5)

        val items = listOf(n0.asCftype(), n1.asCftype(), n2.asCftype(), n3.asCftype(), n4.asCftype(), n5.asCftype())
        val arr: CFArray<CFType> = CFArray.fromCftypes(items)
        items.forEach { it.drop() }

        assertEquals(
            listOf(
                n0.asCftypeRef().asVoidPtr(),
                n1.asCftypeRef().asVoidPtr(),
                n2.asCftypeRef().asVoidPtr(),
                n3.asCftypeRef().asVoidPtr(),
                n4.asCftypeRef().asVoidPtr(),
                n5.asCftypeRef().asVoidPtr(),
            ),
            arr.getAllValues(),
        )

        var sum = 0L
        val iter = arr.iter()
        assertEquals(6, iter.len())
        assertNotNull(iter.nextOrNull())
        assertEquals(5, iter.len())

        while (iter.hasNext()) {
            val elem = iter.next()
            val number = elem.value.downcast<CFNumber>()!!
            sum += number.toI64()!!
            number.drop()
        }
        assertEquals(15L, sum)

        for (elem in arr.iter()) {
            val number = elem.value.downcast<CFNumber>()!!
            sum += number.toI64()!!
            number.drop()
        }
        assertEquals(30L, sum)

        arr.drop()
        listOf(n0, n1, n2, n3, n4, n5).forEach { it.drop() }
    }
}
