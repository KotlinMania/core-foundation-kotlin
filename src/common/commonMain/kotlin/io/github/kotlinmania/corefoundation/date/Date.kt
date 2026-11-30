// port-lint: source src/date.rs
package io.github.kotlinmania.corefoundation.date

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeOwner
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

public typealias CFAbsoluteTime = Double
public typealias CFTimeInterval = Double

public const val kCFAbsoluteTimeIntervalSince1970: CFTimeInterval =
    io.github.kotlinmania.corefoundationsys.date.kCFAbsoluteTimeIntervalSince1970
public const val kCFAbsoluteTimeIntervalSince1904: CFTimeInterval =
    io.github.kotlinmania.corefoundationsys.date.kCFAbsoluteTimeIntervalSince1904

public class CFDateRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFDateRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFDateRef = CFDateRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFDateRef = CFDateRef(ptr.rawAddress)
    }
}

public fun CFAbsoluteTimeGetCurrent(): CFAbsoluteTime = CfNative.cfAbsoluteTimeGetCurrent()

public fun CFDateGetTypeID(): CFTypeID = CfNative.cfDateGetTypeID()

/**
 * Core Foundation date wrapper.
 */
public class CFDate internal constructor(
    private val ref: CFDateRef,
    owned: Boolean = true,
) : ConcreteCFType<CFDateRef>,
    CFPropertyListSubClass<CFDateRef>,
    Comparable<CFDate> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFDateRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFDateRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): CFPropertyList = transferIntoCFPropertyList(owner)

    public fun clone(): CFDate = wrapUnderGetRule(ref)

    public fun absTime(): CFAbsoluteTime = CfNative.cfDateGetAbsoluteTime(ref.rawPtr)

    public fun partialCmp(other: CFDate): Ordering = cmp(other)

    public fun cmp(other: CFDate): Ordering =
        cfComparisonFromRaw(CfNative.cfDateCompare(ref.rawPtr, other.ref.rawPtr))

    public override fun compareTo(other: CFDate): Int =
        when (cmp(other)) {
            Ordering.Less -> -1
            Ordering.Equal -> 0
            Ordering.Greater -> 1
        }

    public fun eq(other: CFDate): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFDate && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : CFPropertyListClass<CFDate, CFDateRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFDate::class,
                this,
            ) { ptr -> CFDate(CFDateRef(ptr.rawAddress), owned = false) }
            CFPropertyListRegistry.register(CFDate::class, this)
        }

        public override fun typeId(): CFTypeID = CfNative.cfDateGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFDateRef = CFDateRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFDateRef): CFDate {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFDate(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFDateRef): CFDate {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFDate(CFDateRef(retained), owned = true)
        }

        public fun new(time: CFAbsoluteTime): CFDate =
            wrapUnderCreateRule(CFDateRef(CfNative.cfDateCreate(time)))

        public fun now(): CFDate = new(CfNative.cfAbsoluteTimeGetCurrent())
    }
}
