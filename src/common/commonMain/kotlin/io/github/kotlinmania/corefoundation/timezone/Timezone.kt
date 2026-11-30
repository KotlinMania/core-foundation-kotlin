// port-lint: source src/timezone.rs
package io.github.kotlinmania.corefoundation.timezone

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.date.CFDate
import io.github.kotlinmania.corefoundation.date.CFTimeInterval
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFTimeZoneRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFTimeZoneRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFTimeZoneRef = CFTimeZoneRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFTimeZoneRef = CFTimeZoneRef(ptr.rawAddress)
    }
}

public fun CFTimeZoneGetTypeID(): CFTypeID = CfNative.cfTimeZoneGetTypeID()

/**
 * Core Foundation time zone wrapper.
 */
public class CFTimeZone internal constructor(
    private val ref: CFTimeZoneRef,
    owned: Boolean = true,
) : ConcreteCFType<CFTimeZoneRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFTimeZoneRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFTimeZoneRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFTimeZone = wrapUnderGetRule(ref)

    public fun secondsFromGmt(date: CFDate): CFTimeInterval =
        CfNative.cfTimeZoneGetSecondsFromGMT(ref.rawPtr, date.absTime())

    public fun name(): CFString =
        CFString.wrapUnderGetRule(CFStringRef(CfNative.cfTimeZoneGetName(ref.rawPtr)))

    public fun eq(other: CFTimeZone): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFTimeZone && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFTimeZone, CFTimeZoneRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFTimeZone::class,
                this,
            ) { ptr -> CFTimeZone(CFTimeZoneRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfTimeZoneGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFTimeZoneRef = CFTimeZoneRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFTimeZoneRef): CFTimeZone {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFTimeZone(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFTimeZoneRef): CFTimeZone {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFTimeZone(CFTimeZoneRef(retained), owned = true)
        }

        public fun default(): CFTimeZone =
            wrapUnderCreateRule(CFTimeZoneRef(CfNative.cfTimeZoneCopyDefault()))

        public fun new(interval: CFTimeInterval): CFTimeZone =
            wrapUnderCreateRule(CFTimeZoneRef(CfNative.cfTimeZoneCreateWithTimeIntervalFromGMT(interval)))

        public fun fromName(name: CFString, tryAbbrev: Boolean): CFTimeZone? {
            val raw = CfNative.cfTimeZoneCreateWithName(name.asConcreteTypeRef().rawPtr, tryAbbrev)
            return if (raw == 0L) null else wrapUnderCreateRule(CFTimeZoneRef(raw))
        }

        public fun system(): CFTimeZone =
            wrapUnderCreateRule(CFTimeZoneRef(CfNative.cfTimeZoneCopySystem()))

        public fun resetSystem() {
            CfNative.cfTimeZoneResetSystem()
        }
    }
}
