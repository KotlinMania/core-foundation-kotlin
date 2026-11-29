// port-lint: source timezone.rs
package io.github.kotlinmania.corefoundation.timezone

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTimeInterval
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.date.CFDate
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull

// Core Foundation time zone objects.

public typealias Ref = CFTimeZoneRef

/**
 * A time zone.
 */
public open class CFTimeZone(
    public var value: CFTimeZoneRef,
) : TCFType<CFTimeZone, CFTimeZoneRef>, ToVoid<CFTimeZone>, ConcreteCFType<CFTimeZone, Any>, AutoCloseable {
    public var field0: CFTimeZoneRef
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

    public override fun asConcreteTypeRef(): CFTimeZoneRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFTimeZone = CFTimeZone.wrapUnderGetRule(this.value)

    public open fun eq(other: CFTimeZone): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFTimeZone(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun secondsFromGmt(date: CFDate): CFTimeInterval = CFTimeZoneGetSecondsFromGMT(this.value, date.absTime())

    /**
     * The timezone database ID that identifies the time zone. E.g. `"America/LosAngeles"`or
     * `"Europe/Paris"`.
     */
    public open fun name(): CFString = CFString.wrapUnderGetRule(CFTimeZoneGetName(this.value))

    public companion object {
        public fun wrapUnderGetRule(reference: CFTimeZoneRef): CFTimeZone {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFTimeZoneRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFTimeZoneRef): CFTimeZone {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFTimeZone(reference)
        }

        public fun typeId(): CFTypeID = CFTimeZoneGetTypeID()

        public fun default(): CFTimeZone =
            run {
                val tzRef = CFTimeZoneCopyDefault()
                TCFType.wrapUnderCreateRule(tzRef)
            }

        public fun new(interval: CFTimeInterval): CFTimeZone =
            run {
                val tzRef = CFTimeZoneCreateWithTimeIntervalFromGMT(kCFAllocatorDefault, interval)
                TCFType.wrapUnderCreateRule(tzRef)
            }

        public fun system(): CFTimeZone =
            run {
                val tzRef = CFTimeZoneCopySystem()
                TCFType.wrapUnderCreateRule(tzRef)
            }
    }
}

public fun CFTimeZoneRef.toVoid(): ConstPtr = this.asVoidPtr()
