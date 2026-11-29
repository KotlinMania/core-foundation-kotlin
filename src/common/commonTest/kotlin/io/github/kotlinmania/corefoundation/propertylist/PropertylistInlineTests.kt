// port-lint: tests propertylist.rs
package io.github.kotlinmania.corefoundation.propertylist

import io.github.kotlinmania.corefoundation.CFEqual
import io.github.kotlinmania.corefoundation.boolean.CFBoolean
import io.github.kotlinmania.corefoundation.dictionary.CFDictionary
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.rustlang.core.result.Result

// Core Foundation property lists

public class PropertylistInlineTests {
    @kotlin.test.Test
    public fun testPropertyListSerialization() {
        val bar = CFString.fromStaticString("Bar")
        val baz = CFString.fromStaticString("Baz")
        val boo = CFString.fromStaticString("Boo")
        val foo = CFString.fromStaticString("Foo")
        val tru = CFBoolean.trueValue()
        val n42 = CFNumber.from(1L shl 33)
        val dict1 = CFDictionary.fromCftypePairs(listOf(Pair(bar.asCftype(), boo.asCftype()), Pair(baz.asCftype(), tru.asCftype()), Pair(foo.asCftype(), n42.asCftype())))
        val data = createData(dict1.asCftypeRef(), kCfpropertyListXmlformatV10).unwrap()
        val (dict2, _) = createWithData(data, kCFPropertyListImmutable).unwrap()
        run {
            check(CFEqual(dict1.asCftypeRef(), dict2) == 1)
        }
    }

    @kotlin.test.Test
    public fun toPropertylistRetainCount() {
        val string = CFString.fromStaticString("alongerstring")
        check(string.retainCount() == 1)
        val propertylist = string.toCfpropertyList()
        check(string.retainCount() == 2)
        check(propertylist.retainCount() == 2)
        (string).let { }
        check(propertylist.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun downcastString() {
        val propertylist = CFString.fromStaticString("Bar").toCfpropertyList()
        check(propertylist.downcast<CFString>().unwrap().toString() == "Bar")
        check(propertylist.downcast<CFBoolean>() == null)
    }

    @kotlin.test.Test
    public fun downcastBoolean() {
        val propertylist = CFBoolean.trueValue().toCfpropertyList()
        check(propertylist.downcast<CFBoolean>() != null)
        check(propertylist.downcast<CFString>() == null)
    }

    @kotlin.test.Test
    public fun downcastIntoFail() {
        val string = CFString.fromStaticString("alongerstring")
        val propertylist = string.toCfpropertyList()
        check(string.retainCount() == 2)
        check(propertylist.downcastInto<CFBoolean>() == null)
        check(string.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun downcastInto() {
        val string = CFString.fromStaticString("alongerstring")
        val propertylist = string.toCfpropertyList()
        check(string.retainCount() == 2)
        val string2 = propertylist.downcastInto<CFString>().unwrap()
        check(string2.toString() == "alongerstring")
        check(string2.retainCount() == 2)
    }
}
