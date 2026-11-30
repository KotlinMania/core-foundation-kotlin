// port-lint: source src/filedescriptor.rs
package io.github.kotlinmania.corefoundation.filedescriptor

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFOptionFlags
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
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public typealias RawFd = Int
public typealias CFFileDescriptorNativeDescriptor = Int

public val kCFFileDescriptorReadCallBack: CFOptionFlags =
    io.github.kotlinmania.corefoundationsys.filedescriptor.kCFFileDescriptorReadCallBack
        .toULong()
public val kCFFileDescriptorWriteCallBack: CFOptionFlags =
    io.github.kotlinmania.corefoundationsys.filedescriptor.kCFFileDescriptorWriteCallBack
        .toULong()

public class CFFileDescriptorRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFFileDescriptorRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFFileDescriptorRef = CFFileDescriptorRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFFileDescriptorRef = CFFileDescriptorRef(ptr.rawAddress)
    }
}

public fun CFFileDescriptorGetTypeID(): CFTypeID = CfNative.cfFileDescriptorGetTypeID()

public fun interface CFFileDescriptorCallBack {
    public fun invoke(fd: CFFileDescriptorRef, callbackTypes: CFOptionFlags, info: MutPtr)
}

public class CFFileDescriptorContext(
    public val version: CFIndex = 0L,
    public val info: MutPtr = MutPtr(0L),
)

/**
 * Core Foundation file descriptor wrapper.
 */
public class CFFileDescriptor internal constructor(
    private val ref: CFFileDescriptorRef,
    owned: Boolean = true,
) : ConcreteCFType<CFFileDescriptorRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFFileDescriptorRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFFileDescriptorRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFFileDescriptor = wrapUnderGetRule(ref)

    public fun context(): CFFileDescriptorContext =
        CFFileDescriptorContext(
            version = 0L,
            info = MutPtr(CfNative.cfFileDescriptorGetContextInfo(ref.rawPtr)),
        )

    public fun enableCallbacks(callbackTypes: CFOptionFlags) {
        CfNative.cfFileDescriptorEnableCallBacks(ref.rawPtr, callbackTypes)
    }

    public fun disableCallbacks(callbackTypes: CFOptionFlags) {
        CfNative.cfFileDescriptorDisableCallBacks(ref.rawPtr, callbackTypes)
    }

    public fun valid(): Boolean = CfNative.cfFileDescriptorIsValid(ref.rawPtr)

    public fun invalidate() {
        CfNative.cfFileDescriptorInvalidate(ref.rawPtr)
    }

    public fun toRunLoopSource(order: CFIndex): CFRunLoopSource? {
        val raw = CfNative.cfFileDescriptorCreateRunLoopSource(ref.rawPtr, order)
        return if (raw == 0L) null else CFRunLoopSource.wrapUnderCreateRule(CFRunLoopSourceRef(raw))
    }

    public fun asRawFd(): RawFd = CfNative.cfFileDescriptorGetNativeDescriptor(ref.rawPtr)

    public fun eq(other: CFFileDescriptor): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFFileDescriptor && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFFileDescriptor, CFFileDescriptorRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFFileDescriptor::class,
                this,
            ) { ptr -> CFFileDescriptor(CFFileDescriptorRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfFileDescriptorGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFFileDescriptorRef =
            CFFileDescriptorRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFFileDescriptorRef): CFFileDescriptor {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFFileDescriptor(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFFileDescriptorRef): CFFileDescriptor {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFFileDescriptor(CFFileDescriptorRef(retained), owned = true)
        }

        public fun new(
            fd: RawFd,
            closeOnInvalidate: Boolean,
            callout: CFFileDescriptorCallBack?,
            context: CFFileDescriptorContext? = null,
        ): CFFileDescriptor? {
            val userInfo = context?.info?.rawAddress ?: 0L
            val raw =
                CfNative.cfFileDescriptorCreate(
                    fd = fd,
                    closeOnInvalidate = closeOnInvalidate,
                    userInfoPtr = userInfo,
                    callout =
                        if (callout != null) {
                            { fdRaw, types, infoRaw ->
                                callout.invoke(CFFileDescriptorRef(fdRaw), types, MutPtr(infoRaw))
                            }
                        } else {
                            null
                        },
                )
            return if (raw == 0L) null else wrapUnderCreateRule(CFFileDescriptorRef(raw))
        }
    }
}
