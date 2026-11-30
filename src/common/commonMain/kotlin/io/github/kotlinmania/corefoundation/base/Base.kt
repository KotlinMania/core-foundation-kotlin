// port-lint: source src/base.rs
package io.github.kotlinmania.corefoundation.base

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.retainAsCFType
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.corefoundationsys.base.CFComparisonResult
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public typealias CFIndex = Long
public typealias CFTypeID = ULong
public typealias CFOptionFlags = ULong
public typealias CFHashCode = ULong
public typealias BooleanFlag = UByte

public typealias SysCFComparisonResult = CFComparisonResult
public typealias SysCFRange = CFRange

public val kCFNotFound: CFIndex =
    io.github.kotlinmania.corefoundationsys.base.kCFNotFound
        .toLong()

public fun CFComparisonResult.toOrdering(): Ordering =
    when (this) {
        CFComparisonResult.LessThan -> Ordering.Less
        CFComparisonResult.EqualTo -> Ordering.Equal
        CFComparisonResult.GreaterThan -> Ordering.Greater
    }

internal fun cfComparisonFromRaw(raw: Long): Ordering =
    when {
        raw < 0L -> Ordering.Less
        raw > 0L -> Ordering.Greater
        else -> Ordering.Equal
    }

/**
 * Common interface implemented by all typed Core Foundation raw pointer handles (`CFTypeRef`,
 * `CFStringRef`, `CFArrayRef`, etc.).
 */
public interface TCFTypeRef {
    public val rawPtr: Long

    public fun asVoidPtr(): ConstPtr = ConstPtr(rawPtr)

    public fun isNull(): Boolean = rawPtr == 0L
}

public class CFTypeRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFTypeRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFTypeRef = CFTypeRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFTypeRef = CFTypeRef(ptr.rawAddress)
    }
}

public class CFAllocatorRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFAllocatorRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFAllocatorRef = CFAllocatorRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFAllocatorRef = CFAllocatorRef(ptr.rawAddress)
    }
}

public class CFNullRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFNullRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFNullRef = CFNullRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFNullRef = CFNullRef(ptr.rawAddress)
    }
}

public val kCFAllocatorDefault: CFAllocatorRef
    get() = CFAllocatorRef(CfNative.cfAllocatorDefaultPtr())

public val kCFAllocatorSystemDefault: CFAllocatorRef
    get() = CFAllocatorRef(CfNative.cfAllocatorSystemDefaultPtr())

public val kCFAllocatorMalloc: CFAllocatorRef
    get() = CFAllocatorRef(CfNative.cfAllocatorMallocPtr())

public val kCFAllocatorMallocZone: CFAllocatorRef
    get() = CFAllocatorRef(CfNative.cfAllocatorMallocZonePtr())

public val kCFAllocatorNull: CFAllocatorRef
    get() = CFAllocatorRef(CfNative.cfAllocatorNullPtr())

public val kCFAllocatorUseContext: CFAllocatorRef
    get() = CFAllocatorRef(CfNative.cfAllocatorUseContextPtr())

public val kCFNull: CFNullRef
    get() = CFNullRef(CfNative.cfNullPtr())

public fun CFRetain(cf: CFTypeRef): CFTypeRef = CFTypeRef(CfNative.cfRetain(cf.rawPtr))

public fun CFRelease(cf: CFTypeRef) {
    CfNative.cfRelease(cf.rawPtr)
}

public fun CFGetTypeID(cf: CFTypeRef): CFTypeID = CfNative.cfGetTypeID(cf.rawPtr)

public fun CFGetRetainCount(cf: CFTypeRef): CFIndex = CfNative.cfGetRetainCount(cf.rawPtr)

public fun CFEqual(cf1: CFTypeRef, cf2: CFTypeRef): Int =
    if (CfNative.cfEqual(cf1.rawPtr, cf2.rawPtr)) 1 else 0

public fun CFEqual(cf1: CFTypeRef, cf2: ConstPtr): Int =
    if (CfNative.cfEqual(cf1.rawPtr, cf2.rawAddress)) 1 else 0

public fun CFHash(cf: CFTypeRef): CFHashCode = CfNative.cfHash(cf.rawPtr)

public fun CFShow(cf: CFTypeRef) {
    CfNative.cfShow(cf.rawPtr)
}

public fun CFCopyDescription(cf: CFTypeRef): io.github.kotlinmania.corefoundation.string.CFStringRef =
    io.github.kotlinmania.corefoundation.string
        .CFStringRef(CfNative.cfCopyDescription(cf.rawPtr))

public fun CFNullGetTypeID(): CFTypeID = CfNative.cfNullGetTypeID()

public fun CFAllocatorGetTypeID(): CFTypeID = CfNative.cfAllocatorGetTypeID()

public interface CFIndexConvertible {
    /**
     * Always use this method to construct a `CFIndex` value. It performs bounds checking to
     * ensure the value is in range.
     */
    public fun toCfindex(): CFIndex

    public fun toCFIndex(): CFIndex = toCfindex()
}

public fun Int.toCfindex(): CFIndex {
    require(this >= 0 || this >= Int.MIN_VALUE) { "value out of range" }
    return this.toLong()
}

public fun Int.toCFIndex(): CFIndex = this.toLong()

public fun Long.toCfindex(): CFIndex = this

public fun Long.toCFIndex(): CFIndex = this

public fun ULong.toCfindex(): CFIndex {
    check(this <= Long.MAX_VALUE.toULong()) { "value out of range" }
    return this.toLong()
}

public fun ULong.toCFIndex(): CFIndex = toCfindex()

/**
 * All Core Foundation wrapper types implement this interface. `Ref` is the associated typed
 * Core Foundation reference (`CFTypeRef`, `CFArrayRef`, etc.).
 */
public interface TCFType<Ref : TCFTypeRef> : ToVoid<Any> {
    public fun asConcreteTypeRef(): Ref

    public fun asCftypeRef(): CFTypeRef

    public fun asCFTypeRef(): CFTypeRef = asCftypeRef()

    public fun asCftype(): CFType = retainAsCFType(asCftypeRef().rawPtr)

    public fun asCFType(): CFType = asCftype()

    public fun intoCftype(): CFType

    public fun intoCFType(): CFType = intoCftype()

    public fun retainCount(): CFIndex = CfNative.cfGetRetainCount(asCftypeRef().rawPtr)

    public fun typeOf(): CFTypeID = CfNative.cfGetTypeID(asCftypeRef().rawPtr)

    public fun show() {
        CfNative.cfShow(asCftypeRef().rawPtr)
    }

    public fun <Other : Any, OtherRef : TCFTypeRef> instanceOf(otherClass: TCFTypeClass<Other, OtherRef>): Boolean =
        typeOf() == otherClass.typeId()

    public override fun toVoid(): ConstPtr = asConcreteTypeRef().asVoidPtr()
}

public inline fun <reified Other : Any> TCFType<*>.instanceOf(): Boolean {
    val entry =
        checkNotNull(CFTypeRegistry.entryFor(Other::class)) {
            "Unregistered TCFType class: ${Other::class}"
        }
    return typeOf() == entry.typeId()
}

/**
 * Superclass wrapper of all Core Foundation objects.
 */
public class CFType internal constructor(
    private val ref: CFTypeRef,
    owned: Boolean = true,
) : ConcreteCFType<CFTypeRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFTypeRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFTypeRef = ref

    public override fun asCftypeRef(): CFTypeRef = ref

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFType = wrapUnderGetRule(ref)

    public fun eq(other: CFType): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    public fun <T : Any, T2Ref : TCFTypeRef> downcast(target: ConcreteCFTypeClass<T, T2Ref>): T? =
        if (instanceOf(target)) {
            target.wrapUnderGetRule(target.refFromVoidPtr(ref.asVoidPtr()))
        } else {
            null
        }

    public fun <T : Any, T2Ref : TCFTypeRef> downcastInto(target: ConcreteCFTypeClass<T, T2Ref>): T? =
        if (instanceOf(target)) {
            val converted = target.refFromVoidPtr(ref.asVoidPtr())
            owner.disarm()
            target.wrapUnderCreateRule(converted)
        } else {
            drop()
            null
        }

    public fun downcastByEntry(entry: io.github.kotlinmania.corefoundation.CFTypeRegistryEntry): Any? =
        if (typeOf() == entry.typeId()) {
            entry.wrapGet(ref.asVoidPtr())
        } else {
            null
        }

    public fun downcastIntoByEntry(entry: io.github.kotlinmania.corefoundation.CFTypeRegistryEntry): Any? =
        if (typeOf() == entry.typeId()) {
            val ptr = ref.asVoidPtr()
            owner.disarm()
            entry.wrapCreate(ptr)
        } else {
            drop()
            null
        }

    override fun equals(other: Any?): Boolean =
        other is CFType && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFType, CFTypeRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFType::class,
                this,
            ) { ptr -> CFType(CFTypeRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = 0uL

        public override fun refFromVoidPtr(ptr: ConstPtr): CFTypeRef = CFTypeRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFTypeRef): CFType {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFType(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFTypeRef): CFType {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFType(CFTypeRef(retained), owned = true)
        }

        internal fun borrowFromVoid(ptr: ConstPtr): CFType = CFType(CFTypeRef(ptr.rawAddress), owned = false)
    }
}

public inline fun <reified T : Any> CFType.downcast(): T? {
    val entry =
        checkNotNull(CFTypeRegistry.concreteEntryFor(T::class)) {
            "Type ${T::class} is not a ConcreteCFType"
        }
    val raw = downcastByEntry(entry) ?: return null
    return raw as T
}

public inline fun <reified T : Any> CFType.downcastInto(): T? {
    val entry =
        checkNotNull(CFTypeRegistry.concreteEntryFor(T::class)) {
            "Type ${T::class} is not a ConcreteCFType"
        }
    val raw = downcastIntoByEntry(entry) ?: return null
    return raw as T
}

public fun interface CFAllocatorDeallocateCallBack {
    public fun invoke(ptr: MutPtr, info: MutPtr)
}

public class CFAllocatorContextSpec(
    public val version: CFIndex = 0L,
    public val info: MutPtr = MutPtr(0L),
    public val deallocate: CFAllocatorDeallocateCallBack? = null,
)

public class CFAllocator internal constructor(
    private val ref: CFAllocatorRef,
    owned: Boolean = true,
) : ConcreteCFType<CFAllocatorRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFAllocatorRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFAllocator = wrapUnderGetRule(ref)

    public fun eq(other: CFAllocator): Boolean = asCftype().eq(other.asCftype())

    override fun equals(other: Any?): Boolean =
        other is CFAllocator && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFAllocator, CFAllocatorRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFAllocator::class,
                this,
            ) { ptr -> CFAllocator(CFAllocatorRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfAllocatorGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFAllocatorRef = CFAllocatorRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFAllocatorRef): CFAllocator {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFAllocator(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFAllocatorRef): CFAllocator {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFAllocator(CFAllocatorRef(retained), owned = true)
        }

        public fun new(context: CFAllocatorContextSpec): CFAllocator {
            val cb = context.deallocate
            val raw =
                CfNative.cfAllocatorCreateDeallocator(
                    context.info.rawAddress,
                    if (cb != null) {
                        { ptr, info -> cb.invoke(MutPtr(ptr), MutPtr(info)) }
                    } else {
                        null
                    },
                )
            return wrapUnderCreateRule(CFAllocatorRef(raw))
        }
    }
}

/**
 * Borrowed element reference inside a Core Foundation container (`CFArray`, `CFDictionary`).
 */
public class ItemRef<T>(
    public val value: T,
) {
    public fun deref(): T = value

    override fun equals(other: Any?): Boolean =
        when (other) {
            is ItemRef<*> -> value == other.value
            else -> false
        }

    override fun hashCode(): Int = value?.hashCode() ?: 0

    override fun toString(): String = value.toString()
}

/**
 * Mutable element reference inside a Core Foundation container.
 */
public class ItemMutRef<T>(
    public var value: T,
) {
    public fun deref(): T = value

    override fun equals(other: Any?): Boolean =
        when (other) {
            is ItemMutRef<*> -> value == other.value
            else -> false
        }

    override fun hashCode(): Int = value?.hashCode() ?: 0

    override fun toString(): String = value.toString()
}

public interface FromVoid<T> {
    public fun fromVoid(x: ConstPtr): ItemRef<T>
}

public interface FromMutVoid<T> {
    public fun fromMutVoid(x: MutPtr): ItemMutRef<T>
}

public interface ToVoid<out T> {
    public fun toVoid(): ConstPtr
}

public fun ConstPtr.toVoid(): ConstPtr = this

public fun TCFTypeRef.toVoid(): ConstPtr = asVoidPtr()
