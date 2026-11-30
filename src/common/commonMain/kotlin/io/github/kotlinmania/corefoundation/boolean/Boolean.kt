// port-lint: source src/boolean.rs
package io.github.kotlinmania.corefoundation.boolean

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyList
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListClass
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListRegistry
import io.github.kotlinmania.corefoundation.propertylist.CFPropertyListSubClass
import io.github.kotlinmania.corefoundation.propertylist.transferIntoCFPropertyList
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFBooleanRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFBooleanRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFBooleanRef = CFBooleanRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFBooleanRef = CFBooleanRef(ptr.rawAddress)
    }
}

public val kCFBooleanTrue: CFBooleanRef
    get() = CFBooleanRef(CfNative.cfBooleanTruePtr())

public val kCFBooleanFalse: CFBooleanRef
    get() = CFBooleanRef(CfNative.cfBooleanFalsePtr())

public fun CFBooleanGetTypeID(): CFTypeID = CfNative.cfBooleanGetTypeID()

/**
 * Core Foundation boolean wrapper.
 */
public class CFBoolean internal constructor(
    private val ref: CFBooleanRef,
    owned: Boolean = true,
) : ConcreteCFType<CFBooleanRef>,
    CFPropertyListSubClass<CFBooleanRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFBooleanRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFBooleanRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public override fun intoCFPropertyList(): CFPropertyList = transferIntoCFPropertyList(owner)

    public fun clone(): CFBoolean = wrapUnderGetRule(ref)

    public fun toBoolean(): Boolean = CfNative.cfBooleanGetValue(ref.rawPtr)

    public fun intoBoolean(): Boolean = toBoolean()

    public fun eq(other: CFBoolean): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFBoolean && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : CFPropertyListClass<CFBoolean, CFBooleanRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFBoolean::class,
                this,
            ) { ptr -> CFBoolean(CFBooleanRef(ptr.rawAddress), owned = false) }
            CFPropertyListRegistry.register(CFBoolean::class, this)
        }

        public override fun typeId(): CFTypeID = CfNative.cfBooleanGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFBooleanRef = CFBooleanRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFBooleanRef): CFBoolean {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFBoolean(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFBooleanRef): CFBoolean {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFBoolean(CFBooleanRef(retained), owned = true)
        }

        public fun trueValue(): CFBoolean = wrapUnderGetRule(kCFBooleanTrue)

        public fun falseValue(): CFBoolean = wrapUnderGetRule(kCFBooleanFalse)

        public fun from(value: Boolean): CFBoolean = if (value) trueValue() else falseValue()

        internal fun borrowFromVoid(ptr: ConstPtr): CFBoolean = CFBoolean(CFBooleanRef(ptr.rawAddress), owned = false)
    }
}
