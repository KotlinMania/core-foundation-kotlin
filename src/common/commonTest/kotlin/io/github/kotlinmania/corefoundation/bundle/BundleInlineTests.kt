// port-lint: tests src/bundle.rs
package io.github.kotlinmania.corefoundation.bundle

import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.url.CFURL
import io.github.kotlinmania.corefoundation.url.kCFURLPOSIXPathStyle
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BundleInlineTests {
    @Test
    fun nonExistentBundle() {
        val cfstrPath = CFString.fromStaticString("/usr/local/non_existent_cf_bundle_xyz")
        val cfurlPath = CFURL.fromFileSystemPath(cfstrPath, kCFURLPOSIXPathStyle, true)
        assertNull(CFBundle.new(cfurlPath))
        cfurlPath.drop()
        cfstrPath.drop()
    }

    @Test
    fun coreFoundationFrameworkBundle() {
        val cfIdentifier = CFString.fromStaticString("com.apple.CoreFoundation")
        val bundle = CFBundle.bundleWithIdentifier(cfIdentifier)
        assertNotNull(bundle)
        val infoDict = bundle.infoDictionary()
        assertTrue(infoDict.len() > 0)
        infoDict.drop()
        bundle.drop()
        cfIdentifier.drop()
    }
}
