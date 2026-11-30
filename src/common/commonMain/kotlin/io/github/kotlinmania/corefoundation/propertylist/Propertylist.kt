// port-lint: source src/propertylist.rs
package io.github.kotlinmania.corefoundation.propertylist

import io.github.kotlinmania.corefoundation.CFTypeRegistryEntry
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFOptionFlags
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.data.CFData
import io.github.kotlinmania.corefoundation.data.CFDataRef
import io.github.kotlinmania.corefoundation.error.CFError
import io.github.kotlinmania.corefoundation.error.CFErrorRef
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlin.reflect.KClass

public typealias CFPropertyListFormat = CFIndex
public typealias CFPropertyListMutabilityOptions = CFOptionFlags

public const val kCFPropertyListImmutable: CFPropertyListMutabilityOptions = 0uL
public const val kCFPropertyListMutableContainers: CFPropertyListMutabilityOptions = 1uL
public const val kCFPropertyListMutableContainersAndLeaves: CFPropertyListMutabilityOptions = 2uL

public const val kCFPropertyListOpenStepFormat: CFPropertyListFormat = 1L
public const val kCFPropertyListXMLFormatV10: CFPropertyListFormat = 100L
public const val kCFPropertyListBinaryFormatV10: CFPropertyListFormat = 200L

public class CFPropertyListRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFPropertyListRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFPropertyListRef = CFPropertyListRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFPropertyListRef = CFPropertyListRef(ptr.rawAddress)
    }
}

public class CFPropertyListCreated(
    public val propertyList: ConstPtr,
    public val format: CFPropertyListFormat,
) {
    public operator fun component1(): ConstPtr = propertyList

    public operator fun component2(): CFPropertyListFormat = format
}

public class CFPropertyListWithDataResult(
    public val value: CFPropertyListCreated?,
    public val error: CFError?,
) {
    public val isOk: Boolean
        get() = value != null

    public val isErr: Boolean
        get() = error != null

    public fun unwrap(): CFPropertyListCreated =
        value ?: error("CFPropertyListCreateWithData failed: ${error?.description()}")
}

public class CFPropertyListDataResult(
    public val value: CFData?,
    public val error: CFError?,
) {
    public val isOk: Boolean
        get() = value != null

    public val isErr: Boolean
        get() = error != null

    public fun unwrap(): CFData =
        value ?: error("CFPropertyListCreateData failed: ${error?.description()}")
}

public fun createWithData(
    data: CFData,
    options: CFPropertyListMutabilityOptions,
): CFPropertyListWithDataResult {
    val raw = CfNative.cfPropertyListCreateWithData(data.asConcreteTypeRef().rawPtr, options)
    return if (raw.plistRawPtr == 0L) {
        CFPropertyListWithDataResult(
            value = null,
            error = CFError.wrapUnderCreateRule(CFErrorRef(raw.errorRawPtr)),
        )
    } else {
        CFPropertyListWithDataResult(
            value = CFPropertyListCreated(ConstPtr(raw.plistRawPtr), raw.format),
            error = null,
        )
    }
}

public fun createData(
    propertyList: ConstPtr,
    format: CFPropertyListFormat,
): CFPropertyListDataResult {
    val raw = CfNative.cfPropertyListCreateData(propertyList.rawAddress, format, 0uL)
    return if (raw.dataRawPtr == 0L) {
        CFPropertyListDataResult(
            value = null,
            error = CFError.wrapUnderCreateRule(CFErrorRef(raw.errorRawPtr)),
        )
    } else {
        CFPropertyListDataResult(
            value = CFData.wrapUnderCreateRule(CFDataRef(raw.dataRawPtr)),
            error = null,
        )
    }
}

public fun createData(
    propertyList: CFTypeRef,
    format: CFPropertyListFormat,
): CFPropertyListDataResult = createData(propertyList.asVoidPtr(), format)

/**
 * Marker interface for all Core Foundation types that are valid property list subclasses
 * (`CFData`, `CFString`, `CFArray`, `CFDictionary`, `CFDate`, `CFBoolean`, `CFNumber`).
 */
public interface CFPropertyListSubClass<Ref : TCFTypeRef> : TCFType<Ref> {
    public fun toCFPropertyList(): CFPropertyList =
        CFPropertyList.wrapUnderGetRule(CFPropertyListRef(asConcreteTypeRef().rawPtr))

    public fun toCfpropertyList(): CFPropertyList = toCFPropertyList()

    public fun intoCFPropertyList(): CFPropertyList

    public fun intoCfpropertyList(): CFPropertyList = intoCFPropertyList()
}

public interface CFPropertyListClass<T : Any, Ref : TCFTypeRef> : ConcreteCFTypeClass<T, Ref>

public object CFPropertyListRegistry {
    private val entries: MutableMap<KClass<*>, CFTypeRegistryEntry> = mutableMapOf()
    private var initialized: Boolean = false

    public fun <T : Any, Ref : TCFTypeRef> register(
        kClass: KClass<*>,
        descriptor: CFPropertyListClass<T, Ref>,
    ) {
        entries[kClass] =
            CFTypeRegistryEntry(
                isConcrete = true,
                typeIdFn = { descriptor.typeId() },
                wrapCreateFn = { ptr -> descriptor.wrapUnderCreateRule(descriptor.refFromVoidPtr(ptr)) },
                wrapGetFn = { ptr -> descriptor.wrapUnderGetRule(descriptor.refFromVoidPtr(ptr)) },
                borrowFn = null,
            )
    }

    public fun entryFor(kClass: KClass<*>): CFTypeRegistryEntry? {
        ensureRegistered()
        return entries[kClass]
    }

    private fun ensureRegistered() {
        if (initialized) return
        initialized = true
        CFData.typeId()
        CFString.typeId()
        io.github.kotlinmania.corefoundation.array.CFArray
            .typeId()
        io.github.kotlinmania.corefoundation.dictionary.CFDictionary
            .typeId()
        io.github.kotlinmania.corefoundation.date.CFDate
            .typeId()
        io.github.kotlinmania.corefoundation.boolean.CFBoolean
            .typeId()
        io.github.kotlinmania.corefoundation.number.CFNumber
            .typeId()
    }
}

internal fun transferIntoCFPropertyList(owner: TCFTypeOwner): CFPropertyList {
    val ref = CFPropertyListRef(owner.rawPtr)
    owner.disarm()
    return CFPropertyList.wrapUnderCreateRule(ref)
}

/**
 * Superclass wrapper for `CFPropertyList` instances (`CFData`, `CFString`, `CFArray`,
 * `CFDictionary`, `CFDate`, `CFBoolean`, `CFNumber`).
 */
public class CFPropertyList internal constructor(
    private val ref: CFPropertyListRef,
    owned: Boolean = true,
) {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFPropertyListRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public fun asConcreteTypeRef(): CFPropertyListRef = ref

    public fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public fun asCFTypeRef(): CFTypeRef = asCftypeRef()

    public fun asCftype(): CFType = CFType.wrapUnderGetRule(asCftypeRef())

    public fun asCFType(): CFType = asCftype()

    public fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun intoCFType(): CFType = intoCftype()

    public fun retainCount(): CFIndex = CfNative.cfGetRetainCount(ref.rawPtr)

    public fun typeOf(): CFTypeID = CfNative.cfGetTypeID(ref.rawPtr)

    public fun show() {
        CfNative.cfShow(ref.rawPtr)
    }

    public fun <Other : Any, OtherRef : TCFTypeRef> instanceOf(otherClass: TCFTypeClass<Other, OtherRef>): Boolean =
        typeOf() == otherClass.typeId()

    public fun clone(): CFPropertyList = wrapUnderGetRule(ref)

    public fun eq(other: CFPropertyList): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    public fun <T : Any, T2Ref : TCFTypeRef> downcast(target: CFPropertyListClass<T, T2Ref>): T? =
        if (instanceOf(target)) {
            target.wrapUnderGetRule(target.refFromVoidPtr(ref.asVoidPtr()))
        } else {
            null
        }

    public fun <T : Any, T2Ref : TCFTypeRef> downcastInto(target: CFPropertyListClass<T, T2Ref>): T? =
        if (instanceOf(target)) {
            val converted = target.refFromVoidPtr(ref.asVoidPtr())
            owner.disarm()
            target.wrapUnderCreateRule(converted)
        } else {
            drop()
            null
        }

    public fun downcastByEntry(entry: CFTypeRegistryEntry): Any? =
        if (typeOf() == entry.typeId()) {
            entry.wrapGet(ref.asVoidPtr())
        } else {
            null
        }

    public fun downcastIntoByEntry(entry: CFTypeRegistryEntry): Any? =
        if (typeOf() == entry.typeId()) {
            val ptr = ref.asVoidPtr()
            owner.disarm()
            entry.wrapCreate(ptr)
        } else {
            drop()
            null
        }

    override fun equals(other: Any?): Boolean =
        other is CFPropertyList && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String {
        if (ref.rawPtr == 0L) return "<null>"
        val descPtr = CfNative.cfCopyDescription(ref.rawPtr)
        if (descPtr == 0L) return "<CFPropertyList 0x${ref.rawPtr.toULong().toString(16)}>"
        return CFString.wrapUnderCreateRule(CFStringRef(descPtr)).toString()
    }

    public companion object {
        public fun wrapUnderCreateRule(obj: CFPropertyListRef): CFPropertyList {
            check(!obj.isNull()) { "Attempted to create a NULL object." }
            return CFPropertyList(obj, owned = true)
        }

        public fun wrapUnderGetRule(reference: CFPropertyListRef): CFPropertyList {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFPropertyList(CFPropertyListRef(retained), owned = true)
        }
    }
}

public inline fun <reified Other : Any> CFPropertyList.instanceOf(): Boolean {
    val entry =
        checkNotNull(
            io.github.kotlinmania.corefoundation.CFTypeRegistry
                .entryFor(Other::class),
        ) {
            "Unregistered TCFType class: ${Other::class}"
        }
    return typeOf() == entry.typeId()
}

public inline fun <reified T : Any> CFPropertyList.downcast(): T? {
    val entry =
        checkNotNull(CFPropertyListRegistry.entryFor(T::class)) {
            "Type ${T::class} is not a CFPropertyListSubClass"
        }
    val raw = downcastByEntry(entry) ?: return null
    return raw as T
}

public inline fun <reified T : Any> CFPropertyList.downcastInto(): T? {
    val entry =
        checkNotNull(CFPropertyListRegistry.entryFor(T::class)) {
            "Type ${T::class} is not a CFPropertyListSubClass"
        }
    val raw = downcastIntoByEntry(entry) ?: return null
    return raw as T
}
