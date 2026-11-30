@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)

package io.github.kotlinmania.corefoundation

import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.base.toOrdering
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundationsys.base.CFComparisonResult
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.reflect.KClass

/**
 * Lifecycle holder managing Core Foundation reference ownership (`CFRelease` on [releaseNow] or GC)
 * and zero-cost ownership transfer (`intoCftype` / `intoUntyped` / `downcastInto`).
 */
public class TCFTypeOwner(
    public val rawPtr: Long,
    owned: Boolean = true,
) {
    private val released: AtomicBoolean = AtomicBoolean(!owned)
    private val cleanerRef: Any? = if (owned && rawPtr != 0L) CfNative.createCfCleaner(rawPtr, released) else null

    public fun disarm() {
        if (cleanerRef != null) {
            released.store(true)
        } else {
            released.store(true)
        }
    }

    public fun releaseNow() {
        if (released.compareAndSet(expectedValue = false, newValue = true) && rawPtr != 0L) {
            CfNative.cfRelease(rawPtr)
        }
    }
}

/**
 * Type-erased runtime entry allowing `reified` Kotlin calls (`downcast<CFString>()`,
 * `instanceOf<CFString>()`, `CFArray.fromCftypes(...)`) to construct concrete instances without
 * unchecked casts.
 */
public class CFTypeRegistryEntry(
    public val isConcrete: Boolean,
    private val typeIdFn: () -> CFTypeID,
    private val wrapCreateFn: (ConstPtr) -> Any,
    private val wrapGetFn: (ConstPtr) -> Any,
    private val borrowFn: ((ConstPtr) -> Any)?,
) {
    public fun typeId(): CFTypeID = typeIdFn()

    public fun wrapCreate(ptr: ConstPtr): Any = wrapCreateFn(ptr)

    public fun wrapGet(ptr: ConstPtr): Any = wrapGetFn(ptr)

    public fun borrow(ptr: ConstPtr): Any = borrowFn?.invoke(ptr) ?: wrapGetFn(ptr)
}

public object CFTypeRegistry {
    private val entries: MutableMap<KClass<*>, CFTypeRegistryEntry> = mutableMapOf()
    private var initialized: Boolean = false

    public fun <T : Any, Ref : TCFTypeRef> registerConcreteCFTypeClass(
        kClass: KClass<*>,
        descriptor: ConcreteCFTypeClass<T, Ref>,
        borrowFromVoid: ((ConstPtr) -> T)? = null,
    ) {
        entries[kClass] =
            CFTypeRegistryEntry(
                isConcrete = true,
                typeIdFn = { descriptor.typeId() },
                wrapCreateFn = { ptr -> descriptor.wrapUnderCreateRule(descriptor.refFromVoidPtr(ptr)) },
                wrapGetFn = { ptr -> descriptor.wrapUnderGetRule(descriptor.refFromVoidPtr(ptr)) },
                borrowFn = borrowFromVoid,
            )
    }

    public fun <T : Any, Ref : TCFTypeRef> registerTCFTypeClass(
        kClass: KClass<*>,
        descriptor: TCFTypeClass<T, Ref>,
        borrowFromVoid: ((ConstPtr) -> T)? = null,
    ) {
        entries[kClass] =
            CFTypeRegistryEntry(
                isConcrete = false,
                typeIdFn = { descriptor.typeId() },
                wrapCreateFn = { ptr -> descriptor.wrapUnderCreateRule(descriptor.refFromVoidPtr(ptr)) },
                wrapGetFn = { ptr -> descriptor.wrapUnderGetRule(descriptor.refFromVoidPtr(ptr)) },
                borrowFn = borrowFromVoid,
            )
    }

    public fun entryFor(kClass: KClass<*>): CFTypeRegistryEntry? {
        ensureBuiltinsRegistered()
        return entries[kClass]
    }

    public fun concreteEntryFor(kClass: KClass<*>): CFTypeRegistryEntry? {
        val entry = entryFor(kClass) ?: return null
        return if (entry.isConcrete) entry else null
    }

    private fun ensureBuiltinsRegistered() {
        if (initialized) return
        initialized = true
        io.github.kotlinmania.corefoundation.base.CFType
            .typeId()
        io.github.kotlinmania.corefoundation.base.CFAllocator
            .typeId()
        io.github.kotlinmania.corefoundation.string.CFString
            .typeId()
        io.github.kotlinmania.corefoundation.boolean.CFBoolean
            .typeId()
        io.github.kotlinmania.corefoundation.number.CFNumber
            .typeId()
        io.github.kotlinmania.corefoundation.data.CFData
            .typeId()
        io.github.kotlinmania.corefoundation.date.CFDate
            .typeId()
        io.github.kotlinmania.corefoundation.array.CFArray
            .typeId()
        io.github.kotlinmania.corefoundation.dictionary.CFDictionary
            .typeId()
        io.github.kotlinmania.corefoundation.dictionary.CFMutableDictionary
            .typeId()
        io.github.kotlinmania.corefoundation.set.CFSet
            .typeId()
        io.github.kotlinmania.corefoundation.characterset.CFCharacterSet
            .typeId()
        io.github.kotlinmania.corefoundation.attributedstring.CFAttributedString
            .typeId()
        io.github.kotlinmania.corefoundation.attributedstring.CFMutableAttributedString
            .typeId()
        io.github.kotlinmania.corefoundation.error.CFError
            .typeId()
        io.github.kotlinmania.corefoundation.url.CFURL
            .typeId()
        io.github.kotlinmania.corefoundation.bundle.CFBundle
            .typeId()
        io.github.kotlinmania.corefoundation.timezone.CFTimeZone
            .typeId()
        io.github.kotlinmania.corefoundation.uuid.CFUUID
            .typeId()
        io.github.kotlinmania.corefoundation.filedescriptor.CFFileDescriptor
            .typeId()
        io.github.kotlinmania.corefoundation.machport.CFMachPort
            .typeId()
        io.github.kotlinmania.corefoundation.runloop.CFRunLoop
            .typeId()
        io.github.kotlinmania.corefoundation.runloop.CFRunLoopTimer
            .typeId()
        io.github.kotlinmania.corefoundation.runloop.CFRunLoopSource
            .typeId()
        io.github.kotlinmania.corefoundation.runloop.CFRunLoopObserver
            .typeId()
    }
}

/**
 * Helper used by external Core Foundation wrapper types (mirroring `declare_TCFType!`) to construct
 * a managed [TCFTypeOwner] around a raw pointer.
 */
public fun declareTcftype(rawPtr: Long, owned: Boolean = true): TCFTypeOwner = TCFTypeOwner(rawPtr, owned)

/**
 * Helper used by external Core Foundation wrapper types (mirroring `impl_TCFType!`) to build a
 * [ConcreteCFTypeClass] descriptor from `typeId`, `refFromVoidPtr`, and constructor lambdas.
 */
public fun <T : Any, Ref : TCFTypeRef> implTcftype(
    kClass: KClass<T>,
    typeIdProvider: () -> CFTypeID,
    refFactory: (ConstPtr) -> Ref,
    createWrapper: (Ref) -> T,
    borrowWrapper: ((ConstPtr) -> T)? = null,
): ConcreteCFTypeClass<T, Ref> {
    val descriptor =
        object : ConcreteCFTypeClass<T, Ref> {
            override fun typeId(): CFTypeID = typeIdProvider()

            override fun refFromVoidPtr(ptr: ConstPtr): Ref = refFactory(ptr)

            override fun wrapUnderCreateRule(reference: Ref): T {
                check(!reference.isNull()) { "Attempted to create a NULL object." }
                return createWrapper(reference)
            }

            override fun wrapUnderGetRule(reference: Ref): T {
                check(!reference.isNull()) { "Attempted to create a NULL object." }
                val retained = CfNative.cfRetain(reference.asVoidPtr().rawAddress)
                return wrapUnderCreateRule(refFactory(ConstPtr(retained)))
            }
        }
    CFTypeRegistry.registerConcreteCFTypeClass(kClass, descriptor, borrowWrapper)
    return descriptor
}

/**
 * Formats any [TCFType] instance using `CFCopyDescription`, matching `impl_CFTypeDescription!`.
 */
public fun implCftypeDescription(value: TCFType<*>): String {
    val raw = value.asCftypeRef().rawPtr
    if (raw == 0L) return "<null>"
    val descPtr = CfNative.cfCopyDescription(raw)
    if (descPtr == 0L) return "<CFType 0x${raw.toULong().toString(16)}>"
    return io.github.kotlinmania.corefoundation.string.CFString
        .wrapUnderCreateRule(
            io.github.kotlinmania.corefoundation.string
                .CFStringRef(descPtr),
        ).toString()
}

/**
 * Compares two [TCFType] instances via a Core Foundation comparator function, matching `impl_CFComparison!`.
 */
public fun <Ref : TCFTypeRef> implCfcomparison(
    lhs: TCFType<Ref>,
    rhs: TCFType<Ref>,
    comparator: (Ref, Ref, MutPtr) -> CFComparisonResult,
): Ordering = comparator(lhs.asConcreteTypeRef(), rhs.asConcreteTypeRef(), MutPtr(0L)).toOrdering()

internal fun retainAsCFType(rawPtr: Long): CFType =
    CFType.wrapUnderGetRule(CFTypeRef(rawPtr))

internal fun transferIntoCFType(owner: TCFTypeOwner): CFType {
    val ref = CFTypeRef(owner.rawPtr)
    owner.disarm()
    return CFType.wrapUnderCreateRule(ref)
}
