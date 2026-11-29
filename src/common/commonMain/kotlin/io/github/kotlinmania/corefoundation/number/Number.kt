// port-lint: source number.rs
package io.github.kotlinmania.corefoundation.number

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
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.result.Result

// Immutable numbers.

public typealias Ref = CFNumberRef

/**
 * An immutable numeric value.
 */
public open class CFNumber(
    public var value: CFNumberRef,
) : TCFType<CFNumber, CFNumberRef>, ToVoid<CFNumber>, ConcreteCFType<CFNumber, Any>, AutoCloseable {
    public var field0: CFNumberRef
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

    public override fun asConcreteTypeRef(): CFNumberRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFNumber = CFNumber.wrapUnderGetRule(this.value)

    public open fun eq(other: CFNumber): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFNumber(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun partialCmp(other: CFNumber): Ordering? = CFNumberCompare(this.asConcreteTypeRef(), other.asConcreteTypeRef(), MutPtr(0L)).into()

    public open fun cmp(other: CFNumber): Ordering = this.partialCmp(other)!!

    public open fun toI32(): Int? =
        run {
            val localStorageL30C12 = AddressableLocal(0, PrimitiveLayouts.I32)
            val value by localStorageL30C12
            val ok = CFNumberGetValue(this.value, kCFNumberSInt32Type, (MutPtr(localStorageL30C12.asMutPtr().rawAddress)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
            if (ok) {
                value
            } else {
                null
            }
        }

    public open fun toI64(): Long? =
        run {
            val localStorageL47C12 = AddressableLocal(0L, PrimitiveLayouts.I64)
            val value by localStorageL47C12
            val ok = CFNumberGetValue(this.value, kCFNumberSInt64Type, (MutPtr(localStorageL47C12.asMutPtr().rawAddress)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
            if (ok) {
                value
            } else {
                null
            }
        }

    public open fun toF32(): Float? =
        run {
            val localStorageL64C12 = AddressableLocal(0.0f, PrimitiveLayouts.F32)
            val value by localStorageL64C12
            val ok = CFNumberGetValue(this.value, kCFNumberFloat32Type, (MutPtr(localStorageL64C12.asMutPtr().rawAddress)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
            if (ok) {
                value
            } else {
                null
            }
        }

    public open fun toF64(): Double? =
        run {
            val localStorageL81C12 = AddressableLocal(0.0, PrimitiveLayouts.F64)
            val value by localStorageL81C12
            val ok = CFNumberGetValue(this.value, kCFNumberFloat64Type, (MutPtr(localStorageL81C12.asMutPtr().rawAddress)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
            if (ok) {
                value
            } else {
                null
            }
        }

    public companion object {
        public fun wrapUnderGetRule(reference: CFNumberRef): CFNumber {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFNumberRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFNumberRef): CFNumber {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFNumber(reference)
        }

        public fun typeId(): CFTypeID = CFNumberGetTypeID()

        public fun from(value: Int): CFNumber =
            run {
                val numberRef = CFNumberCreate(kCFAllocatorDefault, kCFNumberSInt32Type, (ConstPtr(value.toLong())).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
                TCFType.wrapUnderCreateRule(numberRef)
            }

        public fun from(value: Long): CFNumber =
            run {
                val numberRef = CFNumberCreate(kCFAllocatorDefault, kCFNumberSInt64Type, (ConstPtr(value.toLong())).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
                TCFType.wrapUnderCreateRule(numberRef)
            }

        public fun from(value: Float): CFNumber =
            run {
                val numberRef = CFNumberCreate(kCFAllocatorDefault, kCFNumberFloat32Type, (ConstPtr(value.toLong())).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
                TCFType.wrapUnderCreateRule(numberRef)
            }

        public fun from(value: Double): CFNumber =
            run {
                val numberRef = CFNumberCreate(kCFAllocatorDefault, kCFNumberFloat64Type, (ConstPtr(value.toLong())).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
                TCFType.wrapUnderCreateRule(numberRef)
            }
    }
}

public fun CFNumberRef.toVoid(): ConstPtr = this.asVoidPtr()
