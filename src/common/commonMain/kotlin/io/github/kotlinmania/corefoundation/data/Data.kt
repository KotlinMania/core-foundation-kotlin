// port-lint: source data.rs
package io.github.kotlinmania.corefoundation.data

import io.github.kotlinmania.corefoundation.CFAllocatorContext
import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.CFAllocator
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.mem.mutPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// Core Foundation byte buffers.

public typealias Ref = CFDataRef

/**
 * A byte buffer.
 */
public open class CFData(
    public var value: CFDataRef,
) : TCFType<CFData, CFDataRef>, ToVoid<CFData>, ConcreteCFType<CFData, Any>, AutoCloseable {
    public var field0: CFDataRef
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

    public override fun asConcreteTypeRef(): CFDataRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFData = CFData.wrapUnderGetRule(this.value)

    public open fun eq(other: CFData): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFData(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    /**
     * Returns a pointer to the underlying bytes in this data. Note that this byte buffer is
     * read-only.
     */
    public open fun bytes(): List<UByte> {
        return run {
            val ptr = CFDataGetBytePtr(this.value)
            // Rust slice must never have a NULL pointer
            if (ptr.isNull()) {
                return listOf()
            }
            linearSliceView(ptr, (this.len()).toInt(), PrimitiveLayouts.U8)
        }
    }

    /**
     * Returns the length of this byte buffer.
     */
    public open fun len(): CFIndex = CFDataGetLength(this.value)

    /**
     * Returns `true` if this byte buffer is empty.
     */
    public open fun isEmpty(): Boolean = this.len() == 0

    public open fun deref(): List<UByte> = this.bytes()

    public companion object {
        public fun wrapUnderGetRule(reference: CFDataRef): CFData {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFDataRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFDataRef): CFData {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFData(reference)
        }

        public fun typeId(): CFTypeID = CFDataGetTypeID()

        /**
         * Creates a [CFData] around a copy `buffer`
         */
        public fun fromBuffer(buffer: List<UByte>): CFData =
            run {
                val dataRef = CFDataCreate(kCFAllocatorDefault, buffer.asPtr(), buffer.size.toCfindex())
                TCFType.wrapUnderCreateRule(dataRef)
            }

        /**
         * Creates a [CFData] referencing `buffer` without creating a copy
         */
        public fun fromArc(buffer: List<UByte>): CFData =
            run {
                fun deallocate(arg0: MutPtr, info: MutPtr) {
                    run {
                        (Arc.fromRaw((MutPtr(info.rawAddress, info.rawMeta)).asConstPtr())).let { }
                    }
                }
                val ptr = constPtrFromRustCast(buffer.asPtr())
                val len = buffer.size.toCfindex()
                val info = mutPtrFromRustCast(Arc.intoRaw(buffer))
                // Use a separate allocator for each allocation because
                // we need `info` to do the deallocation vs. `ptr`
                val allocator = CFAllocator.new(CFAllocatorContext(info = info, version = 0, retain = null, reallocate = null, release = null, copyDescription = null, allocate = null, deallocate = deallocate<List<UByte>>, preferredSize = null))
                val dataRef = CFDataCreateWithBytesNoCopy(kCFAllocatorDefault, ptr, len, allocator.asCftypeRef())
                TCFType.wrapUnderCreateRule(dataRef)
            }
    }
}

public fun CFDataRef.toVoid(): ConstPtr = this.asVoidPtr()
