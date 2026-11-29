// port-lint: tests attributed_string.rs
package io.github.kotlinmania.corefoundation.attributedstring

public class AttributedStringInlineTests {
    @kotlin.test.Test
    public fun attributedStringTypeIdComparison() {
        // CFMutableAttributedString TypeID must be equal to CFAttributedString TypeID.
        // Compilation must not fail.
        check(CFAttributedString.typeId() == CFMutableAttributedString.typeId())
    }
}
