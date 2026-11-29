// port-lint: tests base.rs
package io.github.kotlinmania.corefoundation.base

import io.github.kotlinmania.corefoundation.boolean.CFBoolean
import io.github.kotlinmania.corefoundation.string.CFString

public class BaseInlineTests {
    @kotlin.test.Test
    public fun cftypeInstanceOf() {
        val string = CFString.fromStaticString("foo")
        val cftype = string.asCftype()
        check(cftype.instanceOf<CFString>())
        check(!cftype.instanceOf<CFBoolean>())
    }

    @kotlin.test.Test
    public fun asCftypeRetainCount() {
        val string = CFString.fromStaticString("alongerstring")
        check(string.retainCount() == 1)
        val cftype = string.asCftype()
        check(cftype.retainCount() == 2)
        (string).let { }
        check(cftype.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun intoCftypeRetainCount() {
        val string = CFString.fromStaticString("alongerstring")
        check(string.retainCount() == 1)
        val cftype = string.intoCftype()
        check(cftype.retainCount() == 1)
    }

    @kotlin.test.Test
    public fun asCftypeAndDowncast() {
        val string = CFString.fromStaticString("alongerstring")
        val cftype = string.asCftype()
        val string2 = cftype.downcast<CFString>().unwrap()
        check(string2.toString() == "alongerstring")
        check(string.retainCount() == 3)
        check(cftype.retainCount() == 3)
        check(string2.retainCount() == 3)
    }

    @kotlin.test.Test
    public fun intoCftypeAndDowncastInto() {
        val string = CFString.fromStaticString("alongerstring")
        val cftype = string.intoCftype()
        val string2 = cftype.downcastInto<CFString>().unwrap()
        check(string2.toString() == "alongerstring")
        check(string2.retainCount() == 1)
    }
}
