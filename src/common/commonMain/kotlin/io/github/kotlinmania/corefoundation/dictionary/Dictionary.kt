// port-lint: source dictionary.rs
package io.github.kotlinmania.corefoundation.dictionary

import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.base.ItemRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.CFRelease
import io.github.kotlinmania.corefoundationsys.base.CFTypeRef
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.cell.Ref
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.forget
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.add
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// Dictionaries of key-value pairs.

// consume the type parameters with `PhantomData`
public open class CFDictionary<K, V>(
    public var field0: CFDictionaryRef,
    public var field1: Unit,
    public var field2: Unit,
) : TCFType<CFDictionary<K, V>, CFDictionaryRef>, ToVoid<CFDictionary<K, V>>, AutoCloseable {
    override fun close() {
        this.drop()
    }

    public open fun drop() {
        CFRelease(this.asCftypeRef())
    }

    public override fun asConcreteTypeRef(): CFDictionaryRef = this.field0

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFDictionary<K, V> = CFDictionary.wrapUnderGetRule(this.field0)

    public open fun eq(other: CFDictionary<K, V>): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFDictionaryKV(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun toUntyped(): CFDictionary = CFDictionary.wrapUnderGetRule(this.field0)

    /**
     * Returns a `CFMutableDictionary` pointing to the same underlying dictionary as this immutable one.
     * This should only be used when the underlying dictionary is mutable.
     */
    public open fun toMutable(): CFMutableDictionary<K, V> = CFMutableDictionary.wrapUnderGetRule(((this.field0 as Any?) as CFMutableDictionaryRef))

    /**
     * Returns the same dictionary, but with the types reset to void pointers.
     * Equal to `toUntyped`, but is faster since it does not increment the retain count.
     */
    public open fun intoUntyped(): CFDictionary {
        val reference = this.field0
        forget(this)
        return CFDictionary.wrapUnderCreateRule(reference)
    }

    public open fun len(): Int = CFDictionaryGetCount(this.field0).toInt()

    public open fun isEmpty(): Boolean = this.len() == 0

    public open fun containsKey(key: K): Boolean = CFDictionaryContainsKey(this.field0, key.toVoid()) != 0

    public open fun <T : ToVoid<K>> find(key: T, fromVoidVFn: (ConstPtr) -> ItemRef<V>): ItemRef<V>? =
        run {
            val localStorageL112C12 = AddressableLocal(ConstPtr(0L), PrimitiveLayouts.constPtrLayout(64L))
            val value by localStorageL112C12
            if (CFDictionaryGetValueIfPresent(this.field0, key.toVoid(), RustMutableReference(localStorageL112C12.asMutPtr(), localStorageL112C12.layout)) != 0) {
                fromVoidVFn(value)
            } else {
                null
            }
        }

    /**
     * # Panics
     *
     * Panics if the key is not present in the dictionary. Use `find` to get an `Option` instead
     * of panicking.
     */
    public open fun <T : ToVoid<K>> get(key: T): ItemRef<V> {
        val ptr = key.toVoid()
        return (this.indexOf(key).takeIf { it >= 0 } ?: error("No entry found for key $ptr"))
    }

    public open fun getKeysAndValues(): Pair<List<ConstPtr>, List<ConstPtr>> {
        val length = this.len()
        val keys = ArrayList(length)
        val values = ArrayList(length)
        run {
            CFDictionaryGetKeysAndValues(this.field0, keys.asMutPtr(), values.asMutPtr())
            keys.setLen(length)
            values.setLen(length)
        }
        return Pair(keys, values)
    }

    public companion object {
        public fun <K, V> wrapUnderGetRule(reference: CFDictionaryRef): CFDictionary<K, V> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFDictionaryRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun <K, V> wrapUnderCreateRule(reference: CFDictionaryRef): CFDictionary<K, V> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFDictionary(reference, Unit, Unit)
        }

        public fun <K, V> typeId(): CFTypeID = CFDictionaryGetTypeID()

        public fun <Ref, K, V> fromCftypePairs(pairs: List<Pair<K, V>>): CFDictionary<K, V> where K : TCFType<K, Ref>, V : TCFType<V, Ref> {
            val (keys: List<CFTypeRef>, values: List<CFTypeRef>) = pairs.map({ (key, value) -> Pair(key.asCftypeRef(), value.asCftypeRef()) }).unzip()
            return run {
                val dictionaryRef = CFDictionaryCreate(kCFAllocatorDefault, keys.asPtr(), values.asPtr(), keys.size.toCfindex(), kCFTypeDictionaryKeyCallBacks, kCFTypeDictionaryValueCallBacks)
                TCFType.wrapUnderCreateRule(dictionaryRef)
            }
        }
    }
}

public fun <K, V> CFDictionaryRef.toVoid(): ConstPtr = this.asVoidPtr()

// consume the type parameters with `PhantomData`
public open class CFMutableDictionary<K, V>(
    public var field0: CFMutableDictionaryRef,
    public var field1: Unit,
    public var field2: Unit,
) : TCFType<CFMutableDictionary<K, V>, CFMutableDictionaryRef>, ToVoid<CFMutableDictionary<K, V>>, AutoCloseable {
    override fun close() {
        this.drop()
    }

    public open fun drop() {
        CFRelease(this.asCftypeRef())
    }

    public override fun asConcreteTypeRef(): CFMutableDictionaryRef = this.field0

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFMutableDictionary<K, V> = CFMutableDictionary.wrapUnderGetRule(this.field0)

    public open fun eq(other: CFMutableDictionary<K, V>): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFMutableDictionaryKV(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun copyWithCapacity(capacity: Int): CFMutableDictionary<K, V> =
        run {
            val dictionaryRef = CFDictionaryCreateMutableCopy(kCFAllocatorDefault, capacity, this.field0)
            TCFType.wrapUnderGetRule(dictionaryRef)
        }

    public open fun toUntyped(): CFMutableDictionary = CFMutableDictionary.wrapUnderGetRule(this.field0)

    /**
     * Returns the same dictionary, but with the types reset to void pointers.
     * Equal to `toUntyped`, but is faster since it does not increment the retain count.
     */
    public open fun intoUntyped(): CFMutableDictionary {
        val reference = this.field0
        forget(this)
        return CFMutableDictionary.wrapUnderCreateRule(reference)
    }

    /**
     * Returns a `CFDictionary` pointing to the same underlying dictionary as this mutable one.
     */
    public open fun toImmutable(): CFDictionary<K, V> = CFDictionary.wrapUnderGetRule(this.field0)

    // Immutable interface
    public open fun len(): Int = CFDictionaryGetCount(this.field0).toInt()

    public open fun isEmpty(): Boolean = this.len() == 0

    public open fun containsKey(key: ConstPtr): Boolean = CFDictionaryContainsKey(this.field0, key) != 0

    public open fun find(key: K, fromVoidVFn: (ConstPtr) -> ItemRef<V>): ItemRef<V>? =
        run {
            val localStorageL248C12 = AddressableLocal(ConstPtr(0L), PrimitiveLayouts.constPtrLayout(64L))
            val value by localStorageL248C12
            if (CFDictionaryGetValueIfPresent(this.field0, key.toVoid(), RustMutableReference(localStorageL248C12.asMutPtr(), localStorageL248C12.layout)) != 0) {
                fromVoidVFn(value)
            } else {
                null
            }
        }

    /**
     * # Panics
     *
     * Panics if the key is not present in the dictionary. Use `find` to get an `Option` instead
     * of panicking.
     */
    public open fun get(key: K): ItemRef<V> {
        val ptr = key.toVoid()
        return (this.indexOf(key).takeIf { it >= 0 } ?: error("No entry found for key $ptr"))
    }

    public open fun getKeysAndValues(): Pair<List<ConstPtr>, List<ConstPtr>> {
        val length = this.len()
        val keys = ArrayList(length)
        val values = ArrayList(length)
        run {
            CFDictionaryGetKeysAndValues(this.field0, keys.asMutPtr(), values.asMutPtr())
            keys.setLen(length)
            values.setLen(length)
        }
        return Pair(keys, values)
    }

    // Mutable interface

    /**
     * Adds the key-value pair to the dictionary if no such key already exist.
     */
    public open fun add(key: K, value: V) {
        CFDictionaryAddValue(this.field0, key.toVoid(), value.toVoid())
    }

    /**
     * Sets the value of the key in the dictionary.
     */
    public open fun set(key: K, value: V) {
        CFDictionarySetValue(this.field0, key.toVoid(), value.toVoid())
    }

    /**
     * Replaces the value of the key in the dictionary.
     */
    public open fun replace(key: K, value: V) {
        CFDictionaryReplaceValue(this.field0, key.toVoid(), value.toVoid())
    }

    /**
     * Removes the value of the key from the dictionary.
     */
    public open fun remove(key: K) {
        CFDictionaryRemoveValue(this.field0, key.toVoid())
    }

    public open fun removeAll() {
        CFDictionaryRemoveAllValues(this.field0)
    }

    public companion object {
        public fun <K, V> wrapUnderGetRule(reference: CFMutableDictionaryRef): CFMutableDictionary<K, V> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFMutableDictionaryRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun <K, V> wrapUnderCreateRule(reference: CFMutableDictionaryRef): CFMutableDictionary<K, V> {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFMutableDictionary(reference, Unit, Unit)
        }

        public fun <K, V> typeId(): CFTypeID = CFDictionaryGetTypeID()

        public fun <K, V> new(): CFMutableDictionary<K, V> = CFMutableDictionary.withCapacity(0)

        public fun <K, V> withCapacity(capacity: Int): CFMutableDictionary<K, V> =
            run {
                val dictionaryRef = CFDictionaryCreateMutable(kCFAllocatorDefault, capacity, kCFTypeDictionaryKeyCallBacks, kCFTypeDictionaryValueCallBacks)
                TCFType.wrapUnderCreateRule(dictionaryRef)
            }

        public fun <K, V> fromCftypePairs(pairs: List<Pair<K, V>>): CFMutableDictionary<K, V> where K : ToVoid<K>, V : ToVoid<V> {
            val result = CFMutableDictionary.withCapacity(pairs.size)
            for ((key, value) in pairs) {
                result.add(key, value)
            }
            return result
        }

        public fun <K, V> default(): CFMutableDictionary<K, V> = CFMutableDictionary.new()

        /**
         * Creates a new mutable dictionary with the key-value pairs from another dictionary.
         * The capacity of the new mutable dictionary is not limited.
         */
        public fun <K, V> from(dict: CFDictionary<K, V>): CFMutableDictionary<K, V> =
            run {
                val mutDictRef = CFDictionaryCreateMutableCopy(kCFAllocatorDefault, 0, dict.field0)
                TCFType.wrapUnderCreateRule(mutDictRef)
            }
    }
}

public fun <K, V> CFMutableDictionaryRef.toVoid(): ConstPtr = this.asVoidPtr()

public fun CFMutableDictionary<ConstPtr, ConstPtr>.fmt(f: StringBuilder) {
    this.asCftype().fmt(f)
}
