// port-lint: source src/data.rs
@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)

package io.github.kotlinmania.corefoundation.data

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyList
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListClass
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListRegistry
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListSubClass
import io.github.kotlinmania.corefoundation.propertylist.transferIntoCFPropertyList
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.AtomicInt

public val kCFDataSearchBackwards: ULong =
    io.github.kotlinmania.corefoundationsys.data.kCFDataSearchBackwards
        .toULong()
public val kCFDataSearchAnchored: ULong =
    io.github.kotlinmania.corefoundationsys.data.kCFDataSearchAnchored
        .toULong()

public class CFDataRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFDataRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFDataRef = CFDataRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFDataRef = CFDataRef(ptr.rawAddress)
    }
}

public fun CFDataGetTypeID(): CFTypeID = CfNative.cfDataGetTypeID()

/**
 * Byte-slice provider interface corresponding to `T: AsRef<[u8]> + Sync + Send` for [CFData.fromArc].
 */
public interface CFByteBuffer {
    public fun asBytes(): ByteArray

    public fun onDrop() {}
}

/**
 * Reference-counted shared byte-buffer handle for zero-copy [CFData.fromArc] deallocation.
 */
public class CFArc<T : CFByteBuffer> private constructor(
    private val inner: T,
    private val refCount: AtomicInt,
) {
    private val droppedThisHandle: AtomicBoolean = AtomicBoolean(false)

    public val value: T
        get() = inner

    public fun clone(): CFArc<T> {
        val prev = refCount.fetchAndAdd(1)
        check(prev > 0) { "Cannot clone already-dropped CFArc" }
        return CFArc(inner, refCount)
    }

    public fun drop() {
        if (droppedThisHandle.compareAndSet(expectedValue = false, newValue = true)) {
            if (refCount.fetchAndAdd(-1) == 1) {
                inner.onDrop()
            }
        }
    }

    internal fun transferRaw(): CFArc<T> {
        val transferred = clone()
        drop()
        return transferred
    }

    public companion object {
        public fun <T : CFByteBuffer> new(value: T): CFArc<T> = CFArc(value, AtomicInt(1))

        public fun fromBytes(bytes: ByteArray): CFArc<CFByteBuffer> {
            val copy = bytes.copyOf()
            return new(
                object : CFByteBuffer {
                    override fun asBytes(): ByteArray = copy
                },
            )
        }
    }
}

/**
 * Core Foundation immutable byte buffer.
 */
public class CFData internal constructor(
    private val ref: CFDataRef,
    owned: Boolean = true,
) : ConcreteCFType<CFDataRef>,
    CFPropertyListSubClass<CFDataRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFDataRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFDataRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): CFPropertyList = transferIntoCFPropertyList(owner)

    public fun clone(): CFData = wrapUnderGetRule(ref)

    public fun bytes(): ByteArray = CfNative.cfDataGetBytes(ref.rawPtr)

    public fun bytePtr(): ConstPtr = ConstPtr(CfNative.cfDataGetBytePtrRaw(ref.rawPtr))

    public fun len(): CFIndex = CfNative.cfDataGetLength(ref.rawPtr)

    public fun isEmpty(): Boolean = len() == 0L

    public fun eq(other: CFData): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFData && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : CFPropertyListClass<CFData, CFDataRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFData::class,
                this,
            ) { ptr -> CFData(CFDataRef(ptr.rawAddress), owned = false) }
            CFPropertyListRegistry.register(CFData::class, this)
        }

        public override fun typeId(): CFTypeID = CfNative.cfDataGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFDataRef = CFDataRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFDataRef): CFData {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFData(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFDataRef): CFData {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFData(CFDataRef(retained), owned = true)
        }

        public fun fromBuffer(buffer: ByteArray): CFData {
            val raw = CfNative.cfDataCreate(buffer)
            return wrapUnderCreateRule(CFDataRef(raw))
        }

        public fun <T : CFByteBuffer> fromArc(buffer: CFArc<T>): CFData {
            val retainedArc = buffer.transferRaw()
            val rawBytes = retainedArc.value.asBytes()
            val raw =
                CfNative.cfDataCreateZeroCopy(rawBytes) {
                    retainedArc.drop()
                }
            return wrapUnderCreateRule(CFDataRef(raw))
        }
    }
}
