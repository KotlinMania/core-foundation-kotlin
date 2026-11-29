// port-lint: source set.rs
package io.github.kotlinmania.corefoundation.set

import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.CFRelease
import io.github.kotlinmania.corefoundationsys.base.CFTypeRef
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// An immutable bag of elements.

public typealias Ref = CFSetRef

/**
 * An immutable bag of elements.
 */
public open class CFSet<T>(
    public var field0: CFSetRef,
    public var field1: Unit,
) : TCFType<CFSet<T>, CFSetRef>, ToVoid<CFSet<T>>, AutoCloseable {
    override fun close() {
        this.drop()
    }

    public open fun drop() {
        CFRelease(this.asCftypeRef())
    }

    public override fun asConcreteTypeRef(): CFSetRef = this.field0

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFSet<T> = CFSet.wrapUnderGetRule(this.field0)

    public open fun eq(other: CFSet<T>): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFSetT(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    /**
     * Get the number of elements in the `CFSet`.
     */
    public open fun len(): Int = CFSetGetCount(this.field0).toInt()

    /**
     * Returns `true` if the set contains no elements.
     */
    public open fun isEmpty(): Boolean = this.len() == 0

    public companion object {
        public fun <T> wrapUnderGetRule(reference: CFSetRef): CFSet<T> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFSetRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun <T> wrapUnderCreateRule(reference: CFSetRef): CFSet<T> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFSet(reference, Unit)
        }

        public fun <T> typeId(): CFTypeID = CFSetGetTypeID()
    }
}

public fun <T> CFSetRef.toVoid(): ConstPtr = this.asVoidPtr()

public fun CFSet<ConstPtr>.fmt(f: StringBuilder) {
    this.asCftype().fmt(f)
}

/**
 * Creates a new set from a list of `CFType` instances.
 */
public fun <Ref, T> CFSet.Companion.fromSlice(elems: List<T>): CFSet<T> where T : TCFType<T, Ref> =
    run {
        val elems1: List<CFTypeRef> = elems.map({ elem -> elem.asCftypeRef() }).toMutableList()
        val setRef = CFSetCreate(kCFAllocatorDefault, elems1.asPtr(), elems1.size.toCfindex(), kCFTypeSetCallBacks)
        TCFType.wrapUnderCreateRule(setRef)
    }
