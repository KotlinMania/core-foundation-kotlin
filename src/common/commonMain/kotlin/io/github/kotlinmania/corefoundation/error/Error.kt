// port-lint: source error.rs
package io.github.kotlinmania.corefoundation.error

import io.github.kotlinmania.corefoundation.CFIndex
import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull

// Core Foundation errors.

public typealias Ref = CFErrorRef

/**
 * An error value.
 */
public open class CFError(
    public var value: CFErrorRef,
) : TCFType<CFError, CFErrorRef>, ToVoid<CFError>, ConcreteCFType<CFError, Any>, Error, AutoCloseable {
    public var field0: CFErrorRef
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

    public override fun asConcreteTypeRef(): CFErrorRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFError = CFError.wrapUnderGetRule(this.value)

    public open fun eq(other: CFError): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFError(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(fmt: StringBuilder) {
        DebugStruct(fmt, "CFError").field("domain", this.domain()).field("code", this.code()).field("description", this.description()).finish()
    }

    public open fun fmtDisplay(fmt: StringBuilder) {
        fmt.append("${this.description()}")
    }

    public override fun description(): String = "a Core Foundation error"

    /**
     * Returns a string identifying the domain with which this error is
     * associated.
     */
    public open fun domain(): CFString =
        run {
            val s = CFErrorGetDomain(this.value)
            CFString.wrapUnderGetRule(s)
        }

    /**
     * Returns the code identifying this type of error.
     */
    public open fun code(): CFIndex = CFErrorGetCode(this.value)

    public companion object {
        public fun wrapUnderGetRule(reference: CFErrorRef): CFError {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFErrorRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFErrorRef): CFError {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFError(reference)
        }

        public fun typeId(): CFTypeID = CFErrorGetTypeID()
    }
}

public fun CFErrorRef.toVoid(): ConstPtr = this.asVoidPtr()
