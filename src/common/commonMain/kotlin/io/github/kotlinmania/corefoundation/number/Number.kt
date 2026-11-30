// port-lint: source src/number.rs
package io.github.kotlinmania.corefoundation.number

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.base.cfComparisonFromRaw
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyList
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListClass
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListRegistry
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListSubClass
import io.github.kotlinmania.corefoundation.propertylist.transferIntoCFPropertyList
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public typealias CFNumberType = CFIndex

public const val kCFNumberSInt8Type: CFNumberType = 1L
public const val kCFNumberSInt16Type: CFNumberType = 2L
public const val kCFNumberSInt32Type: CFNumberType = 3L
public const val kCFNumberSInt64Type: CFNumberType = 4L
public const val kCFNumberFloat32Type: CFNumberType = 5L
public const val kCFNumberFloat64Type: CFNumberType = 6L
public const val kCFNumberCharType: CFNumberType = 7L
public const val kCFNumberShortType: CFNumberType = 8L
public const val kCFNumberIntType: CFNumberType = 9L
public const val kCFNumberLongType: CFNumberType = 10L
public const val kCFNumberLongLongType: CFNumberType = 11L
public const val kCFNumberFloatType: CFNumberType = 12L
public const val kCFNumberDoubleType: CFNumberType = 13L
public const val kCFNumberCFIndexType: CFNumberType = 14L
public const val kCFNumberNSIntegerType: CFNumberType = 15L
public const val kCFNumberCGFloatType: CFNumberType = 16L
public const val kCFNumberMaxType: CFNumberType = 16L

public class CFNumberRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFNumberRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFNumberRef = CFNumberRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFNumberRef = CFNumberRef(ptr.rawAddress)
    }
}

public fun CFNumberGetTypeID(): CFTypeID = CfNative.cfNumberGetTypeID()

/**
 * An immutable Core Foundation numeric value.
 */
public class CFNumber internal constructor(
    private val ref: CFNumberRef,
    owned: Boolean = true,
) : ConcreteCFType<CFNumberRef>,
    CFPropertyListSubClass<CFNumberRef>,
    Comparable<CFNumber> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFNumberRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFNumberRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): CFPropertyList = transferIntoCFPropertyList(owner)

    public fun clone(): CFNumber = wrapUnderGetRule(ref)

    public fun toI32(): Int? = CfNative.cfNumberGetI32(ref.rawPtr)

    public fun toI64(): Long? = CfNative.cfNumberGetI64(ref.rawPtr)

    public fun toF32(): Float? = CfNative.cfNumberGetF32(ref.rawPtr)

    public fun toF64(): Double? = CfNative.cfNumberGetF64(ref.rawPtr)

    public fun partialCmp(other: CFNumber): Ordering = cmp(other)

    public fun cmp(other: CFNumber): Ordering =
        cfComparisonFromRaw(CfNative.cfNumberCompare(ref.rawPtr, other.ref.rawPtr))

    public override fun compareTo(other: CFNumber): Int =
        when (cmp(other)) {
            Ordering.Less -> -1
            Ordering.Equal -> 0
            Ordering.Greater -> 1
        }

    public fun eq(other: CFNumber): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFNumber && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : CFPropertyListClass<CFNumber, CFNumberRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFNumber::class,
                this,
            ) { ptr -> CFNumber(CFNumberRef(ptr.rawAddress), owned = false) }
            CFPropertyListRegistry.register(CFNumber::class, this)
        }

        public override fun typeId(): CFTypeID = CfNative.cfNumberGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFNumberRef = CFNumberRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFNumberRef): CFNumber {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFNumber(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFNumberRef): CFNumber {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFNumber(CFNumberRef(retained), owned = true)
        }

        public fun from(value: Int): CFNumber =
            wrapUnderCreateRule(CFNumberRef(CfNative.cfNumberCreateI32(value)))

        public fun from(value: Long): CFNumber =
            wrapUnderCreateRule(CFNumberRef(CfNative.cfNumberCreateI64(value)))

        public fun from(value: Float): CFNumber =
            wrapUnderCreateRule(CFNumberRef(CfNative.cfNumberCreateF32(value)))

        public fun from(value: Double): CFNumber =
            wrapUnderCreateRule(CFNumberRef(CfNative.cfNumberCreateF64(value)))

        public fun fromI32(value: Int): CFNumber = from(value)

        public fun fromI64(value: Long): CFNumber = from(value)

        public fun fromF32(value: Float): CFNumber = from(value)

        public fun fromF64(value: Double): CFNumber = from(value)
    }
}
