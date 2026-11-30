// port-lint: source src/array.rs
package io.github.kotlinmania.corefoundation.array

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.ItemRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyList
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListClass
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListRegistry
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListSubClass
import io.github.kotlinmania.corefoundation.propertylist.transferIntoCFPropertyList
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFArrayRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFArrayRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFArrayRef = CFArrayRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFArrayRef = CFArrayRef(ptr.rawAddress)
    }
}

public fun CFArrayGetTypeID(): CFTypeID = CfNative.cfArrayGetTypeID()

public typealias UntypedCFArray = CFArray<ConstPtr>

public fun interface CFValueFromVoid<T> {
    public fun fromVoid(ptr: ConstPtr): T
}

/**
 * A heterogeneous immutable Core Foundation array.
 */
public class CFArray<T> internal constructor(
    private val ref: CFArrayRef,
    owned: Boolean = true,
    private val itemConverter: CFValueFromVoid<T>? = null,
) : ConcreteCFType<CFArrayRef>,
    CFPropertyListSubClass<CFArrayRef>,
    Iterable<ItemRef<T>> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFArrayRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFArrayRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): CFPropertyList = transferIntoCFPropertyList(owner)

    public fun clone(): CFArray<T> {
        val retained = CfNative.cfRetain(ref.rawPtr)
        return CFArray(CFArrayRef(retained), owned = true, itemConverter = itemConverter)
    }

    public fun toUntyped(): CFArray<ConstPtr> =
        wrapUnderGetRuleUntyped(ref)

    public fun intoUntyped(): CFArray<ConstPtr> {
        val raw = ref
        owner.disarm()
        return wrapUnderCreateRuleUntyped(raw)
    }

    public fun len(): CFIndex = CfNative.cfArrayGetCount(ref.rawPtr)

    public fun isEmpty(): Boolean = len() == 0L

    public fun getUnchecked(index: CFIndex): ItemRef<T> {
        val converter =
            checkNotNull(itemConverter) {
                "CFArray element converter is not bound; supply a converter or use getAllValues()/toUntyped()"
            }
        val rawElem = CfNative.cfArrayGetValueAtIndex(ref.rawPtr, index)
        return ItemRef(converter.fromVoid(ConstPtr(rawElem)))
    }

    public fun getUncheckedWith(index: CFIndex, converter: CFValueFromVoid<T>): ItemRef<T> {
        val rawElem = CfNative.cfArrayGetValueAtIndex(ref.rawPtr, index)
        return ItemRef(converter.fromVoid(ConstPtr(rawElem)))
    }

    public fun get(index: CFIndex): ItemRef<T>? =
        if (index in 0 until len()) {
            getUnchecked(index)
        } else {
            null
        }

    public fun getWith(index: CFIndex, converter: CFValueFromVoid<T>): ItemRef<T>? =
        if (index in 0 until len()) {
            getUncheckedWith(index, converter)
        } else {
            null
        }

    public fun getValues(range: CFRange): List<ConstPtr> {
        val raw = CfNative.cfArrayGetValues(ref.rawPtr, range.location.toLong(), range.length.toLong())
        return List(raw.size) { i -> ConstPtr(raw[i]) }
    }

    public fun getAllValues(): List<ConstPtr> {
        val raw = CfNative.cfArrayGetValues(ref.rawPtr, 0L, len())
        return List(raw.size) { i -> ConstPtr(raw[i]) }
    }

    public fun iter(): CFArrayIterator<T> = CFArrayIterator(this, 0L, len())

    public override fun iterator(): Iterator<ItemRef<T>> = iter()

    public fun eq(other: CFArray<*>): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFArray<*> && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : CFPropertyListClass<CFArray<ConstPtr>, CFArrayRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFArray::class,
                this,
            ) { ptr -> CFArray<ConstPtr>(CFArrayRef(ptr.rawAddress), owned = false, itemConverter = { it }) }
            CFPropertyListRegistry.register(CFArray::class, this)
        }

        public override fun typeId(): CFTypeID = CfNative.cfArrayGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFArrayRef = CFArrayRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFArrayRef): CFArray<ConstPtr> =
            wrapUnderCreateRuleUntyped(reference)

        public override fun wrapUnderGetRule(reference: CFArrayRef): CFArray<ConstPtr> =
            wrapUnderGetRuleUntyped(reference)

        public fun wrapUnderCreateRuleUntyped(reference: CFArrayRef): CFArray<ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFArray(reference, owned = true, itemConverter = { it })
        }

        public fun wrapUnderGetRuleUntyped(reference: CFArrayRef): CFArray<ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFArray(CFArrayRef(retained), owned = true, itemConverter = { it })
        }

        public fun <T> wrapUnderCreateRuleTyped(
            reference: CFArrayRef,
            converter: CFValueFromVoid<T>? = null,
        ): CFArray<T> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFArray(reference, owned = true, itemConverter = converter)
        }

        public fun <T> wrapUnderGetRuleTyped(
            reference: CFArrayRef,
            converter: CFValueFromVoid<T>? = null,
        ): CFArray<T> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFArray(CFArrayRef(retained), owned = true, itemConverter = converter)
        }

        public fun fromCFTypeList(elems: List<CFType>): CFArray<CFType> {
            val rawPtrs = LongArray(elems.size) { i -> elems[i].asCftypeRef().rawPtr }
            val raw = CfNative.cfArrayCreateCFTypes(rawPtrs)
            return CFArray(CFArrayRef(raw), owned = true, itemConverter = { ptr -> CFType.borrowFromVoid(ptr) })
        }

        public fun <T : TCFType<*>> fromCftypesWith(
            elems: List<T>,
            converter: CFValueFromVoid<T>,
        ): CFArray<T> {
            val rawPtrs = LongArray(elems.size) { i -> elems[i].asCftypeRef().rawPtr }
            val raw = CfNative.cfArrayCreateCFTypes(rawPtrs)
            return CFArray(CFArrayRef(raw), owned = true, itemConverter = converter)
        }

        public inline fun <reified T : TCFType<*>> fromCftypes(elems: List<T>): CFArray<T> {
            val entry =
                checkNotNull(CFTypeRegistry.entryFor(T::class)) {
                    "Unregistered TCFType element class: ${T::class}"
                }
            return fromCftypesWith(elems) { ptr -> entry.borrow(ptr) as T }
        }

        public fun fromCopyablePtrs(elems: List<ConstPtr>): CFArray<ConstPtr> {
            val rawValues = LongArray(elems.size) { i -> elems[i].rawAddress }
            val raw = CfNative.cfArrayCreateRawValues(rawValues)
            return CFArray(CFArrayRef(raw), owned = true, itemConverter = { it })
        }

        public fun fromCopyableU32(elems: List<UInt>): CFArray<UInt> {
            val rawList: List<Any?> = elems
            val rawValues =
                LongArray(rawList.size) { i ->
                    when (val rawElem = rawList[i]) {
                        is UInt -> rawElem.toLong()
                        is Number -> rawElem.toLong() and 0xFFFF_FFFFL
                        else -> error("Expected UInt or NSNumber element in fromCopyableU32")
                    }
                }
            val raw = CfNative.cfArrayCreateRawValues(rawValues)
            return CFArray(CFArrayRef(raw), owned = true, itemConverter = { ptr -> ptr.rawAddress.toUInt() })
        }
    }
}

public class CFArrayIterator<T>(
    private val array: CFArray<T>,
    private var index: CFIndex,
    private val totalLen: CFIndex,
) : Iterator<ItemRef<T>> {
    public override fun hasNext(): Boolean = index < totalLen

    public override fun next(): ItemRef<T> {
        if (index >= totalLen) {
            throw NoSuchElementException("CFArrayIterator exhausted")
        }
        val item = array.getUnchecked(index)
        index += 1L
        return item
    }

    public fun nextOrNull(): ItemRef<T>? =
        if (index >= totalLen) {
            null
        } else {
            val item = array.getUnchecked(index)
            index += 1L
            item
        }

    public fun len(): Int = (array.len() - index).toInt()
}
