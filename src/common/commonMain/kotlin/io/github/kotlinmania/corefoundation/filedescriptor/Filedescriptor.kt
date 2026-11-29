// port-lint: source filedescriptor.rs
package io.github.kotlinmania.corefoundation.filedescriptor

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.runloop.CFRunLoopSource
import io.github.kotlinmania.corefoundationsys.base.Boolean
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.CFOptionFlags
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.slice.asMutPtr

public typealias Ref = CFFileDescriptorRef

public open class CFFileDescriptor(
    public var value: CFFileDescriptorRef,
) : TCFType<CFFileDescriptor, CFFileDescriptorRef>, ToVoid<CFFileDescriptor>, ConcreteCFType<CFFileDescriptor, Any>, AsRawFd, AutoCloseable {
    public var field0: CFFileDescriptorRef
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

    public override fun asConcreteTypeRef(): CFFileDescriptorRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFFileDescriptor = CFFileDescriptor.wrapUnderGetRule(this.value)

    public open fun eq(other: CFFileDescriptor): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFFileDescriptor(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun context(): CFFileDescriptorContext =
        run {
            val context = MaybeUninit.uninit(UnresolvedTypeLayout<CFFileDescriptorContext>())
            CFFileDescriptorGetContext(this.value, context.asMutPtr())
            context.assumeInit()
        }

    public open fun enableCallbacks(callbackTypes: CFOptionFlags) {
        CFFileDescriptorEnableCallBacks(this.value, callbackTypes)
    }

    public open fun disableCallbacks(callbackTypes: CFOptionFlags) {
        CFFileDescriptorDisableCallBacks(this.value, callbackTypes)
    }

    public open fun valid(): Boolean = CFFileDescriptorIsValid(this.value) != 0

    public open fun invalidate() {
        CFFileDescriptorInvalidate(this.value)
    }

    public open fun toRunLoopSource(order: CFIndex): CFRunLoopSource? =
        run {
            val sourceRef = CFFileDescriptorCreateRunLoopSource(kCFAllocatorDefault, this.value, order)
            if (sourceRef.isNull()) {
                null
            } else {
                TCFType.wrapUnderCreateRule(sourceRef)
            }
        }

    public open fun asRawFd(): RawFd = CFFileDescriptorGetNativeDescriptor(this.value)

    public companion object {
        public fun wrapUnderGetRule(reference: CFFileDescriptorRef): CFFileDescriptor {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFFileDescriptorRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFFileDescriptorRef): CFFileDescriptor {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFFileDescriptor(reference)
        }

        public fun typeId(): CFTypeID = CFFileDescriptorGetTypeID()

        public fun new(fd: RawFd, closeOnInvalidate: Boolean, callout: CFFileDescriptorCallBack, context: CFFileDescriptorContext?): CFFileDescriptor? {
            val context1 = run { val optRecv0 = context; val optDefault0 = ConstPtr(0L); if (optRecv0 != null) optRecv0.let({ c -> constPtrFromRustCast(c) }) else optDefault0 }
            return run {
                val fdRef = CFFileDescriptorCreate(kCFAllocatorDefault, fd, ((closeOnInvalidate as Any?) as Boolean), callout, context1)
                if (fdRef.isNull()) {
                    null
                } else {
                    TCFType.wrapUnderCreateRule(fdRef)
                }
            }
        }
    }
}

public fun CFFileDescriptorRef.toVoid(): ConstPtr = this.asVoidPtr()
