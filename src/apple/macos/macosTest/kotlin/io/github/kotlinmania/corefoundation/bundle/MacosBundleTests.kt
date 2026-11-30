package io.github.kotlinmania.corefoundation.bundle

import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.url.CFURL
import io.github.kotlinmania.corefoundation.url.kCFURLPOSIXPathStyle
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MacosBundleTests {
    @Test
    fun safariExecutableUrl() {
        val cfstrPath = CFString.fromStaticString("/Applications/Safari.app")
        val cfurlPath = CFURL.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        val bundle = assertNotNull(CFBundle.new(cfurlPath), "Safari bundle not present")
        val cfurlExecutable = assertNotNull(bundle.executableUrl())
        val resolved =
            cfurlExecutable
                .absolute()
                .getFileSystemPath(kCFURLPOSIXPathStyle)
                .toString()
        assertTrue(
            resolved.endsWith("/Safari.app/Contents/MacOS/Safari"),
            "Unexpected Safari executable path: $resolved",
        )
        cfurlExecutable.drop()
        bundle.drop()
        cfurlPath.drop()
        cfstrPath.drop()
    }

    @Test
    fun safariPrivateFrameworksUrl() {
        val cfstrPath = CFString.fromStaticString("/Applications/Safari.app")
        val cfurlPath = CFURL.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        val bundle = assertNotNull(CFBundle.new(cfurlPath), "Safari bundle not present")
        val cfurlFw = assertNotNull(bundle.privateFrameworksUrl())
        val resolved =
            cfurlFw
                .absolute()
                .getFileSystemPath(kCFURLPOSIXPathStyle)
                .toString()
        assertTrue(
            resolved.endsWith("/Safari.app/Contents/Frameworks"),
            "Unexpected Safari PrivateFrameworks path: $resolved",
        )
        cfurlFw.drop()
        bundle.drop()
        cfurlPath.drop()
        cfstrPath.drop()
    }
}
