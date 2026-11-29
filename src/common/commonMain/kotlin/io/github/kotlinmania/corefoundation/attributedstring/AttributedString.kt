// port-lint: source attributed_string.rs
package io.github.kotlinmania.corefoundation.attributedstring

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFStringRef
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.cell.Ref
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull

public open class CFAttributedString(
    public var value: CFAttributedStringRef,
) : TCFType<CFAttributedString, CFAttributedStringRef>, ToVoid<CFAttributedString>, ConcreteCFType<CFAttributedString, Any>, AutoCloseable {
    public var field0: CFAttributedStringRef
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

    public override fun asConcreteTypeRef(): CFAttributedStringRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFAttributedString = CFAttributedString.wrapUnderGetRule(this.value)

    public open fun eq(other: CFAttributedString): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFAttributedString(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun charLen(): CFIndex = CFAttributedStringGetLength(this.value)

    public companion object {
        public fun wrapUnderGetRule(reference: CFAttributedStringRef): CFAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFAttributedStringRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFAttributedStringRef): CFAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFAttributedString(reference)
        }

        public fun typeId(): CFTypeID = CFAttributedStringGetTypeID()

        public fun new(string: CFString): CFAttributedString =
            run {
                val astrRef = CFAttributedStringCreate(kCFAllocatorDefault, string.asConcreteTypeRef(), ConstPtr(0L))
                CFAttributedString.wrapUnderCreateRule(astrRef)
            }
    }
}

public fun CFAttributedStringRef.toVoid(): ConstPtr = this.asVoidPtr()

public open class CFMutableAttributedString(
    public var value: CFMutableAttributedStringRef,
) : TCFType<CFMutableAttributedString, CFMutableAttributedStringRef>, ToVoid<CFMutableAttributedString>, ConcreteCFType<CFMutableAttributedString, Any>, AutoCloseable {
    public var field0: CFMutableAttributedStringRef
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

    public override fun asConcreteTypeRef(): CFMutableAttributedStringRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFMutableAttributedString = CFMutableAttributedString.wrapUnderGetRule(this.value)

    public open fun eq(other: CFMutableAttributedString): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFMutableAttributedString(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun charLen(): CFIndex = CFAttributedStringGetLength(this.value)

    public open fun replaceStr(string: CFString, range: CFRange) {
        run {
            CFAttributedStringReplaceString(this.value, range, string.asConcreteTypeRef())
        }
    }

    public open fun <Ref, T : TCFType<T, Ref>> setAttribute(range: CFRange, name: CFStringRef, value: T) {
        run {
            CFAttributedStringSetAttribute(this.value, range, name, value.asCftypeRef())
        }
    }

    public companion object {
        public fun wrapUnderGetRule(reference: CFMutableAttributedStringRef): CFMutableAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFMutableAttributedStringRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFMutableAttributedStringRef): CFMutableAttributedString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFMutableAttributedString(reference)
        }

        public fun typeId(): CFTypeID = CFAttributedStringGetTypeID()

        public fun new(): CFMutableAttributedString =
            run {
                val astrRef = CFAttributedStringCreateMutable(kCFAllocatorDefault, 0)
                CFMutableAttributedString.wrapUnderCreateRule(astrRef)
            }

        public fun default(): CFMutableAttributedString = CFMutableAttributedString.new()
    }
}

public fun CFMutableAttributedStringRef.toVoid(): ConstPtr = this.asVoidPtr()
