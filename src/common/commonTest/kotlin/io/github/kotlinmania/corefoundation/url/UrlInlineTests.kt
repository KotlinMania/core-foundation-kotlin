// port-lint: tests url.rs
package io.github.kotlinmania.corefoundation.url

import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.corefoundationsys.url.CFURLCreateWithFileSystemPathRelativeToBase
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// A URL type for Core Foundation.

public class UrlInlineTests {
    @kotlin.test.Test
    public fun fileUrlFromPath() {
        val path = "/usr/local/foo/"
        val cfstrPath = CFString.fromStaticString(path)
        val cfurl = Cfurl.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        check(cfurl.getString().toString() == "file:///usr/local/foo/")
    }

    @kotlin.test.Test
    public fun nonUtf8() {
        val path = Path.new(OsStr.fromBytes("/À/blame".encodeToByteArray()))
        val cfurl = Cfurl.fromPath(path, false)!!
        check(cfurl.toPath()!! == path)
        val len = CFURLGetBytes(cfurl.asConcreteTypeRef(), MutPtr(0L), 0)
        check(len == 17)
    }

    @kotlin.test.Test
    public fun absoluteFileUrl() {
        val path = "/usr/local/foo"
        val file = "bar"
        val cfstrPath = CFString.fromStaticString(path)
        val cfstrFile = CFString.fromStaticString(file)
        val cfurlBase = Cfurl.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        val cfurlRelative: Cfurl =
            run {
                val urlRef = CFURLCreateWithFileSystemPathRelativeToBase(kCFAllocatorDefault, cfstrFile.asConcreteTypeRef(), kCFURLPOSIXPathStyle, (if (false) 1u else 0u).toUByte(), cfurlBase.asConcreteTypeRef())
                TCFType.wrapUnderCreateRule(urlRef)
            }
        val absolutePath = PathBuf.from(path)
        absolutePath.push(file)
        check(cfurlRelative.getFileSystemPath(kCFURLPOSIXPathStyle).toString() == file)
        check(cfurlRelative.absolute().getFileSystemPath(kCFURLPOSIXPathStyle).toString() == absolutePath.toStr().unwrap())
    }
}
