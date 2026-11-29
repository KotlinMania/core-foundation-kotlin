// port-lint: source array.rs
package io.github.kotlinmania.corefoundation.array

import io.github.kotlinmania.corefoundation.CFRange
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.base.FromVoid
import io.github.kotlinmania.corefoundation.base.ItemRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.CFRelease
import io.github.kotlinmania.corefoundationsys.base.CFTypeRef
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.forget
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// Heterogeneous immutable arrays.

public typealias Ref = CFArrayRef

/**
 * A heterogeneous immutable array.
 */
public open class CFArray<T>(
    public var field0: CFArrayRef,
    public var field1: Unit,
) : TCFType<CFArray<T>, CFArrayRef>, ToVoid<CFArray<T>>, AutoCloseable {
    override fun close() {
        this.drop()
    }

    public open fun drop() {
        CFRelease(this.asCftypeRef())
    }

    public override fun asConcreteTypeRef(): CFArrayRef = this.field0

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFArray<T> = CFArray.wrapUnderGetRule(this.field0)

    public open fun eq(other: CFArray<T>): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFArrayT(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun toUntyped(): CFArray = CFArray.wrapUnderGetRule(this.field0)

    /**
     * Returns the same array, but with the type reset to void pointers.
     * Equal to `toUntyped`, but is faster since it does not increment the retain count.
     */
    public open fun intoUntyped(): CFArray {
        val reference = this.field0
        forget(this)
        return CFArray.wrapUnderCreateRule(reference)
    }

    /**
     * Iterates over the elements of this `CFArray`.
     *
     * Careful; the loop body must wrap the reference properly. Generally, when array elements are
     * Core Foundation objects (not always true), they need to be wrapped with
     * `TCFType.wrapUnderGetRule()`.
     */
    public open fun iter(): CFArrayIterator<T> = CFArrayIterator(array = this, index = 0, len = this.len())

    public open fun len(): CFIndex = CFArrayGetCount(this.field0)

    /**
     * Returns `true` if the array contains no elements.
     */
    public open fun isEmpty(): Boolean = this.len() == 0

    public open fun getUnchecked(index: CFIndex, fromVoidTFn: (ConstPtr) -> ItemRef<T>): ItemRef<T> = fromVoidTFn(CFArrayGetValueAtIndex(this.field0, index))

    public open fun get(index: CFIndex, fromVoidTFn: (ConstPtr) -> ItemRef<T>): ItemRef<T>? =
        if (index < this.len()) {
            fromVoidTFn(CFArrayGetValueAtIndex(this.field0, index))
        } else {
            null
        }

    public open fun getValues(range: CFRange): List<ConstPtr> {
        val vec = ArrayList<ConstPtr>(range.length.toInt())
        return run {
            CFArrayGetValues(this.field0, range, vec.asMutPtr())
            vec.setLen(range.length.toInt())
            vec
        }
    }

    public open fun getAllValues(): List<ConstPtr> = this.getValues(CFRange(location = 0, length = this.len()))

    public companion object {
        public fun <T> wrapUnderGetRule(reference: CFArrayRef): CFArray<T> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFArrayRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun <T> wrapUnderCreateRule(reference: CFArrayRef): CFArray<T> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFArray(reference, Unit)
        }

        public fun <T> typeId(): CFTypeID = CFArrayGetTypeID()

        /**
         * Creates a new `CFArray` with the given elements, which must implement `Copy`.
         */
        public fun <T> fromCopyable(elems: List<T>): CFArray<T> =
            run {
                val arrayRef = CFArrayCreate(kCFAllocatorDefault, (elems.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }, elems.size.toCfindex(), ConstPtr(0L))
                TCFType.wrapUnderCreateRule(arrayRef)
            }

        /**
         * Creates a new `CFArray` with the given elements, which must be `CFType` objects.
         */
        public fun <Ref, T> fromCftypes(elems: List<T>): CFArray<T> where T : TCFType<T, Ref> =
            run {
                val elems1: List<CFTypeRef> = elems.map({ elem -> elem.asCftypeRef() }).toMutableList()
                val arrayRef = CFArrayCreate(kCFAllocatorDefault, elems1.asPtr(), elems1.size.toCfindex(), kCFTypeArrayCallBacks)
                TCFType.wrapUnderCreateRule(arrayRef)
            }
    }
}

public open class CFArrayIterator<T>(
    public var array: CFArray<T>,
    public var index: CFIndex,
    public var len: CFIndex,
) {
    public companion object
}

public fun <T : FromVoid<T>> CFArrayIterator<T>.next(): ItemRef<T>? =
    if (this.index >= this.len) {
        null
    } else {
        val value = this.array.getUnchecked(this.index)
        this.index += 1
        value
    }

public fun <T : FromVoid<T>> CFArrayIterator<T>.len(): Int = (this.array.len() - this.index)

public fun <T> CFArrayRef.toVoid(): ConstPtr = this.asVoidPtr()

public fun <T : FromVoid<T>> CFArray<T>.intoIter(): CFArrayIterator<T> = this.iter()
