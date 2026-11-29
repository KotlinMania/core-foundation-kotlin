package io.github.kotlinmania.corefoundation

private const val DECLARE_TCF_TYPE_TEMPLATE: String = "declareTcftype(\$() * \$ty<>, \$raw);"

private const val DECLARE_TCF_TYPE_TEMPLATE_1: String = "\$() * public class \$ty<\$(\$p \$(: \$bound) *), * >(\$raw, \$(.std.marker.PhantomData<\$p>), *); class<\$(\$p \$(: \$bound) *), * > Drop forLoop \$ty<\$(\$p), * > { fun drop(this) { import base.TCFType; unsafe { base.CFRelease(this.asCftypeRef()) } } }"

private const val IMPL_TCF_TYPE_TEMPLATE: String = "implTcftype(\$ty<>, \$tyRef, \$tyId); unsafe class ConcreteCFType forLoop \$ty {}"

private const val IMPL_TCF_TYPE_TEMPLATE_1: String = "class<\$(\$p \$(: \$bound) *), * > base.TCFType forLoop \$ty<\$(\$p), * > { type Ref = \$tyRef; fun asConcreteTypeRef(this) -> \$tyRef { this.0 } unsafe fun wrapUnderGetRule(reference: \$tyRef) -> Self { assert(!reference.isNull(), \"Attempted to create a NULL object.\"); val reference = base.CFRetain(reference asTarget * const.core.ffi.cVoid) asTarget \$tyRef; base.TCFType.wrapUnderCreateRule(reference) } fun asCftypeRef(this) -> base.CFTypeRef { this.asConcreteTypeRef() asTarget base.CFTypeRef } unsafe fun wrapUnderCreateRule(reference: \$tyRef) -> Self { assert(!reference.isNull(), \"Attempted to create a NULL object.\"); \$ty(reference \$(, implTcftype(@Phantom \$p)) *) } fun typeId() -> base.CFTypeID { unsafe { \$tyId() } } } class<\$(\$p \$(: \$bound) *), * > Clone forLoop \$ty<\$(\$p), * > { fun clone(this) -> Self { import base.TCFType; unsafe { \$ty.wrapUnderGetRule(this.0) } } } class<\$(\$p \$(: \$bound) *), * > PartialEq forLoop \$ty<\$(\$p), * > { fun eq(this, other: Self) -> bool { import base.TCFType; this.asCftype().eq(other.asCftype()) } } class<\$(\$p \$(: \$bound) *), * > Eq forLoop \$ty<\$(\$p), * > {} unsafe class<\$(\$p \$(: \$bound) *), * > base.ToVoid<\$ty<\$(\$p), * >> forLoop & \$ty<\$(\$p), * > { fun toVoid(this) -> * const.core.ffi.cVoid { import base.{ TCFType, TCFTypeRef }; this.asConcreteTypeRef().asVoidPtr() } } unsafe class<\$(\$p \$(: \$bound) *), * > base.ToVoid<\$ty<\$(\$p), * >> forLoop \$ty<\$(\$p), * > { fun toVoid(this) -> * const.core.ffi.cVoid { import base.{ TCFType, TCFTypeRef }; this.asConcreteTypeRef().asVoidPtr() } } unsafe class<\$(\$p \$(: \$bound) *), * > base.ToVoid<\$ty<\$(\$p), * >> forLoop \$tyRef { fun toVoid(this) -> * const.core.ffi.cVoid { import base.TCFTypeRef; this.asVoidPtr() } }"

private const val IMPL_TCF_TYPE_TEMPLATE_2: String = ".std.marker.PhantomData"

private const val IMPL_CF_TYPE_DESCRIPTION_TEMPLATE: String = "implCftypeDescription(\$ty<>);"

private const val IMPL_CF_TYPE_DESCRIPTION_TEMPLATE_1: String = "class<\$(\$p \$(: \$bound) *), * >.std.fmt.Debug forLoop \$ty<\$(\$p), * > { fun fmt(this, f:.std.fmt.Formatter) ->.std.fmt.Result { import base.TCFType; this.asCftype().fmt(f) } }"

private const val IMPL_CF_COMPARISON_TEMPLATE: String = "implCfcomparison(\$ty<>, \$compare);"

private const val IMPL_CF_COMPARISON_TEMPLATE_1: String = "class<\$(\$p \$(: \$bound) *), * > PartialOrd forLoop \$ty<\$(\$p), * > { fun partialCmp(this, other: \$ty<\$(\$p), * >) -> Option<.std.cmp.Ordering> { unsafe { Some(\$compare(this.asConcreteTypeRef(), other.asConcreteTypeRef(),.std.ptr.nullMut(),).into(),) } } } class<\$(\$p \$(: \$bound) *), * > Ord forLoop \$ty<\$(\$p), * > { fun cmp(this, other: \$ty<\$(\$p), * >) ->.std.cmp.Ordering { this.partialCmp(other).unwrap() } }"

/**
 * Declare a Rust type that wraps an underlying CoreFoundation type.
 *
 * This will provide an implementation of `Drop` using [CFRelease].
 * The type must have an implementation of the [TCFType] trait, usually
 * provided using the [implTcftype] macro.
 *
 * ```kotlin
 * import corefoundation.base.CFTypeID
 * import corefoundation.declareTcftype
 * import corefoundation.implTcftype
 *
 * public typealias ShrubberyRef = ConstPtr
 *
 * public fun doctestEntry() {
 *     // We need a function that returns the `CFTypeID`.
 *     fun shrubberyGetTypeID(): CFTypeID = doctestEntryExternShrubberyGetTypeID()
 *     open class Shrubbery
 *     // The ref type must be a pointer to the underlying struct.
 *     declareTcftype(Shrubbery, ShrubberyRef)
 *     implTcftype(Shrubbery, ShrubberyRef, ShrubberyGetTypeID)
 * }
 *
 * internal expect fun doctestEntryExternShrubberyGetTypeID(): CFTypeID
 * ```
 *
 * [CFRelease]: https://developer.apple.com/documentation/corefoundation/1521153-cfrelease
 * [TCFType]: base/trait.TCFType.html
 * [implTcftype]: macro.implTcftype.html
 */

public fun declareTcftype(doc: String = "", ty: String = "", raw: String = "", p: String = "", bound: String = "", clause: String = ""): String =
    when {
        clause == "# < >" && doc.isNotEmpty() && ty.isNotEmpty() && p.isNotEmpty() && bound.isNotEmpty() && raw.isNotEmpty() -> arrayOf("\$ty" to ty, "\$p" to p, "\$bound" to bound, "\$raw" to raw).fold(DECLARE_TCF_TYPE_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "#" && doc.isNotEmpty() && ty.isNotEmpty() && raw.isNotEmpty() -> arrayOf("\$ty" to ty, "\$raw" to raw).fold(DECLARE_TCF_TYPE_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }

/**
 * Provide an implementation of the [TCFType] trait for the Rust
 * wrapper type around an underlying CoreFoundation type.
 *
 * See [declareTcftype] for details.
 *
 * [declareTcftype]: macro.declareTcftype.html
 * [TCFType]: base/trait.TCFType.html
 */

public fun implTcftype(ty: String = "", tyRef: String = "", tyId: String = "", p: String = "", bound: String = "", x: String = "", clause: String = ""): String =
    when {
        clause == "< >" && ty.isNotEmpty() && p.isNotEmpty() && bound.isNotEmpty() && tyRef.isNotEmpty() && tyId.isNotEmpty() -> arrayOf("\$ty" to ty, "\$p" to p, "\$bound" to bound, "\$tyRef" to tyRef, "\$tyId" to tyId).fold(IMPL_TCF_TYPE_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "@Phantom" && x.isNotEmpty() -> IMPL_TCF_TYPE_TEMPLATE_2
        ty.isNotEmpty() && tyRef.isNotEmpty() && tyId.isNotEmpty() -> arrayOf("\$ty" to ty, "\$tyRef" to tyRef, "\$tyId" to tyId).fold(IMPL_TCF_TYPE_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }

/**
 * Implement `std.fmt.Debug` for the given type.
 *
 * This will invoke the implementation of `Debug` for [CFType]
 * which invokes [CFCopyDescription].
 *
 * The type must have an implementation of the [TCFType] trait, usually
 * provided using the [implTcftype] macro.
 *
 * [CFType]: base/struct.CFType.html#impl-Debug
 * [CFCopyDescription]: https://developer.apple.com/documentation/corefoundation/1521252-cfcopydescription?language=objc
 * [TCFType]: base/trait.TCFType.html
 * [implTcftype]: macro.implTcftype.html
 */

public fun implCftypeDescription(ty: String = "", p: String = "", bound: String = "", clause: String = ""): String =
    when {
        clause == "< >" && ty.isNotEmpty() && p.isNotEmpty() && bound.isNotEmpty() -> arrayOf("\$ty" to ty, "\$p" to p, "\$bound" to bound).fold(IMPL_CF_TYPE_DESCRIPTION_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        ty.isNotEmpty() -> IMPL_CF_TYPE_DESCRIPTION_TEMPLATE.replace("\$ty", ty)
        else -> ""
    }

public fun implCfcomparison(ty: String = "", compare: String = "", p: String = "", bound: String = "", clause: String = ""): String =
    when {
        clause == "< >" && ty.isNotEmpty() && p.isNotEmpty() && bound.isNotEmpty() && compare.isNotEmpty() -> arrayOf("\$ty" to ty, "\$p" to p, "\$bound" to bound, "\$compare" to compare).fold(IMPL_CF_COMPARISON_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        ty.isNotEmpty() && compare.isNotEmpty() -> arrayOf("\$ty" to ty, "\$compare" to compare).fold(IMPL_CF_COMPARISON_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }
