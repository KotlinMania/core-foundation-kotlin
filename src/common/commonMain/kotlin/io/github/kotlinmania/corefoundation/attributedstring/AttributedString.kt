// port-lint: source src/attributed_string.rs
package io.github.kotlinmania.corefoundation.attributedstring

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFAttributedStringRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFAttributedStringRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFAttributedStringRef = CFAttributedStringRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFAttributedStringRef = CFAttributedStringRef(ptr.rawAddress)
    }
}

public class CFMutableAttributedStringRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFMutableAttributedStringRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFMutableAttributedStringRef = CFMutableAttributedStringRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFMutableAttributedStringRef =
            CFMutableAttributedStringRef(ptr.rawAddress)
    }
}

public fun CFAttributedStringGetTypeID(): CFTypeID = CfNative.cfAttributedStringGetTypeID()

/**
 * An immutable Core Foundation attributed string.
 */
public class CFAttributedString internal constructor(
    private val ref: CFAttributedStringRef,
    owned: Boolean = true,
) : ConcreteCFType<CFAttributedStringRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFAttributedStringRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFAttributedStringRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFAttributedString = wrapUnderGetRule(ref)

    public fun charLen(): CFIndex = CfNative.cfAttributedStringGetLength(ref.rawPtr)

    public fun string(): CFString =
        CFString.wrapUnderGetRule(CFStringRef(CfNative.cfAttributedStringGetString(ref.rawPtr)))

    public fun eq(other: CFAttributedString): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFAttributedString && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFAttributedString, CFAttributedStringRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFAttributedString::class,
                this,
            ) { ptr -> CFAttributedString(CFAttributedStringRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfAttributedStringGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFAttributedStringRef =
            CFAttributedStringRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFAttributedStringRef): CFAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFAttributedString(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFAttributedStringRef): CFAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFAttributedString(CFAttributedStringRef(retained), owned = true)
        }

        public fun new(string: CFString): CFAttributedString {
            val raw = CfNative.cfAttributedStringCreate(string.asConcreteTypeRef().rawPtr, 0L)
            return wrapUnderCreateRule(CFAttributedStringRef(raw))
        }
    }
}

/**
 * A mutable Core Foundation attributed string.
 */
public class CFMutableAttributedString internal constructor(
    private val ref: CFMutableAttributedStringRef,
    owned: Boolean = true,
) : ConcreteCFType<CFMutableAttributedStringRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFMutableAttributedStringRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFMutableAttributedStringRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFMutableAttributedString = wrapUnderGetRule(ref)

    public fun charLen(): CFIndex = CfNative.cfAttributedStringGetLength(ref.rawPtr)

    public fun string(): CFString =
        CFString.wrapUnderGetRule(CFStringRef(CfNative.cfAttributedStringGetString(ref.rawPtr)))

    public fun replaceStr(string: CFString, range: CFRange) {
        CfNative.cfAttributedStringReplaceString(
            ref.rawPtr,
            range.location.toLong(),
            range.length.toLong(),
            string.asConcreteTypeRef().rawPtr,
        )
    }

    public fun setAttribute(range: CFRange, name: CFStringRef, value: TCFType<*>) {
        CfNative.cfAttributedStringSetAttribute(
            ref.rawPtr,
            range.location.toLong(),
            range.length.toLong(),
            name.rawPtr,
            value.asCftypeRef().rawPtr,
        )
    }

    public fun getAttribute(loc: CFIndex, name: CFStringRef): CFType? {
        val raw = CfNative.cfAttributedStringGetAttribute(ref.rawPtr, loc, name.rawPtr)
        return if (raw == 0L) null else CFType.wrapUnderGetRule(CFTypeRef(raw))
    }

    public fun eq(other: CFMutableAttributedString): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFMutableAttributedString && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFMutableAttributedString, CFMutableAttributedStringRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFMutableAttributedString::class,
                this,
            ) { ptr -> CFMutableAttributedString(CFMutableAttributedStringRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfAttributedStringGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFMutableAttributedStringRef =
            CFMutableAttributedStringRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(
            reference: CFMutableAttributedStringRef,
        ): CFMutableAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFMutableAttributedString(reference, owned = true)
        }

        public override fun wrapUnderGetRule(
            reference: CFMutableAttributedStringRef,
        ): CFMutableAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFMutableAttributedString(CFMutableAttributedStringRef(retained), owned = true)
        }

        public fun new(): CFMutableAttributedString {
            val raw = CfNative.cfAttributedStringCreateMutable(0L)
            return wrapUnderCreateRule(CFMutableAttributedStringRef(raw))
        }

        public fun default(): CFMutableAttributedString = new()
    }
}
