// port-lint: source src/string.rs
package io.github.kotlinmania.corefoundation.string

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFOptionFlags
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListClass
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListSubClass
import io.github.kotlinmania.corefoundation.propertylist.transferIntoCFPropertyList
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.corefoundationsys.base.CFComparisonResult
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public typealias CFStringEncoding = UInt

public val kCFStringEncodingMacRoman: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingMacRoman
public val kCFStringEncodingWindowsLatin1: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingWindowsLatin1
public val kCFStringEncodingISOLatin1: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingISOLatin1
public val kCFStringEncodingNextStepLatin: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingNextStepLatin
public val kCFStringEncodingASCII: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingASCII
public val kCFStringEncodingUnicode: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUnicode
public val kCFStringEncodingUTF8: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF8
public val kCFStringEncodingNonLossyASCII: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingNonLossyASCII
public val kCFStringEncodingUTF16: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF16
public val kCFStringEncodingUTF16BE: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF16BE
public val kCFStringEncodingUTF16LE: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF16LE
public val kCFStringEncodingUTF32: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF32
public val kCFStringEncodingUTF32BE: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF32BE
public val kCFStringEncodingUTF32LE: CFStringEncoding =
    io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF32LE

public class CFStringRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFStringRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFStringRef = CFStringRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFStringRef = CFStringRef(ptr.rawAddress)
    }
}

public fun CFStringGetTypeID(): CFTypeID = CfNative.cfStringGetTypeID()

public class CFStringFromStrResult(
    public val value: CFString,
) {
    public val isOk: Boolean
        get() = true

    public fun unwrap(): CFString = value
}

/**
 * An immutable Core Foundation string in one of a variety of encodings.
 */
public class CFString internal constructor(
    private val ref: CFStringRef,
    owned: Boolean = true,
) : ConcreteCFType<CFStringRef>,
    CFPropertyListSubClass<CFStringRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFStringRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFStringRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): io.github.kotlinmania.corefoundation.propertylist.CFPropertyList =
        transferIntoCFPropertyList(owner)

    public fun clone(): CFString = wrapUnderGetRule(ref)

    public fun charLen(): CFIndex = CfNative.cfStringGetLength(ref.rawPtr)

    public fun compare(other: CFString, options: CFOptionFlags = 0uL): CFComparisonResult {
        val raw = CfNative.cfStringCompare(ref.rawPtr, other.ref.rawPtr, options)
        return when {
            raw < 0L -> CFComparisonResult.LessThan
            raw > 0L -> CFComparisonResult.GreaterThan
            else -> CFComparisonResult.EqualTo
        }
    }

    public fun eq(other: CFString): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    public fun eq(other: String): Boolean {
        val temp = new(other)
        val same = eq(temp)
        temp.drop()
        return same
    }

    public fun debugString(): String = "\"${toString()}\""

    override fun equals(other: Any?): Boolean =
        when (other) {
            is CFString -> CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)
            else -> false
        }

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = CfNative.cfStringToKotlinString(ref.rawPtr)

    public fun intoString(): String = toString()

    public companion object : CFPropertyListClass<CFString, CFStringRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFString::class,
                this,
            ) { ptr -> CFString(CFStringRef(ptr.rawAddress), owned = false) }
            io.github.kotlinmania.corefoundation.propertylist.CFPropertyListRegistry.register(
                CFString::class,
                this,
            )
        }

        public override fun typeId(): CFTypeID = CfNative.cfStringGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFStringRef = CFStringRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFStringRef): CFString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFString(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFStringRef): CFString {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFString(CFStringRef(retained), owned = true)
        }

        public fun new(string: String): CFString {
            val bytes = string.encodeToByteArray()
            val raw = CfNative.cfStringCreateWithBytes(bytes, kCFStringEncodingUTF8, false)
            return wrapUnderCreateRule(CFStringRef(raw))
        }

        public fun fromStaticString(string: String): CFString = new(string)

        public fun from(string: String): CFString = new(string)

        public fun fromStr(string: String): CFStringFromStrResult = CFStringFromStrResult(new(string))

        internal fun borrowFromVoid(ptr: ConstPtr): CFString = CFString(CFStringRef(ptr.rawAddress), owned = false)
    }
}

public fun String.toCFString(): CFString = CFString.new(this)

public fun String.eq(other: CFString): Boolean = other.eq(this)
