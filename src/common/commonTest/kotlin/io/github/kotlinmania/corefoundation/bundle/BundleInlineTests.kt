// port-lint: tests bundle.rs
package io.github.kotlinmania.corefoundation.bundle

import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.url.Cfurl
import io.github.kotlinmania.corefoundationsys.url.kCFURLPOSIXPathStyle

// Core Foundation Bundle Type

public class BundleInlineTests {
    @kotlin.test.Test
    public fun safariExecutableUrl() {
        val cfstrPath = CFString.fromStaticString("/Applications/Safari.app")
        val cfurlPath = Cfurl.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        val cfurlExecutable = (CFBundle.new(cfurlPath) ?: error("Safari not present")).executableUrl()
        check(cfurlExecutable != null)
        check(cfurlExecutable.unwrap().absolute().getFileSystemPath(kCFURLPOSIXPathStyle).toString() == "/Applications/Safari.app/Contents/MacOS/Safari")
    }

    @kotlin.test.Test
    public fun safariPrivateFrameworksUrl() {
        val cfstrPath = CFString.fromStaticString("/Applications/Safari.app")
        val cfurlPath = Cfurl.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        val cfurlExecutable = (CFBundle.new(cfurlPath) ?: error("Safari not present")).privateFrameworksUrl()
        check(cfurlExecutable != null)
        check(cfurlExecutable.unwrap().absolute().getFileSystemPath(kCFURLPOSIXPathStyle).toString() == "/Applications/Safari.app/Contents/Frameworks")
    }

    @kotlin.test.Test
    public fun nonExistentBundle() {
        val cfstrPath = CFString.fromStaticString("/usr/local/foo")
        val cfurlPath = Cfurl.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        check(CFBundle.new(cfurlPath) == null)
    }
}
