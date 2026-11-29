// port-lint: source bundle.rs
package io.github.kotlinmania.corefoundation.bundle

import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.dictionary.CFDictionary
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.url.Cfurl
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.corefoundationsys.url.kCFURLPOSIXPathStyle
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull

// Core Foundation Bundle Type

public typealias Ref = CFBundleRef

/**
 * A Bundle type.
 */
public open class CFBundle(
    public var value: CFBundleRef,
) : TCFType<CFBundle, CFBundleRef>, ToVoid<CFBundle>, ConcreteCFType<CFBundle, Any>, AutoCloseable {
    public var field0: CFBundleRef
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

    public override fun asConcreteTypeRef(): CFBundleRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFBundle = CFBundle.wrapUnderGetRule(this.value)

    public open fun eq(other: CFBundle): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFBundle(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun functionPointerForName(functionName: CFString): ConstPtr = CFBundleGetFunctionPointerForName(this.asConcreteTypeRef(), functionName.asConcreteTypeRef())

    public open fun infoDictionary(): CFDictionary<CFString, CFType> =
        run {
            val infoDictionary = CFBundleGetInfoDictionary(this.value)
            TCFType.wrapUnderGetRule(infoDictionary)
        }

    public open fun executableUrl(): Option =
        run {
            val exeUrl = CFBundleCopyExecutableURL(this.value)
            if (exeUrl.isNull()) {
                null
            } else {
                TCFType.wrapUnderCreateRule(exeUrl)
            }
        }

    /**
     * Bundle's own location
     */
    public open fun bundleUrl(): Option =
        run {
            val bundleUrl = CFBundleCopyBundleURL(this.value)
            if (bundleUrl.isNull()) {
                null
            } else {
                TCFType.wrapUnderCreateRule(bundleUrl)
            }
        }

    /**
     * Bundle's own location
     */
    public open fun path(): PathBuf? {
        val url = (this.bundleUrl() ?: return null)
        return PathBuf.from(url.getFileSystemPath(kCFURLPOSIXPathStyle).toString())
    }

    /**
     * Bundle's resources location
     */
    public open fun bundleResourcesUrl(): Option =
        run {
            val bundleUrl = CFBundleCopyResourcesDirectoryURL(this.value)
            if (bundleUrl.isNull()) {
                null
            } else {
                TCFType.wrapUnderCreateRule(bundleUrl)
            }
        }

    /**
     * Bundle's resources location
     */
    public open fun resourcesPath(): PathBuf? {
        val url = (this.bundleResourcesUrl() ?: return null)
        return PathBuf.from(url.getFileSystemPath(kCFURLPOSIXPathStyle).toString())
    }

    public open fun privateFrameworksUrl(): Option =
        run {
            val fwUrl = CFBundleCopyPrivateFrameworksURL(this.value)
            if (fwUrl.isNull()) {
                null
            } else {
                TCFType.wrapUnderCreateRule(fwUrl)
            }
        }

    public open fun sharedSupportUrl(): Option =
        run {
            val fwUrl = CFBundleCopySharedSupportURL(this.value)
            if (fwUrl.isNull()) {
                null
            } else {
                TCFType.wrapUnderCreateRule(fwUrl)
            }
        }

    public companion object {
        public fun wrapUnderGetRule(reference: CFBundleRef): CFBundle {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFBundleRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFBundleRef): CFBundle {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFBundle(reference)
        }

        public fun typeId(): CFTypeID = CFBundleGetTypeID()

        public fun new(bundleURL: Cfurl): CFBundle? =
            run {
                val bundleRef = CFBundleCreate(kCFAllocatorDefault, bundleURL.asConcreteTypeRef())
                if (bundleRef.isNull()) {
                    null
                } else {
                    TCFType.wrapUnderCreateRule(bundleRef)
                }
            }

        public fun bundleWithIdentifier(identifier: CFString): CFBundle? =
            run {
                val bundleRef = CFBundleGetBundleWithIdentifier(identifier.asConcreteTypeRef())
                if (bundleRef.isNull()) {
                    null
                } else {
                    TCFType.wrapUnderGetRule(bundleRef)
                }
            }

        public fun mainBundle(): CFBundle =
            run {
                val bundleRef = CFBundleGetMainBundle()
                TCFType.wrapUnderGetRule(bundleRef)
            }
    }
}

public fun CFBundleRef.toVoid(): ConstPtr = this.asVoidPtr()
