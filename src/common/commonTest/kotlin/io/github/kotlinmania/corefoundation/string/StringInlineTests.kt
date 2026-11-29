// port-lint: tests string.rs
package io.github.kotlinmania.corefoundation.string

// Immutable strings.

public class StringInlineTests {
    @kotlin.test.Test
    public fun strCmp() {
        val cfstr = CFString.new("hello")
        check("hello" == cfstr)
        check(cfstr == "hello")
        check(cfstr != "wrong")
        check("wrong" != cfstr)
        val hello = "hello"
        check(hello == cfstr)
        check(cfstr == hello)
    }

    @kotlin.test.Test
    public fun stringAndBack() {
        val original = "The quick brown fox jumped over the slow lazy dog."
        val cfstr = CFString.fromStaticString(original)
        val converted = cfstr.toString()
        check(converted == original)
    }
}
