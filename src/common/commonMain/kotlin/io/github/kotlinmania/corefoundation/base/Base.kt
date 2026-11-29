// port-lint: source base.rs
package io.github.kotlinmania.corefoundation.base

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.rustlang.core.cell.Ref
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.forget
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.result.Result

public interface CFIndexConvertible {
    /**
     * Always use this method to construct a `CFIndex` value. It performs bounds checking to
     * ensure the value is in range.
     */
    public fun toCfindex(): CFIndex
}

public fun Int.toCfindex(): CFIndex {
    if (this > (CFIndex.MAX.toInt())) {
        error("value out of range")
    }
    return ((this as Any?) as CFIndex)
}

/**
 * Superclass of all Core Foundation objects.
 */
public open class CFType(
    public var value: CFTypeRef,
) : TCFType<CFType, CFTypeRef>, ToVoid<CFType>, AutoCloseable {
    public var field0: CFTypeRef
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

    /**
     * Try to downcast the `CFType` to a subclass. Checking if the instance is the
     * correct subclass happens at runtime and `None` is returned if it is not the correct type.
     * Works similar to [Box.downcast] and [CFPropertyList.downcast].
     *
     * # Examples
     *
     * ```kotlin
     * // Create a string.
     * val string: CFString = CFString.fromStaticString("FooBar")
     * // Cast it up to a CFType.
     * val cfType: CFType = string.asCftype()
     * // Cast it down again.
     * check(cfType.downcast<CFString>().unwrap().toString() == "FooBar")
     * // Casting it to some other type will yield `None`
     * check(cfType.downcast<CFBoolean>() == null)
     * ```
     *
     * ```compile_fail
     * # use coreFoundation.array.CFArray;
     * # use coreFoundation.base.TCFType;
     * # use coreFoundation.boolean.CFBoolean;
     * # use coreFoundation.string.CFString;
     * #
     * let booleanArray = CFArray.fromCftypes(&[CFBoolean.trueValue()]).intoCftype();
     *
     * // This downcast is not allowed and causes compiler error, since it would cause undefined
     * // behavior to access the elements of the array as a CFString:
     * let invalidStringArray = booleanArray
     *     .downcastInto::<CFArray<CFString>>()
     *     .unwrap();
     * ```
     *
     * [Box.downcast]: https://doc.rust-lang.org/std/boxed/struct.Holder.html#method.downcast
     * [CFPropertyList.downcast]: ../propertylist/struct.CFPropertyList.html#method.downcast
     */
    public open fun <Ref, T : ConcreteCFType<T, Ref>> downcast(wrapUnderGetRuleTFn: (CFTypeRef) -> T): T? =
        if (this.instanceOf<T>()) {
            run {
                val reference = T.Ref.fromVoidPtr(this.value)
                wrapUnderGetRuleTFn(reference)
            }
        } else {
            null
        }

    /**
     * Similar to [downcast], but consumes self and can thus avoid touching the retain count.
     *
     * [downcast]: #method.downcast
     */
    public open fun <Ref, T : ConcreteCFType<T, Ref>> downcastInto(wrapUnderCreateRuleTFn: (CFTypeRef) -> T): T? =
        if (this.instanceOf<T>()) {
            run {
                val reference = T.Ref.fromVoidPtr(this.value)
                forget(this)
                wrapUnderCreateRuleTFn(reference)
            }
        } else {
            null
        }

    /**
     * Formats the value using [CFCopyDescription].
     *
     * [CFCopyDescription]: https://developer.apple.com/documentation/corefoundation/1521252-cfcopydescription?language=objc
     */
    public open fun fmt(f: StringBuilder) {
        val desc = CFString.wrapUnderCreateRule(CFCopyDescription(this.value))
        desc.fmt(f)
    }

    public open fun clone(): CFType = TCFType.wrapUnderGetRule(this.value)

    public open fun eq(other: CFType): Boolean = CFEqual(this.asCftypeRef(), other.asCftypeRef()) != 0

    public override fun asConcreteTypeRef(): CFTypeRef = this.value

    public override fun asCftypeRef(): CFTypeRef = this.asConcreteTypeRef()

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFType(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public companion object {
        public fun wrapUnderGetRule(reference: CFTypeRef): CFType {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1: CFTypeRef = CFRetain(reference)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(obj: CFTypeRef): CFType {
            check(!obj.isNull()) { "Attempted to create a NULL object." }
            return CFType(obj)
        }

        public fun typeId(): CFTypeID {
            // Note(pcwalton): Is this right?
            return 0
        }
    }
}

public open class CFAllocator(
    public var value: CFAllocatorRef,
) : TCFType<CFAllocator, CFAllocatorRef>, ToVoid<CFAllocator>, ConcreteCFType<CFAllocator, Any>, AutoCloseable {
    public var field0: CFAllocatorRef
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

    public override fun asConcreteTypeRef(): CFAllocatorRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFAllocator = CFAllocator.wrapUnderGetRule(this.value)

    public open fun eq(other: CFAllocator): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFAllocator(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public companion object {
        public fun wrapUnderGetRule(reference: CFAllocatorRef): CFAllocator {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFAllocatorRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFAllocatorRef): CFAllocator {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFAllocator(reference)
        }

        public fun typeId(): CFTypeID = CFAllocatorGetTypeID()

        public fun new(context: CFAllocatorContext): CFAllocator =
            run {
                val allocatorRef = CFAllocatorCreate(kCFAllocatorDefault, context)
                TCFType.wrapUnderCreateRule(allocatorRef)
            }
    }
}

public fun CFAllocatorRef.toVoid(): ConstPtr = this.asVoidPtr()

/**
 * All Core Foundation types implement this trait. The associated type `Ref` specifies the
 * associated Core Foundation type: e.g. for `CFType` this is `CFTypeRef`; for `CFArray` this is
 * `CFArrayRef`.
 *
 * Most structs that implement this trait will do so via the [implTcftype] macro.
 *
 * [implTcftype]: ../macro.implTcftype.html
 */
public interface TCFType<T, Ref> {
    /**
     * Returns the object as its concrete `TypeRef`.
     */
    public fun asConcreteTypeRef(): Ref

    /**
     * Returns an instance of the object, wrapping the underlying `CFTypeRef` subclass. Use this
     * when following Core Foundation's "Create Rule". The reference count is *not* bumped.
     */
    public fun wrapUnderCreateRule(obj: Ref): T

    /**
     * Returns the type ID for this class.
     */
    public fun typeId(): CFTypeID

    /**
     * Returns the object as a wrapped `CFType`. The reference count is incremented by one.
     */
    public fun asCftype(): CFType

    /**
     * Returns the object as a wrapped `CFType`. Consumes self and avoids changing the reference
     * count.
     */
    public fun intoCftype(): CFType

    /**
     * Returns the object as a raw `CFTypeRef`. The reference count is not adjusted.
     */
    public fun asCftypeRef(): CFTypeRef

    /**
     * Returns an instance of the object, wrapping the underlying `CFTypeRef` subclass. Use this
     * when following Core Foundation's "Get Rule". The reference count *is* bumped.
     */
    public fun wrapUnderGetRule(reference: Ref): T

    /**
     * Returns the reference count of the object. It is unwise to do anything other than test
     * whether the return value of this method is greater than zero.
     */
    public fun retainCount(): CFIndex = CFGetRetainCount(this.asCftypeRef())

    /**
     * Returns the type ID of this object.
     */
    public fun typeOf(): CFTypeID = CFGetTypeID(this.asCftypeRef())

    /**
     * Writes a debugging version of this object on standard error.
     */
    public fun show() {
        CFShow(this.asCftypeRef())
    }

    /**
     * Returns `true` if this value is an instance of another type.
     */
    public fun <Ref, OtherCFType : TCFType<OtherCFType, Ref>> instanceOf(typeIdOtherCFTypeFn: () -> CFTypeID): Boolean = this.typeOf() == typeIdOtherCFTypeFn()
}

/**
 * A reference to an element inside a container
 */
public open class ItemRef<T>(
    public var field0: T,
    public var field1: Unit,
) {
    public open fun deref(): T = this.field0

    public open fun fmt(f: StringBuilder): Result<Unit, Unit> = this.field0.fmt(f)

    public open fun eq(other: ItemRef<T>): Boolean = this.field0.eq(other.field0)

    public companion object
}

/**
 * A reference to a mutable element inside a container
 */
public open class ItemMutRef<T>(
    public var field0: T,
    public var field1: Unit,
) {
    public open fun deref(): T = this.field0

    public open fun derefMut(): T = this.field0

    public open fun fmt(f: StringBuilder): Result<Unit, Unit> = this.field0.fmt(f)

    public open fun eq(other: ItemMutRef<T>): Boolean = this.field0.eq(other.field0)

    public companion object
}

/**
 * A trait describing how to convert from the stored `* cVoid` to the desired `T`
 */
public interface FromMutVoid<T> {
    public fun fromMutVoid(x: MutPtr): ItemMutRef<T>
}

public fun fromMutVoidUInt(x: MutPtr): ItemMutRef<UInt> = ItemMutRef(x.rawAddress.toUInt(), Unit)

public fun fromMutVoidConstPtrCVoid(x: MutPtr): ItemMutRef<ConstPtr> = ItemMutRef(x, Unit)

public fun <Ref, T : TCFType<T, Ref>> fromMutVoidT(x: MutPtr): ItemMutRef<T> = ItemMutRef(TCFType.wrapUnderCreateRule(T.Ref.fromVoidPtr(x)), Unit)

/**
 * A trait describing how to convert from the stored `* const cVoid` to the desired `T`
 */
public interface FromVoid<T> {
    public fun fromVoid(x: ConstPtr): ItemRef<T>
}

public fun fromVoidUInt(x: ConstPtr): ItemRef<UInt> {
    // Functions like CGFontCopyTableTags treat the void*'s as u32's
    // so we convert by casting directly
    return ItemRef(x.rawAddress.toUInt(), Unit)
}

public fun fromVoidConstPtrCVoid(x: ConstPtr): ItemRef<ConstPtr> = ItemRef(x, Unit)

public fun <Ref, T : TCFType<T, Ref>> fromVoidT(x: ConstPtr): ItemRef<T> = ItemRef(TCFType.wrapUnderCreateRule(T.Ref.fromVoidPtr(x)), Unit)

/**
 * A trait describing how to convert from the stored `* const cVoid` to the desired `T`
 */
public interface ToVoid<T> {
    public fun toVoid(): ConstPtr
}

public fun ConstPtr.toVoid(): ConstPtr = this

public fun CFTypeRef.toVoid(): ConstPtr = this.asVoidPtr()
