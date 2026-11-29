// port-lint: tests tests/use_macro_outside_crate.rs
package io.github.kotlinmania.corefoundation.usemacrooutsidecrate

import io.github.kotlinmania.rustlang.core.ffi.CVoid
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// sys equivalent stuff that must be declared
public open class CffooBar(
    public var value: CVoid,
) {
    public var field0: CVoid
        get() = value
        set(v) {
            value = v
        }

    public companion object
}

public typealias CFFooBarRef = ConstPtr

public expect fun cFFooBarGetTypeID(): CFTypeID

public expect fun fakeCompare(thisRef: CFFooBarRef, other: CFFooBarRef, context: MutPtr): CFComparisonResult
