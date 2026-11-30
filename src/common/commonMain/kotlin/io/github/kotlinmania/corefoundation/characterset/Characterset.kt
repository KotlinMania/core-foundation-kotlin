// port-lint: source src/characterset.rs
package io.github.kotlinmania.corefoundation.characterset

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.corefoundationsys.base.CFRange
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public typealias CFCharacterSetPredefinedSet = CFIndex

public val kCFCharacterSetControl: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetControl
        .toLong()
public val kCFCharacterSetWhitespace: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetWhitespace
        .toLong()
public val kCFCharacterSetWhitespaceAndNewline: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetWhitespaceAndNewline
        .toLong()
public val kCFCharacterSetDecimalDigit: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetDecimalDigit
        .toLong()
public val kCFCharacterSetLetter: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetLetter
        .toLong()
public val kCFCharacterSetLowercaseLetter: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetLowercaseLetter
        .toLong()
public val kCFCharacterSetUppercaseLetter: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetUppercaseLetter
        .toLong()
public val kCFCharacterSetNonBase: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetNonBase
        .toLong()
public val kCFCharacterSetDecomposable: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetDecomposable
        .toLong()
public val kCFCharacterSetAlphaNumeric: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetAlphaNumeric
        .toLong()
public val kCFCharacterSetPunctuation: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetPunctuation
        .toLong()
public val kCFCharacterSetCapitalizedLetter: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetCapitalizedLetter
        .toLong()
public val kCFCharacterSetSymbol: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetSymbol
        .toLong()
public val kCFCharacterSetNewline: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetNewline
        .toLong()
public val kCFCharacterSetIllegal: CFCharacterSetPredefinedSet =
    io.github.kotlinmania.corefoundationsys.characterset.kCFCharacterSetIllegal
        .toLong()

public class CFCharacterSetRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFCharacterSetRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFCharacterSetRef = CFCharacterSetRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFCharacterSetRef = CFCharacterSetRef(ptr.rawAddress)
    }
}

public fun CFCharacterSetGetTypeID(): CFTypeID = CfNative.cfCharacterSetGetTypeID()

/**
 * An immutable set of Unicode characters.
 */
public class CFCharacterSet internal constructor(
    private val ref: CFCharacterSetRef,
    owned: Boolean = true,
) : ConcreteCFType<CFCharacterSetRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFCharacterSetRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFCharacterSetRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFCharacterSet = wrapUnderGetRule(ref)

    public fun containsCodePoint(codePoint: UInt): Boolean =
        CfNative.cfCharacterSetIsLongCharacterMember(ref.rawPtr, codePoint)

    public fun containsChar(ch: Char): Boolean =
        CfNative.cfCharacterSetIsLongCharacterMember(ref.rawPtr, ch.code.toUInt())

    public fun eq(other: CFCharacterSet): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFCharacterSet && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFCharacterSet, CFCharacterSetRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFCharacterSet::class,
                this,
            ) { ptr -> CFCharacterSet(CFCharacterSetRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfCharacterSetGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFCharacterSetRef =
            CFCharacterSetRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFCharacterSetRef): CFCharacterSet {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFCharacterSet(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFCharacterSetRef): CFCharacterSet {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFCharacterSet(CFCharacterSetRef(retained), owned = true)
        }

        public fun predefined(setIdentifier: CFCharacterSetPredefinedSet): CFCharacterSet =
            wrapUnderGetRule(CFCharacterSetRef(CfNative.cfCharacterSetGetPredefined(setIdentifier)))

        public fun withCharactersInRange(range: CFRange): CFCharacterSet =
            wrapUnderCreateRule(
                CFCharacterSetRef(
                    CfNative.cfCharacterSetCreateWithCharactersInRange(
                        range.location.toLong(),
                        range.length.toLong(),
                    ),
                ),
            )

        public fun withCharactersInString(characters: CFString): CFCharacterSet =
            wrapUnderCreateRule(
                CFCharacterSetRef(
                    CfNative.cfCharacterSetCreateWithCharactersInString(characters.asConcreteTypeRef().rawPtr),
                ),
            )
    }
}
