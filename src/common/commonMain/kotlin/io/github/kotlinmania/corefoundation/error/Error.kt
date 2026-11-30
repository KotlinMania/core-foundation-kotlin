// port-lint: source src/error.rs
package io.github.kotlinmania.corefoundation.error

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.dictionary.CFDictionary
import io.github.kotlinmania.corefoundation.dictionary.CFDictionaryRef
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFErrorRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFErrorRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFErrorRef = CFErrorRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFErrorRef = CFErrorRef(ptr.rawAddress)
    }
}

public val kCFErrorDomainPOSIX: CFStringRef
    get() = CFStringRef(CfNative.cfErrorDomainPOSIXPtr())
public val kCFErrorDomainOSStatus: CFStringRef
    get() = CFStringRef(CfNative.cfErrorDomainOSStatusPtr())
public val kCFErrorDomainMach: CFStringRef
    get() = CFStringRef(CfNative.cfErrorDomainMachPtr())
public val kCFErrorDomainCocoa: CFStringRef
    get() = CFStringRef(CfNative.cfErrorDomainCocoaPtr())

public fun CFErrorGetTypeID(): CFTypeID = CfNative.cfErrorGetTypeID()

/**
 * Core Foundation error value.
 */
public class CFError internal constructor(
    private val ref: CFErrorRef,
    owned: Boolean = true,
) : ConcreteCFType<CFErrorRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFErrorRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFErrorRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFError = wrapUnderGetRule(ref)

    public fun domain(): CFString =
        CFString.wrapUnderGetRule(CFStringRef(CfNative.cfErrorGetDomain(ref.rawPtr)))

    public fun code(): CFIndex = CfNative.cfErrorGetCode(ref.rawPtr)

    public fun description(): CFString =
        CFString.wrapUnderCreateRule(CFStringRef(CfNative.cfErrorCopyDescription(ref.rawPtr)))

    public fun userInfo(): CFDictionary<ConstPtr, ConstPtr>? {
        val raw = CfNative.cfErrorCopyUserInfo(ref.rawPtr)
        return if (raw == 0L) null else CFDictionary.wrapUnderCreateRuleUntyped(CFDictionaryRef(raw))
    }

    public fun asRustError(): Error =
        object : Error {
            override fun description(): String = "a Core Foundation error"
        }

    public fun debugString(): String {
        val d = domain()
        val c = code()
        val desc = description()
        val formatted = "CFError { domain: ${d.debugString()}, code: $c, description: ${desc.debugString()} }"
        d.drop()
        desc.drop()
        return formatted
    }

    public fun eq(other: CFError): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFError && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String {
        val desc = description()
        val text = desc.toString()
        desc.drop()
        return text
    }

    public companion object : ConcreteCFTypeClass<CFError, CFErrorRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFError::class,
                this,
            ) { ptr -> CFError(CFErrorRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfErrorGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFErrorRef = CFErrorRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFErrorRef): CFError {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFError(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFErrorRef): CFError {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFError(CFErrorRef(retained), owned = true)
        }

        public fun new(domain: CFStringRef, code: CFIndex): CFError {
            val raw = CfNative.cfErrorCreate(domain.rawPtr, code, 0L)
            return wrapUnderCreateRule(CFErrorRef(raw))
        }

        public fun withDomain(domain: CFString, code: CFIndex): CFError =
            new(domain.asConcreteTypeRef(), code)
    }
}
