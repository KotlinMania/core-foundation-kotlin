// port-lint: tests filedescriptor.rs
package io.github.kotlinmania.corefoundation.filedescriptor

import io.github.kotlinmania.corefoundation.runloop.CFRunLoop
import io.github.kotlinmania.corefoundation.runloop.CFRunLoopSource
import io.github.kotlinmania.corefoundationsys.base.CFOptionFlags
import io.github.kotlinmania.corefoundationsys.runloop.kCFRunLoopDefaultMode
import io.github.kotlinmania.libc.fuchsia.O_RDWR
import io.github.kotlinmania.libc.fuchsia.close
import io.github.kotlinmania.libc.fuchsia.open
import io.github.kotlinmania.rustlang.alloc.ffi.cstr.CString
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.slice.asPtr

public fun neverCallback(f: CFFileDescriptorRef, callbackTypes: CFOptionFlags, infoPtr: MutPtr) {
    error("unreachable")
}

public open class TestInfo(
    public var value: CFOptionFlags,
) {
    public companion object
}

public fun callback(f: CFFileDescriptorRef, callbackTypes: CFOptionFlags, infoPtr: MutPtr) {
    check(!infoPtr.isNull())
    val info: MutPtr = MutPtr(infoPtr.rawAddress, infoPtr.rawMeta)
    (UnresolvedTypeLayout<TestInfo>()).readNative((info).rawAddress).value = callbackTypes
    CFRunLoop.getCurrent().stop()
}

public class FiledescriptorInlineTests {
    @kotlin.test.Test
    public fun testUnconsumed() {
        val path = CString.new("/dev/null").unwrap()
        val rawFd = open(path.asPtr(), O_RDWR, 0)
        val cfFd = CFFileDescriptor.new(rawFd, false, ::neverCallback, null)
        check(cfFd != null)
        val cfFd1 = cfFd!!
        check(cfFd1.valid())
        cfFd1.invalidate()
        check(!cfFd1.valid())
        // close() should succeed
        check(close(rawFd) == 0)
    }

    @kotlin.test.Test
    public fun testCallback() {
        val localStorageL138C8 = AddressableLocal(TestInfo(value = 0), UnresolvedTypeLayout<TestInfo>())
        var info by localStorageL138C8
        val context = CFFileDescriptorContext(version = 0, info = (MutPtr(localStorageL138C8.asMutPtr().rawAddress)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }, retain = null, release = null, copyDescription = null)
        val path = CString.new("/dev/null").unwrap()
        val rawFd = open(path.asPtr(), O_RDWR, 0)
        val cfFd = CFFileDescriptor.new(rawFd, true, ::callback, context)
        check(cfFd != null)
        val cfFd1 = cfFd!!
        check(cfFd1.valid())
        val runLoop = CFRunLoop.getCurrent()
        val source = CFRunLoopSource.fromFileDescriptor(cfFd1, 0)
        check(source != null)
        run {
            runLoop.addSource(source.unwrap(), kCFRunLoopDefaultMode)
        }
        info.value = 0
        cfFd1.enableCallbacks(kCFFileDescriptorReadCallBack)
        CFRunLoop.runCurrent()
        check(info.value == kCFFileDescriptorReadCallBack)
        info.value = 0
        cfFd1.enableCallbacks(kCFFileDescriptorWriteCallBack)
        CFRunLoop.runCurrent()
        check(info.value == kCFFileDescriptorWriteCallBack)
        info.value = 0
        cfFd1.disableCallbacks(kCFFileDescriptorReadCallBack or kCFFileDescriptorWriteCallBack)
        cfFd1.invalidate()
        check(!cfFd1.valid())
    }
}
