// port-lint: tests src/attributed_string.rs
package io.github.kotlinmania.corefoundation.attributedstring

import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.CFRange
import kotlin.test.Test
import kotlin.test.assertEquals

class AttributedStringInlineTests {
    @Test
    fun attributedStringTypeIdComparison() {
        assertEquals(CFAttributedString.typeId(), CFMutableAttributedString.typeId())

        val baseStr = CFString.new("Hello")
        val attrStr = CFAttributedString.new(baseStr)
        assertEquals(5L, attrStr.charLen())
        assertEquals("Hello", attrStr.string().toString())

        val mutAttr = CFMutableAttributedString.new()
        mutAttr.replaceStr(baseStr, CFRange(0, 0))
        assertEquals(5L, mutAttr.charLen())
        val attrKey = CFString.new("customKey")
        val attrVal = CFString.new("customVal")
        mutAttr.setAttribute(CFRange(0, 5), attrKey.asConcreteTypeRef(), attrVal)
        assertEquals(5L, mutAttr.charLen())

        attrVal.drop()
        attrKey.drop()
        mutAttr.drop()
        attrStr.drop()
        baseStr.drop()
    }
}
