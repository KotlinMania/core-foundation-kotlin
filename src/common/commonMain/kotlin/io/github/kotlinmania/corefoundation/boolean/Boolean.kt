// port-lint: source boolean.rs
package io.github.kotlinmania.corefoundation.boolean

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.number.CFBooleanGetTypeID
import io.github.kotlinmania.corefoundationsys.number.CFBooleanRef
import io.github.kotlinmania.corefoundationsys.number.kCFBooleanFalse
import io.github.kotlinmania.corefoundationsys.number.kCFBooleanTrue
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull

// A Boolean type.

public typealias Ref = CFBooleanRef

/**
 * A Boolean type.
 *
 * Note(pcwalton): Should be a newtype struct, but that fails due to a Rust compiler bug.
 */
public open class CFBoolean(
    public var value: CFBooleanRef,
) : TCFType<CFBoolean, CFBooleanRef>, ToVoid<CFBoolean>, ConcreteCFType<CFBoolean, Any>, AutoCloseable {
    public var field0: CFBooleanRef
        get() = value
        set(v) {
            value = v
        }

    override fun close() {
        this.drop()
    }

    public open fun drop() {
        CFRelease(this.asCftypeRef())
    }

    public override fun asConcreteTypeRef(): CFBooleanRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFBoolean = CFBoolean.wrapUnderGetRule(this.value)

    public open fun eq(other: CFBoolean): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFBoolean(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public companion object {
        public fun wrapUnderGetRule(reference: CFBooleanRef): CFBoolean {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFBooleanRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFBooleanRef): CFBoolean {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFBoolean(reference)
        }

        public fun typeId(): CFTypeID = CFBooleanGetTypeID()

        public fun trueValue(): CFBoolean = TCFType.wrapUnderGetRule(kCFBooleanTrue)

        public fun falseValue(): CFBoolean = TCFType.wrapUnderGetRule(kCFBooleanFalse)

        public fun from(value: Boolean): CFBoolean =
            if (value) {
                CFBoolean.trueValue()
            } else {
                CFBoolean.falseValue()
            }
    }
}

public fun CFBooleanRef.toVoid(): ConstPtr = this.asVoidPtr()

public fun Boolean.Companion.from(value: CFBoolean): Boolean = value.value == kCFBooleanTrue
