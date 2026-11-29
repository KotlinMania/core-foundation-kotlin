// port-lint: source mach_port.rs
package io.github.kotlinmania.corefoundation.machport

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.runloop.CFRunLoopSource
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.result.Result

public typealias Ref = CFMachPortRef

/**
 * An immutable numeric value.
 */
public open class CFMachPort(
    public var value: CFMachPortRef,
) : TCFType<CFMachPort, CFMachPortRef>, ToVoid<CFMachPort>, ConcreteCFType<CFMachPort, Any>, AutoCloseable {
    public var field0: CFMachPortRef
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

    public override fun asConcreteTypeRef(): CFMachPortRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFMachPort = CFMachPort.wrapUnderGetRule(this.value)

    public open fun eq(other: CFMachPort): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFMachPort(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun createRunloopSource(order: CFIndex): Result<CFRunLoopSource, Unit> =
        run {
            val runloopSourceRef = CFMachPortCreateRunLoopSource(kCFAllocatorDefault, this.value, order)
            if (runloopSourceRef.isNull()) {
                Result.Err<CFRunLoopSource, Unit>(Unit)
            } else {
                Result.Ok<CFRunLoopSource, Unit>(CFRunLoopSource.wrapUnderCreateRule(runloopSourceRef))
            }
        }

    public companion object {
        public fun wrapUnderGetRule(reference: CFMachPortRef): CFMachPort {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFMachPortRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFMachPortRef): CFMachPort {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFMachPort(reference)
        }

        public fun typeId(): CFTypeID = CFMachPortGetTypeID()
    }
}

public fun CFMachPortRef.toVoid(): ConstPtr = this.asVoidPtr()
