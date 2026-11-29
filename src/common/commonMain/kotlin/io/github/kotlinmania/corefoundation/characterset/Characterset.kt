// port-lint: source characterset.rs
package io.github.kotlinmania.corefoundation.characterset

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull

// A set of Unicode compliant characters.

public typealias Ref = CFCharacterSetRef

/**
 * An immutable set of Unicode characters.
 */
public open class CFCharacterSet(
    public var value: CFCharacterSetRef,
) : TCFType<CFCharacterSet, CFCharacterSetRef>, ToVoid<CFCharacterSet>, ConcreteCFType<CFCharacterSet, Any>, AutoCloseable {
    public var field0: CFCharacterSetRef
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

    public override fun asConcreteTypeRef(): CFCharacterSetRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFCharacterSet = CFCharacterSet.wrapUnderGetRule(this.value)

    public open fun eq(other: CFCharacterSet): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFCharacterSet(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public companion object {
        public fun wrapUnderGetRule(reference: CFCharacterSetRef): CFCharacterSet {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFCharacterSetRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFCharacterSetRef): CFCharacterSet {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFCharacterSet(reference)
        }

        public fun typeId(): CFTypeID = CFCharacterSetGetTypeID()
    }
}

public fun CFCharacterSetRef.toVoid(): ConstPtr = this.asVoidPtr()
