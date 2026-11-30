// port-lint: source src/uuid.rs
package io.github.kotlinmania.corefoundation.uuid

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.uuid.Uuid

public data class CFUUIDBytes(
    public val byte0: UByte,
    public val byte1: UByte,
    public val byte2: UByte,
    public val byte3: UByte,
    public val byte4: UByte,
    public val byte5: UByte,
    public val byte6: UByte,
    public val byte7: UByte,
    public val byte8: UByte,
    public val byte9: UByte,
    public val byte10: UByte,
    public val byte11: UByte,
    public val byte12: UByte,
    public val byte13: UByte,
    public val byte14: UByte,
    public val byte15: UByte,
)

public class CFUUIDRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFUUIDRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFUUIDRef = CFUUIDRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFUUIDRef = CFUUIDRef(ptr.rawAddress)
    }
}

public fun CFUUIDGetTypeID(): CFTypeID = CfNative.cfUuidGetTypeID()

/**
 * Core Foundation UUID wrapper with `uuid-kotlin` conversion support.
 */
public class CFUUID internal constructor(
    private val ref: CFUUIDRef,
    owned: Boolean = true,
) : ConcreteCFType<CFUUIDRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFUUIDRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFUUIDRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFUUID = wrapUnderGetRule(ref)

    public fun uuidBytes(): CFUUIDBytes {
        val raw = CfNative.cfUuidGetBytes(ref.rawPtr)
        return CFUUIDBytes(
            byte0 = raw[0].toUByte(),
            byte1 = raw[1].toUByte(),
            byte2 = raw[2].toUByte(),
            byte3 = raw[3].toUByte(),
            byte4 = raw[4].toUByte(),
            byte5 = raw[5].toUByte(),
            byte6 = raw[6].toUByte(),
            byte7 = raw[7].toUByte(),
            byte8 = raw[8].toUByte(),
            byte9 = raw[9].toUByte(),
            byte10 = raw[10].toUByte(),
            byte11 = raw[11].toUByte(),
            byte12 = raw[12].toUByte(),
            byte13 = raw[13].toUByte(),
            byte14 = raw[14].toUByte(),
            byte15 = raw[15].toUByte(),
        )
    }

    public fun toUuid(): Uuid = Uuid.fromBytes(CfNative.cfUuidGetBytes(ref.rawPtr))

    public fun toCFString(): CFString =
        CFString.wrapUnderCreateRule(CFStringRef(CfNative.cfUuidCreateString(ref.rawPtr)))

    public fun eq(other: CFUUID): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFUUID && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFUUID, CFUUIDRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFUUID::class,
                this,
            ) { ptr -> CFUUID(CFUUIDRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfUuidGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFUUIDRef = CFUUIDRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFUUIDRef): CFUUID {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFUUID(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFUUIDRef): CFUUID {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFUUID(CFUUIDRef(retained), owned = true)
        }

        public fun new(): CFUUID = wrapUnderCreateRule(CFUUIDRef(CfNative.cfUuidCreate()))

        public fun default(): CFUUID = new()

        public fun fromUuidBytes(bytes: CFUUIDBytes): CFUUID {
            val rawBytes =
                byteArrayOf(
                    bytes.byte0.toByte(),
                    bytes.byte1.toByte(),
                    bytes.byte2.toByte(),
                    bytes.byte3.toByte(),
                    bytes.byte4.toByte(),
                    bytes.byte5.toByte(),
                    bytes.byte6.toByte(),
                    bytes.byte7.toByte(),
                    bytes.byte8.toByte(),
                    bytes.byte9.toByte(),
                    bytes.byte10.toByte(),
                    bytes.byte11.toByte(),
                    bytes.byte12.toByte(),
                    bytes.byte13.toByte(),
                    bytes.byte14.toByte(),
                    bytes.byte15.toByte(),
                )
            return wrapUnderCreateRule(CFUUIDRef(CfNative.cfUuidCreateFromBytes(rawBytes)))
        }

        public fun from(uuid: Uuid): CFUUID =
            wrapUnderCreateRule(CFUUIDRef(CfNative.cfUuidCreateFromBytes(uuid.asBytes())))
    }
}

public fun Uuid.Companion.from(valUuid: CFUUID): Uuid = valUuid.toUuid()
