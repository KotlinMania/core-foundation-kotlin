// port-lint: source propertylist.rs
package io.github.kotlinmania.corefoundation.propertylist

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.data.CFData
import io.github.kotlinmania.corefoundation.error.CFError
import io.github.kotlinmania.corefoundationsys.base.CFGetRetainCount
import io.github.kotlinmania.corefoundationsys.base.CFGetTypeID
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.CFRetain
import io.github.kotlinmania.corefoundationsys.base.CFShow
import io.github.kotlinmania.corefoundationsys.base.CFTypeID
import io.github.kotlinmania.corefoundationsys.base.CFTypeRef
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.corefoundationsys.error.CFErrorRef
import io.github.kotlinmania.rustlang.core.cell.Ref
import io.github.kotlinmania.rustlang.core.mem.forget
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.result.Result

// Core Foundation property lists

public fun createWithData(data: CFData, options: CFPropertyListMutabilityOptions): Result<Pair<ConstPtr, CFPropertyListFormat>, CFError> =
    run {
        val error: CFErrorRef = MutPtr(0L)
        val format: CFPropertyListFormat = 0
        val propertyList = CFPropertyListCreateWithData(kCFAllocatorDefault, data.asConcreteTypeRef(), options, format, error)
        if (propertyList.isNull()) {
            Result.Err<Pair<ConstPtr, CFPropertyListFormat>, CFError>(TCFType.wrapUnderCreateRule(error))
        } else {
            Result.Ok<Pair<ConstPtr, CFPropertyListFormat>, CFError>(Pair(propertyList, format))
        }
    }

public fun createData(propertyList: ConstPtr, format: CFPropertyListFormat): Result<CFData, CFError> =
    run {
        val error: CFErrorRef = MutPtr(0L)
        val dataRef = CFPropertyListCreateData(kCFAllocatorDefault, propertyList, format, 0, error)
        if (dataRef.isNull()) {
            Result.Err<CFData, CFError>(TCFType.wrapUnderCreateRule(error))
        } else {
            Result.Ok<CFData, CFError>(TCFType.wrapUnderCreateRule(dataRef))
        }
    }

/**
 * Trait for all subclasses of [CFPropertyList].
 *
 * [CFPropertyList]: struct.CFPropertyList.html
 */
public interface CFPropertyListSubClass<T, Ref> : TCFType<T, Ref> {
    /**
     * Create an instance of the superclass type [CFPropertyList] for this instance.
     *
     * [CFPropertyList]: struct.CFPropertyList.html
     */
    public fun toCfpropertyList(): CFPropertyList = CFPropertyList.wrapUnderGetRule(this.asConcreteTypeRef().asVoidPtr())

    /**
     * Equal to [toCfpropertyList], but consumes self and avoids changing the reference count.
     *
     * [toCfpropertyList]: #method.toCfpropertyList
     */
    public fun intoCfpropertyList(): CFPropertyList {
        val reference = this.asConcreteTypeRef().asVoidPtr()
        forget(this)
        return CFPropertyList.wrapUnderCreateRule(reference)
    }
}

/**
 * A CFPropertyList struct. This is superclass to [CFData], [CFString], [CFArray],
 * [CFDictionary], [CFDate], [CFBoolean], and [CFNumber].
 *
 * This superclass type does not have its own `CFTypeID`, instead each instance has the `CFTypeID`
 * of the subclass it is an instance of. Thus, this type cannot implement the [TCFType] trait,
 * since it cannot implement the static [TCFType.typeId] method.
 *
 * [CFData]: ../data/struct.CFData.html
 * [CFString]: ../string/struct.CFString.html
 * [CFArray]: ../array/struct.CFArray.html
 * [CFDictionary]: ../dictionary/struct.CFDictionary.html
 * [CFDate]: ../date/struct.CFDate.html
 * [CFBoolean]: ../boolean/struct.CFBoolean.html
 * [CFNumber]: ../number/struct.CFNumber.html
 * [TCFType]: ../base/trait.TCFType.html
 * [TCFType.typeId]: ../base/trait.TCFType.html#method.typeOf
 */
public open class CFPropertyList(
    public var value: CFPropertyListRef,
) : AutoCloseable {
    public var field0: CFPropertyListRef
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

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    public open fun asConcreteTypeRef(): CFPropertyListRef = this.value

    public open fun asCftype(): CFType = CFType.wrapUnderGetRule(this.asCftypeRef())

    public open fun intoCftype(): CFType {
        val reference = this.asCftypeRef()
        forget(this)
        return TCFType.wrapUnderCreateRule(reference)
    }

    public open fun asCftypeRef(): CFTypeRef = this.asConcreteTypeRef()

    /**
     * Returns the reference count of the object. It is unwise to do anything other than test
     * whether the return value of this method is greater than zero.
     */
    public open fun retainCount(): CFIndex = CFGetRetainCount(this.asCftypeRef())

    /**
     * Returns the type ID of this object. Will be one of `CFData`, `CFString`, `CFArray`,
     * `CFDictionary`, `CFDate`, `CFBoolean`, or `CFNumber`.
     */
    public open fun typeOf(): CFTypeID = CFGetTypeID(this.asCftypeRef())

    /**
     * Writes a debugging version of this object on standard error.
     */
    public open fun show() {
        CFShow(this.asCftypeRef())
    }

    /**
     * Returns `true` if this value is an instance of another type.
     */
    public open fun <Ref, OtherCFType : TCFType<OtherCFType, Ref>> instanceOf(typeIdOtherCFTypeFn: () -> CFTypeID): Boolean = this.typeOf() == typeIdOtherCFTypeFn()

    public open fun clone(): CFPropertyList = CFPropertyList.wrapUnderGetRule(this.value)

    public open fun eq(other: CFPropertyList): Boolean = this.asCftype().eq(other.asCftype())

    /**
     * Try to downcast the [CFPropertyList] to a subclass. Checking if the instance is the
     * correct subclass happens at runtime and `None` is returned if it is not the correct type.
     * Works similar to [Box.downcast] and [CFType.downcast].
     *
     * # Examples
     *
     * ```kotlin
     * // Create a string.
     * val string: CFString = CFString.fromStaticString("FooBar")
     * // Cast it up to a property list.
     * val propertylist: CFPropertyList = string.toCfpropertyList()
     * // Cast it down again.
     * check(propertylist.downcast<CFString>().unwrap().toString() == "FooBar")
     * ```
     *
     * [CFPropertyList]: struct.CFPropertyList.html
     * [Box.downcast]: https://doc.rust-lang.org/std/boxed/struct.Holder.html#method.downcast
     */
    public open fun <Ref, T : CFPropertyListSubClass<T, Ref>> downcast(wrapUnderGetRuleTFn: (Ref) -> T): T? =
        if (this.instanceOf<T>()) {
            run {
                val subclassRef = T.Ref.fromVoidPtr(this.value)
                wrapUnderGetRuleTFn(subclassRef)
            }
        } else {
            null
        }

    /**
     * Similar to [downcast], but consumes self and can thus avoid touching the retain count.
     *
     * [downcast]: #method.downcast
     */
    public open fun <Ref, T : CFPropertyListSubClass<T, Ref>> downcastInto(wrapUnderCreateRuleTFn: (Ref) -> T): T? =
        if (this.instanceOf<T>()) {
            run {
                val subclassRef = T.Ref.fromVoidPtr(this.value)
                forget(this)
                wrapUnderCreateRuleTFn(subclassRef)
            }
        } else {
            null
        }

    public companion object {
        public fun wrapUnderGetRule(reference: CFPropertyListRef): CFPropertyList {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = CFRetain(reference)
            return CFPropertyList(reference1)
        }

        public fun wrapUnderCreateRule(obj: CFPropertyListRef): CFPropertyList {
            check(!obj.isNull()) { "Attempted to create a NULL object." }
            return CFPropertyList(obj)
        }
    }
}
