// port-lint: tests array.rs
package io.github.kotlinmania.corefoundation.array

import io.github.kotlinmania.corefoundation.CFStringRef
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// Heterogeneous immutable arrays.

public class ArrayInlineTests {
    @kotlin.test.Test
    public fun toUntypedCorrectRetainCount() {
        val array = CFArray.fromCftypes(listOf(CFNumber.from(4).asCftype()))
        check(array.retainCount() == 1)
        val untypedArray = array.toUntyped()
        check(array.retainCount() == 2)
        check(untypedArray.retainCount() == 2)
        (array).let { }
        check(untypedArray.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun intoUntyped() {
        val array = CFArray.fromCftypes(listOf(CFNumber.from(4).asCftype()))
        val array2 = array.toUntyped()
        check(array.retainCount() == 2)
        val untypedArray = array.intoUntyped()
        check(untypedArray.retainCount() == 2)
        (array2).let { }
        check(untypedArray.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun borrow() {
        val string = CFString.fromStaticString("alongerstring")
        check(string.retainCount() == 1)
        val x: Any?
        run {
            val arr: CFArray<CFString> = CFArray.fromCftypes(listOf(string))
            run {
                val p = arr.get(0)!!
                check(p.retainCount() == 1)
            }
            run {
                x = arr.get(0)!!.clone()
                check(x.retainCount() == 2)
                check(x.toString() == "alongerstring")
            }
        }
        check(x.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun iterUntypedArray() {
        val cfString = CFString.fromStaticString("alongerstring")
        val array: CFArray = CFArray.fromCftypes(listOf(cfString.clone())).intoUntyped()
        val cfStrings = array.iter().map({ ptr -> CFString.wrapUnderGetRule(CFStringRef.fromVoidPtr(ptr)) }).collect<Vec>()
        val strings = cfStrings.iter().map({ s -> s.toString() }).collect<Vec>()
        check(cfString.retainCount() == 3)
        check(strings == listOf("alongerstring"))
    }

    @kotlin.test.Test
    public fun shouldBoxAndUnbox() {
        val n0 = CFNumber.from(0)
        val n1 = CFNumber.from(1)
        val n2 = CFNumber.from(2)
        val n3 = CFNumber.from(3)
        val n4 = CFNumber.from(4)
        val n5 = CFNumber.from(5)
        val arr = CFArray.fromCftypes(listOf(n0.asCftype(), n1.asCftype(), n2.asCftype(), n3.asCftype(), n4.asCftype(), n5.asCftype()))
        check(arr.getAllValues() == listOf(n0.asCftypeRef(), n1.asCftypeRef(), n2.asCftypeRef(), n3.asCftypeRef(), n4.asCftypeRef(), n5.asCftypeRef()))
        var sum = 0
        val iter = arr.iter()
        check(iter.len() == 6)
        check(iter.next() != null)
        check(iter.len() == 5)
        for (elem in iter) {
            val number: CFNumber = elem.downcast<CFNumber>().unwrap()
            sum += number.toI64().unwrap()
        }
        check(sum == 15)
        for (elem1 in arr.iter()) {
            val number1: CFNumber = elem1.downcast<CFNumber>().unwrap()
            sum += number1.toI64().unwrap()
        }
        check(sum == 30)
    }
}
