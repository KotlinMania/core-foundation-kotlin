// port-lint: source src/dictionary.rs
package io.github.kotlinmania.corefoundation.dictionary

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.array.CFValueFromVoid
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.ItemRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyList
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListClass
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListRegistry
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListSubClass
import io.github.kotlinmania.corefoundation.propertylist.transferIntoCFPropertyList
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFDictionaryRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFDictionaryRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFDictionaryRef = CFDictionaryRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFDictionaryRef = CFDictionaryRef(ptr.rawAddress)
    }
}

public class CFMutableDictionaryRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFMutableDictionaryRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFMutableDictionaryRef = CFMutableDictionaryRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFMutableDictionaryRef = CFMutableDictionaryRef(ptr.rawAddress)
    }
}

public fun CFDictionaryGetTypeID(): CFTypeID = CfNative.cfDictionaryGetTypeID()

public class CFDictionaryEntry<K, V>(
    public val key: K,
    public val value: V,
)

public class CFKeysAndValues(
    public val keys: List<ConstPtr>,
    public val values: List<ConstPtr>,
) {
    public operator fun component1(): List<ConstPtr> = keys

    public operator fun component2(): List<ConstPtr> = values
}

public typealias UntypedCFDictionary = CFDictionary<ConstPtr, ConstPtr>
public typealias UntypedCFMutableDictionary = CFMutableDictionary<ConstPtr, ConstPtr>

/**
 * An immutable Core Foundation key-value dictionary.
 */
public class CFDictionary<K, V> internal constructor(
    private val ref: CFDictionaryRef,
    owned: Boolean = true,
    internal val valueConverter: CFValueFromVoid<V>? = null,
) : ConcreteCFType<CFDictionaryRef>,
    CFPropertyListSubClass<CFDictionaryRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFDictionaryRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFDictionaryRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): CFPropertyList = transferIntoCFPropertyList(owner)

    public fun clone(): CFDictionary<K, V> {
        val retained = CfNative.cfRetain(ref.rawPtr)
        return CFDictionary(CFDictionaryRef(retained), owned = true, valueConverter = valueConverter)
    }

    public fun toUntyped(): CFDictionary<ConstPtr, ConstPtr> = wrapUnderGetRuleUntyped(ref)

    public fun intoUntyped(): CFDictionary<ConstPtr, ConstPtr> {
        val raw = ref
        owner.disarm()
        return wrapUnderCreateRuleUntyped(raw)
    }

    public fun toMutable(): CFMutableDictionary<K, V> {
        val retained = CfNative.cfRetain(ref.rawPtr)
        return CFMutableDictionary(CFMutableDictionaryRef(retained), owned = true, valueConverter = valueConverter)
    }

    public fun len(): Int = CfNative.cfDictionaryGetCount(ref.rawPtr).toInt()

    public fun isEmpty(): Boolean = len() == 0

    public fun containsKey(key: ToVoid<*>): Boolean =
        CfNative.cfDictionaryContainsKey(ref.rawPtr, key.toVoid().rawAddress)

    public fun containsKeyPtr(key: ConstPtr): Boolean =
        CfNative.cfDictionaryContainsKey(ref.rawPtr, key.rawAddress)

    public fun find(key: ToVoid<*>): ItemRef<V>? = findPtr(key.toVoid())

    public fun findPtr(key: ConstPtr): ItemRef<V>? {
        val converter =
            checkNotNull(valueConverter) {
                "CFDictionary value converter is not bound; use findWith(...) or getKeysAndValues()"
            }
        val found = CfNative.cfDictionaryFindValue(ref.rawPtr, key.rawAddress)
        return if (found.present) {
            ItemRef(converter.fromVoid(ConstPtr(found.rawValue)))
        } else {
            null
        }
    }

    public fun findWith(key: ToVoid<*>, converter: CFValueFromVoid<V>): ItemRef<V>? {
        val found = CfNative.cfDictionaryFindValue(ref.rawPtr, key.toVoid().rawAddress)
        return if (found.present) {
            ItemRef(converter.fromVoid(ConstPtr(found.rawValue)))
        } else {
            null
        }
    }

    public fun get(key: ToVoid<*>): ItemRef<V> {
        val ptr = key.toVoid()
        return findPtr(ptr) ?: error("No entry found for key 0x${ptr.rawAddress.toULong().toString(16)}")
    }

    public fun getKeysAndValues(): CFKeysAndValues {
        val raw = CfNative.cfDictionaryGetKeysAndValues(ref.rawPtr)
        return CFKeysAndValues(
            List(raw.keys.size) { i -> ConstPtr(raw.keys[i]) },
            List(raw.values.size) { i -> ConstPtr(raw.values[i]) },
        )
    }

    public fun eq(other: CFDictionary<*, *>): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFDictionary<*, *> && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : CFPropertyListClass<CFDictionary<ConstPtr, ConstPtr>, CFDictionaryRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFDictionary::class,
                this,
            ) { ptr -> CFDictionary<ConstPtr, ConstPtr>(CFDictionaryRef(ptr.rawAddress), owned = false, valueConverter = { it }) }
            CFPropertyListRegistry.register(CFDictionary::class, this)
        }

        public override fun typeId(): CFTypeID = CfNative.cfDictionaryGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFDictionaryRef = CFDictionaryRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFDictionaryRef): CFDictionary<ConstPtr, ConstPtr> =
            wrapUnderCreateRuleUntyped(reference)

        public override fun wrapUnderGetRule(reference: CFDictionaryRef): CFDictionary<ConstPtr, ConstPtr> =
            wrapUnderGetRuleUntyped(reference)

        public fun wrapUnderCreateRuleUntyped(reference: CFDictionaryRef): CFDictionary<ConstPtr, ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFDictionary(reference, owned = true, valueConverter = { it })
        }

        public fun wrapUnderGetRuleUntyped(reference: CFDictionaryRef): CFDictionary<ConstPtr, ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFDictionary(CFDictionaryRef(retained), owned = true, valueConverter = { it })
        }

        public fun <K, V> wrapUnderCreateRuleTyped(
            reference: CFDictionaryRef,
            valueConverter: CFValueFromVoid<V>? = null,
        ): CFDictionary<K, V> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFDictionary(reference, owned = true, valueConverter = valueConverter)
        }

        public fun <K, V> wrapUnderGetRuleTyped(
            reference: CFDictionaryRef,
            valueConverter: CFValueFromVoid<V>? = null,
        ): CFDictionary<K, V> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFDictionary(CFDictionaryRef(retained), owned = true, valueConverter = valueConverter)
        }

        public fun <K : TCFType<*>, V : TCFType<*>> fromEntriesWith(
            entries: List<CFDictionaryEntry<K, V>>,
            valueConverter: CFValueFromVoid<V>,
        ): CFDictionary<K, V> {
            val rawKeys = LongArray(entries.size) { i -> entries[i].key.asCftypeRef().rawPtr }
            val rawVals = LongArray(entries.size) { i -> entries[i].value.asCftypeRef().rawPtr }
            val raw = CfNative.cfDictionaryCreateCFTypes(rawKeys, rawVals)
            return CFDictionary(CFDictionaryRef(raw), owned = true, valueConverter = valueConverter)
        }

        public inline fun <K : TCFType<*>, reified V : TCFType<*>> fromCFTypePairs(
            entries: List<CFDictionaryEntry<K, V>>,
        ): CFDictionary<K, V> {
            val entry =
                checkNotNull(CFTypeRegistry.entryFor(V::class)) {
                    "Unregistered TCFType value class: ${V::class}"
                }
            return fromEntriesWith(entries) { ptr -> entry.borrow(ptr) as V }
        }
    }
}

/**
 * A mutable Core Foundation key-value dictionary.
 */
public class CFMutableDictionary<K, V> internal constructor(
    private val ref: CFMutableDictionaryRef,
    owned: Boolean = true,
    private val valueConverter: CFValueFromVoid<V>? = null,
) : TCFType<CFMutableDictionaryRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFMutableDictionaryRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFMutableDictionaryRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFMutableDictionary<K, V> {
        val retained = CfNative.cfRetain(ref.rawPtr)
        return CFMutableDictionary(CFMutableDictionaryRef(retained), owned = true, valueConverter = valueConverter)
    }

    public fun copyWithCapacity(capacity: Long): CFMutableDictionary<K, V> {
        val raw = CfNative.cfDictionaryCreateMutableCopy(capacity, ref.rawPtr)
        return CFMutableDictionary(CFMutableDictionaryRef(raw), owned = true, valueConverter = valueConverter)
    }

    public fun toUntyped(): CFMutableDictionary<ConstPtr, ConstPtr> = wrapUnderGetRule(ref)

    public fun intoUntyped(): CFMutableDictionary<ConstPtr, ConstPtr> {
        val raw = ref
        owner.disarm()
        return wrapUnderCreateRule(raw)
    }

    public fun toImmutable(): CFDictionary<K, V> =
        CFDictionary.wrapUnderGetRuleTyped(CFDictionaryRef(ref.rawPtr), valueConverter)

    public fun len(): Int = CfNative.cfDictionaryGetCount(ref.rawPtr).toInt()

    public fun isEmpty(): Boolean = len() == 0

    public fun containsKey(key: ConstPtr): Boolean =
        CfNative.cfDictionaryContainsKey(ref.rawPtr, key.rawAddress)

    public fun containsKeyTyped(key: ToVoid<*>): Boolean =
        CfNative.cfDictionaryContainsKey(ref.rawPtr, key.toVoid().rawAddress)

    public fun find(key: ToVoid<*>): ItemRef<V>? {
        val converter =
            checkNotNull(valueConverter) {
                "CFMutableDictionary value converter is not bound; use findWith(...) or getKeysAndValues()"
            }
        val found = CfNative.cfDictionaryFindValue(ref.rawPtr, key.toVoid().rawAddress)
        return if (found.present) {
            ItemRef(converter.fromVoid(ConstPtr(found.rawValue)))
        } else {
            null
        }
    }

    public fun findWith(key: ToVoid<*>, converter: CFValueFromVoid<V>): ItemRef<V>? {
        val found = CfNative.cfDictionaryFindValue(ref.rawPtr, key.toVoid().rawAddress)
        return if (found.present) {
            ItemRef(converter.fromVoid(ConstPtr(found.rawValue)))
        } else {
            null
        }
    }

    public fun get(key: ToVoid<*>): ItemRef<V> {
        val ptr = key.toVoid()
        return find(key) ?: error("No entry found for key 0x${ptr.rawAddress.toULong().toString(16)}")
    }

    public fun getKeysAndValues(): CFKeysAndValues {
        val raw = CfNative.cfDictionaryGetKeysAndValues(ref.rawPtr)
        return CFKeysAndValues(
            List(raw.keys.size) { i -> ConstPtr(raw.keys[i]) },
            List(raw.values.size) { i -> ConstPtr(raw.values[i]) },
        )
    }

    public fun add(key: ToVoid<*>, value: ToVoid<*>) {
        CfNative.cfDictionaryAddValue(ref.rawPtr, key.toVoid().rawAddress, value.toVoid().rawAddress)
    }

    public fun set(key: ToVoid<*>, value: ToVoid<*>) {
        CfNative.cfDictionarySetValue(ref.rawPtr, key.toVoid().rawAddress, value.toVoid().rawAddress)
    }

    public fun replace(key: ToVoid<*>, value: ToVoid<*>) {
        CfNative.cfDictionaryReplaceValue(ref.rawPtr, key.toVoid().rawAddress, value.toVoid().rawAddress)
    }

    public fun remove(key: ToVoid<*>) {
        CfNative.cfDictionaryRemoveValue(ref.rawPtr, key.toVoid().rawAddress)
    }

    public fun removeAll() {
        CfNative.cfDictionaryRemoveAllValues(ref.rawPtr)
    }

    public fun eq(other: CFMutableDictionary<*, *>): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFMutableDictionary<*, *> && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : TCFTypeClass<CFMutableDictionary<ConstPtr, ConstPtr>, CFMutableDictionaryRef> {
        init {
            CFTypeRegistry.registerTCFTypeClass(
                CFMutableDictionary::class,
                this,
            ) { ptr -> CFMutableDictionary<ConstPtr, ConstPtr>(CFMutableDictionaryRef(ptr.rawAddress), owned = false, valueConverter = { it }) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfDictionaryGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFMutableDictionaryRef =
            CFMutableDictionaryRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(
            reference: CFMutableDictionaryRef,
        ): CFMutableDictionary<ConstPtr, ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFMutableDictionary(reference, owned = true, valueConverter = { it })
        }

        public override fun wrapUnderGetRule(
            reference: CFMutableDictionaryRef,
        ): CFMutableDictionary<ConstPtr, ConstPtr> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFMutableDictionary(CFMutableDictionaryRef(retained), owned = true, valueConverter = { it })
        }

        public fun <K, V> withCapacityWith(
            capacity: Long,
            valueConverter: CFValueFromVoid<V>? = null,
        ): CFMutableDictionary<K, V> {
            val raw = CfNative.cfDictionaryCreateMutable(capacity)
            check(raw != 0L) { "Failed to create CFMutableDictionary" }
            return CFMutableDictionary(CFMutableDictionaryRef(raw), owned = true, valueConverter = valueConverter)
        }

        public fun newUntyped(): CFMutableDictionary<ConstPtr, ConstPtr> =
            withCapacityWith(0L) { it }

        public inline fun <K, reified V : Any> new(): CFMutableDictionary<K, V> =
            withCapacity(0L)

        public inline fun <K, reified V : Any> default(): CFMutableDictionary<K, V> =
            withCapacity(0L)

        public inline fun <K, reified V : Any> withCapacity(capacity: Long): CFMutableDictionary<K, V> {
            val converter: CFValueFromVoid<V>? =
                if (V::class == ConstPtr::class) {
                    CFValueFromVoid { ptr -> ptr as V }
                } else {
                    val entry = CFTypeRegistry.entryFor(V::class)
                    if (entry != null) {
                        CFValueFromVoid { ptr -> entry.borrow(ptr) as V }
                    } else {
                        null
                    }
                }
            return withCapacityWith(capacity, converter)
        }

        public inline fun <K : ToVoid<*>, reified V : ToVoid<*>> fromCFTypePairs(
            entries: List<CFDictionaryEntry<K, V>>,
        ): CFMutableDictionary<K, V> {
            val result = withCapacity<K, V>(entries.size.toLong())
            for (entry in entries) {
                result.add(entry.key, entry.value)
            }
            return result
        }

        public fun <K, V> from(dict: CFDictionary<K, V>): CFMutableDictionary<K, V> {
            val raw = CfNative.cfDictionaryCreateMutableCopy(0L, dict.asConcreteTypeRef().rawPtr)
            check(raw != 0L) { "Failed to copy CFDictionary" }
            return CFMutableDictionary(
                CFMutableDictionaryRef(raw),
                owned = true,
                valueConverter = dict.valueConverter,
            )
        }
    }
}
