// port-lint: tests src/filedescriptor.rs
package io.github.kotlinmania.corefoundation.filedescriptor

import io.github.kotlinmania.corefoundation.base.CFOptionFlags
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.runloop.CFRunLoop
import io.github.kotlinmania.corefoundation.runloop.CFRunLoopSource
import io.github.kotlinmania.corefoundation.runloop.kCFRunLoopDefaultMode
import io.github.kotlinmania.libc.unix.bsd.O_RDWR
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FiledescriptorInlineTests {
    @Test
    fun testUnconsumed() {
        val rawFd = CfNative.posixOpen("/dev/null", O_RDWR, 0)
        assertTrue(rawFd >= 0)
        val cfFd =
            CFFileDescriptor.new(
                fd = rawFd,
                closeOnInvalidate = false,
                callout = { _, _, _ -> error("never_callback should not be invoked") },
                context = null,
            )
        assertNotNull(cfFd)
        assertEquals(rawFd, cfFd.asRawFd())
        assertTrue(cfFd.valid())
        cfFd.invalidate()
        assertFalse(cfFd.valid())
        cfFd.drop()

        assertEquals(0, CfNative.posixClose(rawFd))
    }

    @Test
    fun testCallback() {
        var recordedFlags: CFOptionFlags = 0uL
        val context = CFFileDescriptorContext(version = 0L, info = MutPtr(0x1234L))

        val rawFd = CfNative.posixOpen("/dev/null", O_RDWR, 0)
        assertTrue(rawFd >= 0)
        val cfFd =
            CFFileDescriptor.new(
                fd = rawFd,
                closeOnInvalidate = true,
                callout = { _, callbackTypes, infoPtr ->
                    assertEquals(0x1234L, infoPtr.rawAddress)
                    recordedFlags = callbackTypes
                    val current = CFRunLoop.getCurrent()
                    current.stop()
                    current.drop()
                },
                context = context,
            )
        assertNotNull(cfFd)
        assertTrue(cfFd.valid())
        assertEquals(0x1234L, cfFd.context().info.rawAddress)

        val runLoop = CFRunLoop.getCurrent()
        val source = assertNotNull(CFRunLoopSource.fromFileDescriptor(cfFd, 0L))
        runLoop.addSource(source, kCFRunLoopDefaultMode)

        recordedFlags = 0uL
        cfFd.enableCallbacks(kCFFileDescriptorReadCallBack)
        CFRunLoop.runCurrent()
        assertEquals(kCFFileDescriptorReadCallBack, recordedFlags)

        recordedFlags = 0uL
        cfFd.enableCallbacks(kCFFileDescriptorWriteCallBack)
        CFRunLoop.runCurrent()
        assertEquals(kCFFileDescriptorWriteCallBack, recordedFlags)

        recordedFlags = 0uL
        cfFd.disableCallbacks(kCFFileDescriptorReadCallBack or kCFFileDescriptorWriteCallBack)

        cfFd.invalidate()
        assertFalse(cfFd.valid())

        source.drop()
        runLoop.drop()
        cfFd.drop()
    }
}
