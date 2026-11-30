// port-lint: source src/mach_port.rs
package io.github.kotlinmania.corefoundation.machport

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.runloop.CFRunLoopSource
import io.github.kotlinmania.corefoundation.runloop.CFRunLoopSourceRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFMachPortRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFMachPortRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFMachPortRef = CFMachPortRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFMachPortRef = CFMachPortRef(ptr.rawAddress)
    }
}

public fun CFMachPortGetTypeID(): CFTypeID = CfNative.cfMachPortGetTypeID()

public class CFMachPortRunLoopSourceResult(
    public val value: CFRunLoopSource?,
) {
    public val isOk: Boolean
        get() = value != null

    public val isErr: Boolean
        get() = value == null

    public fun unwrap(): CFRunLoopSource =
        value ?: error("CFMachPortCreateRunLoopSource returned NULL")
}

/**
 * Core Foundation Mach port wrapper.
 */
public class CFMachPort internal constructor(
    private val ref: CFMachPortRef,
    owned: Boolean = true,
) : ConcreteCFType<CFMachPortRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFMachPortRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFMachPortRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFMachPort = wrapUnderGetRule(ref)

    public fun createRunloopSource(order: CFIndex): CFMachPortRunLoopSourceResult {
        val raw = CfNative.cfMachPortCreateRunLoopSource(ref.rawPtr, order)
        return if (raw == 0L) {
            CFMachPortRunLoopSourceResult(null)
        } else {
            CFMachPortRunLoopSourceResult(CFRunLoopSource.wrapUnderCreateRule(CFRunLoopSourceRef(raw)))
        }
    }

    public fun port(): UInt = CfNative.cfMachPortGetPort(ref.rawPtr)

    public fun invalidate() {
        CfNative.cfMachPortInvalidate(ref.rawPtr)
    }

    public fun valid(): Boolean = CfNative.cfMachPortIsValid(ref.rawPtr)

    public fun eq(other: CFMachPort): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFMachPort && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFMachPort, CFMachPortRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFMachPort::class,
                this,
            ) { ptr -> CFMachPort(CFMachPortRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfMachPortGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFMachPortRef = CFMachPortRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFMachPortRef): CFMachPort {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFMachPort(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFMachPortRef): CFMachPort {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFMachPort(CFMachPortRef(retained), owned = true)
        }
    }
}
