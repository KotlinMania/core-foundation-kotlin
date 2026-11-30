// port-lint: source src/set.rs
package io.github.kotlinmania.corefoundation.set

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.TCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFSetRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFSetRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFSetRef = CFSetRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFSetRef = CFSetRef(ptr.rawAddress)
    }
}

public fun CFSetGetTypeID(): CFTypeID = CfNative.cfSetGetTypeID()

public typealias UntypedCFSet = CFSet<ConstPtr>

/**
 * An immutable Core Foundation set of elements.
 */
public class CFSet<T> internal constructor(
    private val ref: CFSetRef,
    owned: Boolean = true,
) : TCFType<CFSetRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFSetRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFSetRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFSet<T> {
        val retained = CfNative.cfRetain(ref.rawPtr)
        return CFSet(CFSetRef(retained), owned = true)
    }

    public fun len(): Int = CfNative.cfSetGetCount(ref.rawPtr).toInt()

    public fun isEmpty(): Boolean = len() == 0

    public fun contains(element: ToVoid<*>): Boolean =
        CfNative.cfSetContainsValue(ref.rawPtr, element.toVoid().rawAddress)

    public fun getAllValues(): List<ConstPtr> {
        val raw = CfNative.cfSetGetValues(ref.rawPtr)
        return List(raw.size) { i -> ConstPtr(raw[i]) }
    }

    public fun eq(other: CFSet<*>): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFSet<*> && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : TCFTypeClass<CFSet<ConstPtr>, CFSetRef> {
        init {
            CFTypeRegistry.registerTCFTypeClass(
                CFSet::class,
                this,
            ) { ptr -> CFSet<ConstPtr>(CFSetRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfSetGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFSetRef = CFSetRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFSetRef): CFSet<ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFSet(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFSetRef): CFSet<ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFSet(CFSetRef(retained), owned = true)
        }

        public fun <T : TCFType<*>> fromSlice(elems: List<T>): CFSet<T> {
            val rawPtrs = LongArray(elems.size) { i -> elems[i].asCftypeRef().rawPtr }
            val raw = CfNative.cfSetCreateCFTypes(rawPtrs)
            check(raw != 0L) { "Failed to create CFSet" }
            return CFSet(CFSetRef(raw), owned = true)
        }

        public fun fromCFTypeList(elems: List<CFType>): CFSet<CFType> = fromSlice(elems)
    }
}
