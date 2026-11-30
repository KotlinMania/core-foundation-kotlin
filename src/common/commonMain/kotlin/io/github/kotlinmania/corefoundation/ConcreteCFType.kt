package io.github.kotlinmania.corefoundation

import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

/**
 * Marker interface for concrete (unparameterized or void-erased) Core Foundation wrapper types
 * that support safe runtime [io.github.kotlinmania.corefoundation.base.CFType.downcast].
 */
public interface ConcreteCFType<Ref : TCFTypeRef> : TCFType<Ref>

/**
 * Type-level descriptor implemented by each Core Foundation wrapper's companion object,
 * providing static [typeId], [wrapUnderCreateRule], [wrapUnderGetRule], and [refFromVoidPtr].
 */
public interface TCFTypeClass<T : Any, Ref : TCFTypeRef> {
    public fun typeId(): CFTypeID

    public fun refFromVoidPtr(ptr: ConstPtr): Ref

    public fun wrapUnderCreateRule(reference: Ref): T

    public fun wrapUnderGetRule(reference: Ref): T
}

/**
 * Type-level descriptor for concrete Core Foundation types eligible for `CFType.downcast`.
 */
public interface ConcreteCFTypeClass<T : Any, Ref : TCFTypeRef> : TCFTypeClass<T, Ref>
