// port-lint: tests src/url.rs
package io.github.kotlinmania.corefoundation.url

import io.github.kotlinmania.corefoundation.string.CFString
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class UrlInlineTests {
    @Test
    fun fileUrlFromPath() {
        val path = "/usr/local/foo/"
        val cfstrPath = CFString.fromStaticString(path)
        val cfurl = CFURL.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        assertEquals("file:///usr/local/foo/", cfurl.getString().toString())
        cfurl.drop()
        cfstrPath.drop()
    }

    @Test
    fun nonUtf8() {
        val rawPath =
            byteArrayOf(
                '/'.code.toByte(),
                0xC0.toByte(),
                '/'.code.toByte(),
                'b'.code.toByte(),
                'l'.code.toByte(),
                'a'.code.toByte(),
                'm'.code.toByte(),
                'e'.code.toByte(),
            )
        val cfurl = CFURL.fromPathBytes(rawPath, false)!!
        assertContentEquals(rawPath, cfurl.toPathBytes()!!)
        assertEquals(17L, cfurl.bytesLength())
        cfurl.drop()
    }

    @Test
    fun absoluteFileUrl() {
        val path = "/usr/local/foo"
        val file = "bar"

        val cfstrPath = CFString.fromStaticString(path)
        val cfstrFile = CFString.fromStaticString(file)
        val cfurlBase = CFURL.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        val cfurlRelative =
            CFURL.fromFileSystemPathRelativeToBase(
                cfstrFile,
                kCFURLPOSIXPathStyle,
                false,
                cfurlBase,
            )

        assertEquals(file, cfurlRelative.getFileSystemPath(kCFURLPOSIXPathStyle).toString())
        assertEquals(
            "$path/$file",
            cfurlRelative.absolute().getFileSystemPath(kCFURLPOSIXPathStyle).toString(),
        )

        cfurlRelative.drop()
        cfurlBase.drop()
        cfstrFile.drop()
        cfstrPath.drop()
    }
}
