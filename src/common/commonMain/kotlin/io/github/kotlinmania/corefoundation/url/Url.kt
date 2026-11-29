// port-lint: source url.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.corefoundation.url

import io.github.kotlinmania.corefoundation.CFIndex
import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.Boolean
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.libc.fuchsia.PATH_MAX
import io.github.kotlinmania.libc.fuchsia.strlen
import io.github.kotlinmania.rustlang.core.mem.AddressableArrayLocal
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// A URL type for Core Foundation.

public typealias Ref = CFURLRef

public open class Cfurl(
    public var value: CFURLRef,
) : TCFType<Cfurl, CFURLRef>, ToVoid<Cfurl>, ConcreteCFType<Cfurl, Any>, AutoCloseable {
    public var field0: CFURLRef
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

    public override fun asConcreteTypeRef(): CFURLRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): Cfurl = Cfurl.wrapUnderGetRule(this.value)

    public open fun eq(other: Cfurl): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCfurl(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        run {
            val string: CFString = TCFType.wrapUnderGetRule(CFURLGetString(this.value))
            f.append("$string")
        }
    }

    public open fun toPath(): PathBuf? {
        // implementing this on Windows is more complicated because of the different OsStr representation
        return run {
            val localStorageL94C12 = AddressableArrayLocal.fromUByteArray(UByteArray(PATH_MAX.toInt()) { 0u.toUByte() })
            val buf by localStorageL94C12
            val result = CFURLGetFileSystemRepresentation(this.value, ((true as Any?) as Boolean), localStorageL94C12.elementMutPtr(0), ((buf.size as Any?) as CFIndex))
            if (result == ((false as Any?) as Boolean)) {
                return null
            }
            val len = strlen((localStorageL94C12.elementConstPtr(0)).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
            val path = OsStr.fromBytes(((buf).sliceArray(0 until len)))
            PathBuf.from(path)
        }
    }

    public open fun getString(): CFString = TCFType.wrapUnderGetRule(CFURLGetString(this.value))

    public open fun getFileSystemPath(pathStyle: CFURLPathStyle): CFString = TCFType.wrapUnderCreateRule(CFURLCopyFileSystemPath(this.asConcreteTypeRef(), pathStyle))

    public open fun absolute(): Cfurl = TCFType.wrapUnderCreateRule(CFURLCopyAbsoluteURL(this.asConcreteTypeRef()))

    public companion object {
        public fun wrapUnderGetRule(reference: CFURLRef): Cfurl {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFURLRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFURLRef): Cfurl {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return cfurl(reference)
        }

        public fun typeId(): CFTypeID = CFURLGetTypeID()

        public fun fromPath(path: Path, isDirectory: Boolean): Cfurl? {
            val pathBytes: Any?
            pathBytes = path.asOsStr().encodeToByteArray().map { it.toUByte() }
            return run {
                val urlRef = CFURLCreateFromFileSystemRepresentation(MutPtr(0L), pathBytes.asPtr(), ((pathBytes.len() as Any?) as CFIndex), (if (isDirectory) 1u else 0u).toUByte())
                if (urlRef.isNull()) {
                    return null
                }
                TCFType.wrapUnderCreateRule(urlRef)
            }
        }

        public fun fromFileSystemPath(filePath: CFString, pathStyle: CFURLPathStyle, isDirectory: Boolean): Cfurl =
            run {
                val urlRef = CFURLCreateWithFileSystemPath(kCFAllocatorDefault, filePath.asConcreteTypeRef(), pathStyle, (if (isDirectory) 1u else 0u).toUByte())
                TCFType.wrapUnderCreateRule(urlRef)
            }
    }
}

public fun CFURLRef.toVoid(): ConstPtr = this.asVoidPtr()
