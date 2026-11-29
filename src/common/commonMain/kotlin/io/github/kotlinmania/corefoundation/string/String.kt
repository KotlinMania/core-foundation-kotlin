// port-lint: source string.rs
package io.github.kotlinmania.corefoundation.string

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundationsys.base.Boolean
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorNull
import io.github.kotlinmania.rustlang.alloc.borrow.Cow
import io.github.kotlinmania.rustlang.core.ffi.cstr.CStr
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.str.asPtr

// Immutable strings.

public typealias Ref = CFStringRef

/**
 * An immutable string in one of a variety of encodings.
 */
public open class CFString(
    public var value: CFStringRef,
) : TCFType<CFString, CFStringRef>, ToVoid<CFString>, ConcreteCFType<CFString, Any>, FromStr<Unit>, AutoCloseable {
    public var field0: CFStringRef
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

    public override fun asConcreteTypeRef(): CFStringRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFString = CFString.wrapUnderGetRule(this.value)

    public open fun eq(other: CFString): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFString(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(fmt: StringBuilder) {
        fmt.append(Cow.from(this))
    }

    public open fun fmtDebug(f: StringBuilder) {
        f.append("\"${this}\"")
    }

    /**
     * Returns the number of characters in the string.
     */
    public open fun charLen(): CFIndex = CFStringGetLength(this.value)

    public open fun eq(other: String): Boolean =
        run {
            val temp = CFStringCreateWithBytesNoCopy(kCFAllocatorDefault, other.asPtr(), other.length.toCfindex(), kCFStringEncodingUTF8, ((false as Any?) as Boolean), kCFAllocatorNull)
            this.eq(CFString.wrapUnderCreateRule(temp))
        }

    public open fun eqString(other: String): Boolean = this.eq(other)

    public companion object {
        public fun wrapUnderGetRule(reference: CFStringRef): CFString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFStringRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFStringRef): CFString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFString(reference)
        }

        public fun typeId(): CFTypeID = CFStringGetTypeID()

        /**
         * See also [CFString.new] for a variant of this which does not return a `Result`.
         */
        public fun fromStr(string: String): Result<CFString, Unit> = Result.Ok<CFString, Unit>(CFString.new(string))

        public fun from(string: String): CFString = CFString.new(string)

        /**
         * Creates a new `CFString` instance from a Rust string.
         */
        public fun new(string: String): CFString =
            run {
                val stringRef = CFStringCreateWithBytes(kCFAllocatorDefault, string.asPtr(), string.length.toCfindex(), kCFStringEncodingUTF8, ((false as Any?) as Boolean))
                CFString.wrapUnderCreateRule(stringRef)
            }

        /**
         * Like `CFString.new`, but references a string that can be used as a backing store
         * by virtue of being statically allocated.
         */
        public fun fromStaticString(string: String): CFString =
            run {
                val stringRef = CFStringCreateWithBytesNoCopy(kCFAllocatorDefault, string.asPtr(), string.length.toCfindex(), kCFStringEncodingUTF8, ((false as Any?) as Boolean), kCFAllocatorNull)
                TCFType.wrapUnderCreateRule(stringRef)
            }
    }
}

public fun CFStringRef.toVoid(): ConstPtr = this.asVoidPtr()

public fun String.Companion.from(cfStr: CFString): String =
    run {
        // Do this without allocating if we can get away with it
        val cString = CFStringGetCStringPtr(cfStr.value, kCFStringEncodingUTF8)
        if (!cString.isNull()) {
            val cStr = CStr.fromPtr(cString)
            String.fromUtf8Unchecked(cStr.toBytes())
        } else {
            val charLen = cfStr.charLen()
            // First, ask how big the buffer ought to be.
            val bytesRequired: CFIndex = 0
            CFStringGetBytes(cfStr.value, CFRange(location = 0, length = charLen), kCFStringEncodingUTF8, 0, ((false as Any?) as Boolean), MutPtr(0L), 0, bytesRequired)
            // Then, allocate the buffer and actually copy.
            val buffer = MutableList(bytesRequired.toInt()) { 0u.toUByte() }
            val bytesUsed: CFIndex = 0
            val charsWritten = CFStringGetBytes(cfStr.value, CFRange(location = 0, length = charLen), kCFStringEncodingUTF8, 0, ((false as Any?) as Boolean), buffer.asMutPtr(), buffer.size.toCfindex(), bytesUsed)
            check(charsWritten == charLen)
            // This is dangerous; we over-allocate and null-terminate the string (during
            // initialization).
            check(bytesUsed == buffer.size.toCfindex())
            String.fromUtf8Unchecked(buffer)
        }
    }

public fun String.eq(other: CFString): Boolean = other.eq(this)

public fun String.eqCFString(other: CFString): Boolean = other.eq(this)
