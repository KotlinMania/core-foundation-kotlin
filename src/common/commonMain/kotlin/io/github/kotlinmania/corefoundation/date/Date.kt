// port-lint: source date.rs
package io.github.kotlinmania.corefoundation.date

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.result.Result

// Core Foundation date objects.

public typealias Ref = CFDateRef

/**
 * A date.
 */
public open class CFDate(
    public var value: CFDateRef,
) : TCFType<CFDate, CFDateRef>, ToVoid<CFDate>, ConcreteCFType<CFDate, Any>, AutoCloseable {
    public var field0: CFDateRef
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

    public override fun asConcreteTypeRef(): CFDateRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFDate = CFDate.wrapUnderGetRule(this.value)

    public open fun eq(other: CFDate): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFDate(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun partialCmp(other: CFDate): Ordering? = CFDateCompare(this.asConcreteTypeRef(), other.asConcreteTypeRef(), MutPtr(0L)).into()

    public open fun cmp(other: CFDate): Ordering = this.partialCmp(other)!!

    public open fun absTime(): CFAbsoluteTime = CFDateGetAbsoluteTime(this.value)

    public companion object {
        public fun wrapUnderGetRule(reference: CFDateRef): CFDate {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFDateRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFDateRef): CFDate {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFDate(reference)
        }

        public fun typeId(): CFTypeID = CFDateGetTypeID()

        public fun new(time: CFAbsoluteTime): CFDate =
            run {
                val dateRef = CFDateCreate(kCFAllocatorDefault, time)
                TCFType.wrapUnderCreateRule(dateRef)
            }

        public fun now(): CFDate = CFDate.new(CFAbsoluteTimeGetCurrent())
    }
}

public fun CFDateRef.toVoid(): ConstPtr = this.asVoidPtr()
