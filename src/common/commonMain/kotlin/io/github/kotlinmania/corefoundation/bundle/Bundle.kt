// port-lint: source src/bundle.rs
package io.github.kotlinmania.corefoundation.bundle

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.dictionary.CFDictionary
import io.github.kotlinmania.corefoundation.dictionary.CFDictionaryRef
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.corefoundation.url.CFURL
import io.github.kotlinmania.corefoundation.url.CFURLRef
import io.github.kotlinmania.corefoundation.url.kCFURLPOSIXPathStyle
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public class CFBundleRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFBundleRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFBundleRef = CFBundleRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFBundleRef = CFBundleRef(ptr.rawAddress)
    }
}

public fun CFBundleGetTypeID(): CFTypeID = CfNative.cfBundleGetTypeID()

/**
 * Core Foundation Bundle wrapper.
 */
public class CFBundle internal constructor(
    private val ref: CFBundleRef,
    owned: Boolean = true,
) : ConcreteCFType<CFBundleRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFBundleRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFBundleRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFBundle = wrapUnderGetRule(ref)

    public fun functionPointerForName(functionName: CFString): ConstPtr =
        ConstPtr(CfNative.cfBundleGetFunctionPointerForName(ref.rawPtr, functionName.asConcreteTypeRef().rawPtr))

    public fun infoDictionary(): CFDictionary<CFString, CFType> {
        val raw = CfNative.cfBundleGetInfoDictionary(ref.rawPtr)
        return CFDictionary.wrapUnderGetRuleTyped(CFDictionaryRef(raw)) { ptr ->
            CFType.borrowFromVoid(ptr)
        }
    }

    public fun executableUrl(): CFURL? {
        val raw = CfNative.cfBundleCopyExecutableURL(ref.rawPtr)
        return if (raw == 0L) null else CFURL.wrapUnderCreateRule(CFURLRef(raw))
    }

    public fun bundleUrl(): CFURL? {
        val raw = CfNative.cfBundleCopyBundleURL(ref.rawPtr)
        return if (raw == 0L) null else CFURL.wrapUnderCreateRule(CFURLRef(raw))
    }

    public fun path(): String? {
        val url = bundleUrl() ?: return null
        val fsPath = url.getFileSystemPath(kCFURLPOSIXPathStyle)
        val result = fsPath.toString()
        fsPath.drop()
        url.drop()
        return result
    }

    public fun bundleResourcesUrl(): CFURL? {
        val raw = CfNative.cfBundleCopyResourcesDirectoryURL(ref.rawPtr)
        return if (raw == 0L) null else CFURL.wrapUnderCreateRule(CFURLRef(raw))
    }

    public fun resourcesPath(): String? {
        val url = bundleResourcesUrl() ?: return null
        val fsPath = url.getFileSystemPath(kCFURLPOSIXPathStyle)
        val result = fsPath.toString()
        fsPath.drop()
        url.drop()
        return result
    }

    public fun privateFrameworksUrl(): CFURL? {
        val raw = CfNative.cfBundleCopyPrivateFrameworksURL(ref.rawPtr)
        return if (raw == 0L) null else CFURL.wrapUnderCreateRule(CFURLRef(raw))
    }

    public fun sharedSupportUrl(): CFURL? {
        val raw = CfNative.cfBundleCopySharedSupportURL(ref.rawPtr)
        return if (raw == 0L) null else CFURL.wrapUnderCreateRule(CFURLRef(raw))
    }

    public fun eq(other: CFBundle): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFBundle && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFBundle, CFBundleRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFBundle::class,
                this,
            ) { ptr -> CFBundle(CFBundleRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfBundleGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFBundleRef = CFBundleRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFBundleRef): CFBundle {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFBundle(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFBundleRef): CFBundle {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFBundle(CFBundleRef(retained), owned = true)
        }

        public fun new(bundleURL: CFURL): CFBundle? {
            val raw = CfNative.cfBundleCreate(bundleURL.asConcreteTypeRef().rawPtr)
            return if (raw == 0L) null else wrapUnderCreateRule(CFBundleRef(raw))
        }

        public fun bundleWithIdentifier(identifier: CFString): CFBundle? {
            val raw = CfNative.cfBundleGetBundleWithIdentifier(identifier.asConcreteTypeRef().rawPtr)
            return if (raw == 0L) null else wrapUnderGetRule(CFBundleRef(raw))
        }

        public fun mainBundle(): CFBundle =
            wrapUnderGetRule(CFBundleRef(CfNative.cfBundleGetMainBundle()))
    }
}
