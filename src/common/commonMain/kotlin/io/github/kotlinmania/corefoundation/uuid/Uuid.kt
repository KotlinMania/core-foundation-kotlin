// port-lint: source uuid.rs
package io.github.kotlinmania.corefoundation.uuid

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.uuid.Uuid

// Core Foundation UUID objects.

public typealias Ref = CFUUIDRef

/**
 * A UUID.
 */
public open class Cfuuid(
    public var value: CFUUIDRef,
) : TCFType<Cfuuid, CFUUIDRef>, ToVoid<Cfuuid>, ConcreteCFType<Cfuuid, Any>, AutoCloseable {
    public var field0: CFUUIDRef
        get() = value
        set(v) {
            value = v
        }

    override fun close() {
        this.drop()
    }

    public open fun drop() {
        CFRelease(this.asCftypeRef())
    }

    public override fun asConcreteTypeRef(): CFUUIDRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): Cfuuid = Cfuuid.wrapUnderGetRule(this.value)

    public open fun eq(other: Cfuuid): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCfuuid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public companion object {
        public fun wrapUnderGetRule(reference: CFUUIDRef): Cfuuid {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFUUIDRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFUUIDRef): Cfuuid {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return cfuuid(reference)
        }

        public fun typeId(): CFTypeID = CFUUIDGetTypeID()

        public fun new(): Cfuuid =
            run {
                val uuidRef = CFUUIDCreate(kCFAllocatorDefault)
                TCFType.wrapUnderCreateRule(uuidRef)
            }

        public fun default(): Cfuuid = Cfuuid.new()

        public fun from(uuid: Uuid): Cfuuid {
            val b = uuid.asBytes()
            val bytes = CFUUIDBytes(byte0 = b[0], byte1 = b[1], byte2 = b[2], byte3 = b[3], byte4 = b[4], byte5 = b[5], byte6 = b[6], byte7 = b[7], byte8 = b[8], byte9 = b[9], byte10 = b[10], byte11 = b[11], byte12 = b[12], byte13 = b[13], byte14 = b[14], byte15 = b[15])
            return run {
                val uuidRef = CFUUIDCreateFromUUIDBytes(kCFAllocatorDefault, bytes)
                TCFType.wrapUnderCreateRule(uuidRef)
            }
        }
    }
}

public fun CFUUIDRef.toVoid(): ConstPtr = this.asVoidPtr()

public fun fromUuid(value: Cfuuid): Uuid {
    val b = CFUUIDGetUUIDBytes(value.value)
    val bytes = listOf(b.byte0, b.byte1, b.byte2, b.byte3, b.byte4, b.byte5, b.byte6, b.byte7, b.byte8, b.byte9, b.byte10, b.byte11, b.byte12, b.byte13, b.byte14, b.byte15)
    return Uuid.fromBytes(bytes)
}
