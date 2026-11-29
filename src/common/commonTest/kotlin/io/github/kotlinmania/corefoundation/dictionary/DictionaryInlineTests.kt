// port-lint: tests dictionary.rs
package io.github.kotlinmania.corefoundation.dictionary

import io.github.kotlinmania.corefoundation.boolean.CFBoolean
import io.github.kotlinmania.corefoundation.number.CFNumber
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// Dictionaries of key-value pairs.

public class DictionaryInlineTests {
    @kotlin.test.Test
    public fun dictionary() {
        val bar = CFString.fromStaticString("Bar")
        val baz = CFString.fromStaticString("Baz")
        val boo = CFString.fromStaticString("Boo")
        val foo = CFString.fromStaticString("Foo")
        val tru = CFBoolean.trueValue()
        val n42 = CFNumber.from(42)
        val d = CFDictionary.fromCftypePairs(listOf(Pair(bar.asCftype(), boo.asCftype()), Pair(baz.asCftype(), tru.asCftype()), Pair(foo.asCftype(), n42.asCftype())))
        val (v1, v2) = d.getKeysAndValues()
        check(v1 == listOf(bar.asCftypeRef(), baz.asCftypeRef(), foo.asCftypeRef()))
        check(v2 == listOf(boo.asCftypeRef(), tru.asCftypeRef(), n42.asCftypeRef()))
    }

    @kotlin.test.Test
    public fun mutableDictionary() {
        val bar = CFString.fromStaticString("Bar")
        val baz = CFString.fromStaticString("Baz")
        val boo = CFString.fromStaticString("Boo")
        val foo = CFString.fromStaticString("Foo")
        val tru = CFBoolean.trueValue()
        val n42 = CFNumber.from(42)
        val d = CFMutableDictionary.new()
        d.add(bar, boo.asCftype())
        d.add(baz, tru.asCftype())
        d.add(foo, n42.asCftype())
        check(d.len() == 3)
        val (v1, v2) = d.getKeysAndValues()
        check(v1 == listOf(bar.asCftypeRef(), baz.asCftypeRef(), foo.asCftypeRef()))
        check(v2 == listOf(boo.asCftypeRef(), tru.asCftypeRef(), n42.asCftypeRef()))
        d.remove(baz)
        check(d.len() == 2)
        val (v11, v21) = d.getKeysAndValues()
        check(v11 == listOf(bar.asCftypeRef(), foo.asCftypeRef()))
        check(v21 == listOf(boo.asCftypeRef(), n42.asCftypeRef()))
        d.removeAll()
        check(d.len() == 0)
    }

    @kotlin.test.Test
    public fun dictFindAndContainsKey() {
        val dict = CFDictionary.fromCftypePairs(listOf(Pair(CFString.fromStaticString("hello"), CFBoolean.trueValue())))
        val key = CFString.fromStaticString("hello")
        val invalidKey = CFString.fromStaticString("foobar")
        check(dict.containsKey(key))
        check(!dict.containsKey(invalidKey))
        val value = (dict.indexOf(key).takeIf { it >= 0 })!!.clone()
        check(value == CFBoolean.trueValue())
        check(dict.indexOf(invalidKey).takeIf { it >= 0 } == null)
    }

    @kotlin.test.Test
    public fun convertImmutableToMutableDict() {
        val dict: CFDictionary<CFString, CFBoolean> = CFDictionary.fromCftypePairs(listOf(Pair(CFString.fromStaticString("Foo"), CFBoolean.trueValue())))
        val mutDict = CFMutableDictionary.from(dict)
        check(dict.retainCount() == 1)
        check(mutDict.retainCount() == 1)
        check(mutDict.len() == 1)
        check(mutDict.get(CFString.fromStaticString("Foo")) == CFBoolean.trueValue())
        mutDict.add(CFString.fromStaticString("Bar"), CFBoolean.falseValue())
        check(dict.len() == 1)
        check(mutDict.len() == 2)
    }

    @kotlin.test.Test
    public fun mutableDictionaryAsImmutable() {
        val mutDict: CFMutableDictionary<CFString, CFBoolean> = CFMutableDictionary.new()
        mutDict.add(CFString.fromStaticString("Bar"), CFBoolean.falseValue())
        check(mutDict.retainCount() == 1)
        val dict = mutDict.toImmutable()
        check(mutDict.retainCount() == 2)
        check(dict.retainCount() == 2)
        check(dict.get(CFString.fromStaticString("Bar")) == CFBoolean.falseValue())
        (dict).let { }
        check(mutDict.retainCount() == 1)
    }
}
