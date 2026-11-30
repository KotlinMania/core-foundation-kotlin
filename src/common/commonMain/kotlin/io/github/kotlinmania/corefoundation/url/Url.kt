// port-lint: source src/url.rs
package io.github.kotlinmania.corefoundation.url

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.libc.unix.bsd.PATH_MAX
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public typealias CFURLPathStyle = CFIndex

public val kCFURLPOSIXPathStyle: CFURLPathStyle =
    io.github.kotlinmania.corefoundationsys.url.kCFURLPOSIXPathStyle
        .toLong()
public val kCFURLHFSPathStyle: CFURLPathStyle =
    io.github.kotlinmania.corefoundationsys.url.kCFURLHFSPathStyle
        .toLong()
public val kCFURLWindowsPathStyle: CFURLPathStyle =
    io.github.kotlinmania.corefoundationsys.url.kCFURLWindowsPathStyle
        .toLong()

public class CFURLRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFURLRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFURLRef = CFURLRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFURLRef = CFURLRef(ptr.rawAddress)
    }
}

public fun CFURLGetTypeID(): CFTypeID = CfNative.cfUrlGetTypeID()

/**
 * A URL wrapper for Core Foundation.
 */
public class CFURL internal constructor(
    private val ref: CFURLRef,
    owned: Boolean = true,
) : ConcreteCFType<CFURLRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFURLRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFURLRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFURL = wrapUnderGetRule(ref)

    public fun toPathBytes(): ByteArray? =
        CfNative.cfUrlGetFileSystemRepresentation(ref.rawPtr, true, PATH_MAX)

    public fun toPath(): String? = toPathBytes()?.decodeToString()

    public fun getString(): CFString =
        CFString.wrapUnderGetRule(CFStringRef(CfNative.cfUrlGetString(ref.rawPtr)))

    public fun getFileSystemPath(pathStyle: CFURLPathStyle): CFString =
        CFString.wrapUnderCreateRule(
            CFStringRef(CfNative.cfUrlCopyFileSystemPath(ref.rawPtr, pathStyle)),
        )

    public fun absolute(): CFURL =
        wrapUnderCreateRule(CFURLRef(CfNative.cfUrlCopyAbsoluteURL(ref.rawPtr)))

    public fun bytesLength(): CFIndex = CfNative.cfUrlGetBytesLength(ref.rawPtr)

    public fun getBytes(): ByteArray = CfNative.cfUrlGetBytes(ref.rawPtr)

    public fun eq(other: CFURL): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFURL && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String {
        val str = getString()
        val text = str.toString()
        str.drop()
        return text
    }

    public companion object : ConcreteCFTypeClass<CFURL, CFURLRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFURL::class,
                this,
            ) { ptr -> CFURL(CFURLRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfUrlGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFURLRef = CFURLRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFURLRef): CFURL {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFURL(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFURLRef): CFURL {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFURL(CFURLRef(retained), owned = true)
        }

        public fun fromPathBytes(pathBytes: ByteArray, isDirectory: Boolean): CFURL? {
            val raw = CfNative.cfUrlCreateFromFileSystemRepresentation(pathBytes, isDirectory)
            return if (raw == 0L) null else wrapUnderCreateRule(CFURLRef(raw))
        }

        public fun fromPath(path: String, isDirectory: Boolean): CFURL? =
            fromPathBytes(path.encodeToByteArray(), isDirectory)

        public fun fromString(urlString: CFString, baseUrl: CFURL? = null): CFURL? {
            val raw =
                CfNative.cfUrlCreateWithString(
                    urlString.asConcreteTypeRef().rawPtr,
                    baseUrl?.asConcreteTypeRef()?.rawPtr ?: 0L,
                )
            return if (raw == 0L) null else wrapUnderCreateRule(CFURLRef(raw))
        }

        public fun fromFileSystemPath(
            filePath: CFString,
            pathStyle: CFURLPathStyle,
            isDirectory: Boolean,
        ): CFURL {
            val raw =
                CfNative.cfUrlCreateWithFileSystemPath(
                    filePath.asConcreteTypeRef().rawPtr,
                    pathStyle,
                    isDirectory,
                )
            return wrapUnderCreateRule(CFURLRef(raw))
        }

        public fun fromFileSystemPathRelativeToBase(
            filePath: CFString,
            pathStyle: CFURLPathStyle,
            isDirectory: Boolean,
            baseUrl: CFURL,
        ): CFURL {
            val raw =
                CfNative.cfUrlCreateWithFileSystemPathRelativeToBase(
                    filePath.asConcreteTypeRef().rawPtr,
                    pathStyle,
                    isDirectory,
                    baseUrl.asConcreteTypeRef().rawPtr,
                )
            return wrapUnderCreateRule(CFURLRef(raw))
        }
    }
}
