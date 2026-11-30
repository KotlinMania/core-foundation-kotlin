// port-lint: tests tests/use_macro_outside_crate.rs
package io.github.kotlinmania.corefoundation.usemacrooutsidecrate

import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.base.downcast
import io.github.kotlinmania.corefoundation.declareTcftype
import io.github.kotlinmania.corefoundation.implCfcomparison
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.implTcftype
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.CFComparisonResult
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CFFooBarRef(
    override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    companion object {
        fun fromVoidPtr(ptr: ConstPtr): CFFooBarRef = CFFooBarRef(ptr.rawAddress)
    }
}

private fun cfFooBarGetTypeID(): CFTypeID = CFString.typeId()

private fun fakeCompare(
    thisRef: CFFooBarRef,
    otherRef: CFFooBarRef,
    context: MutPtr,
): CFComparisonResult {
    val lhs =
        CFString.wrapUnderGetRule(
            io.github.kotlinmania.corefoundation.string
                .CFStringRef(thisRef.rawPtr),
        )
    val rhs =
        CFString.wrapUnderGetRule(
            io.github.kotlinmania.corefoundation.string
                .CFStringRef(otherRef.rawPtr),
        )
    val cmp = lhs.compare(rhs)
    lhs.drop()
    rhs.drop()
    return cmp
}

class CFFooBar private constructor(
    private val ref: CFFooBarRef,
    owned: Boolean = true,
) : ConcreteCFType<CFFooBarRef> {
    private val owner: TCFTypeOwner = declareTcftype(ref.rawPtr, owned)

    fun drop() {
        owner.releaseNow()
    }

    override fun asConcreteTypeRef(): CFFooBarRef = ref

    override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    override fun intoCftype(): CFType {
        owner.disarm()
        return CFType.wrapUnderCreateRule(CFTypeRef(ref.rawPtr))
    }

    fun cmp(other: CFFooBar): Ordering = implCfcomparison(this, other, ::fakeCompare)

    override fun toString(): String = implCftypeDescription(this)

    companion object : ConcreteCFTypeClass<CFFooBar, CFFooBarRef> by implTcftype(
        kClass = CFFooBar::class,
        typeIdProvider = ::cfFooBarGetTypeID,
        refFactory = CFFooBarRef::fromVoidPtr,
        createWrapper = { CFFooBar(it, owned = true) },
        borrowWrapper = { CFFooBar(CFFooBarRef.fromVoidPtr(it), owned = false) },
    )
}

class CFGenericFooBar<T>(
    private val ref: CFFooBarRef,
    owned: Boolean = true,
) : TCFType<CFFooBarRef> {
    private val owner: TCFTypeOwner = declareTcftype(ref.rawPtr, owned)

    fun drop() {
        owner.releaseNow()
    }

    override fun asConcreteTypeRef(): CFFooBarRef = ref

    override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    override fun intoCftype(): CFType {
        owner.disarm()
        return CFType.wrapUnderCreateRule(CFTypeRef(ref.rawPtr))
    }

    fun cmp(other: CFGenericFooBar<T>): Ordering = implCfcomparison(this, other, ::fakeCompare)

    override fun toString(): String = implCftypeDescription(this)
}

class UseMacroOutsideCrateTest {
    @Test
    fun customExternalTypesSupportTcftypeDescriptionAndComparison() {
        val s1 = CFString.new("alpha")
        val s2 = CFString.new("beta")

        val fb1 = CFFooBar.wrapUnderGetRule(CFFooBarRef(s1.asConcreteTypeRef().rawPtr))
        val fb2 = CFFooBar.wrapUnderGetRule(CFFooBarRef(s2.asConcreteTypeRef().rawPtr))

        assertEquals(Ordering.Less, fb1.cmp(fb2))
        assertEquals(Ordering.Greater, fb2.cmp(fb1))
        assertEquals(Ordering.Equal, fb1.cmp(fb1))
        assertTrue(fb1.toString().contains("alpha"))

        val asAny = fb1.asCftype()
        val downcasted = asAny.downcast<CFFooBar>()!!
        assertEquals(Ordering.Equal, downcasted.cmp(fb1))

        val gen1 = CFGenericFooBar<Int>(CFFooBarRef(s1.asConcreteTypeRef().rawPtr), owned = false)
        val gen2 = CFGenericFooBar<Int>(CFFooBarRef(s2.asConcreteTypeRef().rawPtr), owned = false)
        assertEquals(Ordering.Less, gen1.cmp(gen2))

        downcasted.drop()
        asAny.drop()
        fb2.drop()
        fb1.drop()
        s2.drop()
        s1.drop()
    }
}
