@file:OptIn(
    kotlinx.cinterop.ExperimentalForeignApi::class,
    kotlinx.cinterop.BetaInteropApi::class,
    kotlin.experimental.ExperimentalNativeApi::class,
    kotlin.concurrent.atomics.ExperimentalAtomicApi::class,
)

package io.github.kotlinmania.corefoundation.internal

import io.github.kotlinmania.corefoundation.cinterop.CFAbsoluteTimeGetCurrent
import io.github.kotlinmania.corefoundation.cinterop.CFAllocatorContext
import io.github.kotlinmania.corefoundation.cinterop.CFAllocatorCreate
import io.github.kotlinmania.corefoundation.cinterop.CFAllocatorGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFArrayCreate
import io.github.kotlinmania.corefoundation.cinterop.CFArrayGetCount
import io.github.kotlinmania.corefoundation.cinterop.CFArrayGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFArrayGetValueAtIndex
import io.github.kotlinmania.corefoundation.cinterop.CFArrayGetValues
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringCreate
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringCreateMutable
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringGetAttribute
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringGetLength
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringGetString
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringReplaceString
import io.github.kotlinmania.corefoundation.cinterop.CFAttributedStringSetAttribute
import io.github.kotlinmania.corefoundation.cinterop.CFBooleanGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFBooleanGetValue
import io.github.kotlinmania.corefoundation.cinterop.CFBundleCopyBundleURL
import io.github.kotlinmania.corefoundation.cinterop.CFBundleCopyExecutableURL
import io.github.kotlinmania.corefoundation.cinterop.CFBundleCopyPrivateFrameworksURL
import io.github.kotlinmania.corefoundation.cinterop.CFBundleCopyResourcesDirectoryURL
import io.github.kotlinmania.corefoundation.cinterop.CFBundleCopySharedSupportURL
import io.github.kotlinmania.corefoundation.cinterop.CFBundleCreate
import io.github.kotlinmania.corefoundation.cinterop.CFBundleGetBundleWithIdentifier
import io.github.kotlinmania.corefoundation.cinterop.CFBundleGetFunctionPointerForName
import io.github.kotlinmania.corefoundation.cinterop.CFBundleGetInfoDictionary
import io.github.kotlinmania.corefoundation.cinterop.CFBundleGetMainBundle
import io.github.kotlinmania.corefoundation.cinterop.CFBundleGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFCharacterSetCreateWithCharactersInRange
import io.github.kotlinmania.corefoundation.cinterop.CFCharacterSetCreateWithCharactersInString
import io.github.kotlinmania.corefoundation.cinterop.CFCharacterSetGetPredefined
import io.github.kotlinmania.corefoundation.cinterop.CFCharacterSetGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFCharacterSetIsLongCharacterMember
import io.github.kotlinmania.corefoundation.cinterop.CFCopyDescription
import io.github.kotlinmania.corefoundation.cinterop.CFDataCreate
import io.github.kotlinmania.corefoundation.cinterop.CFDataCreateWithBytesNoCopy
import io.github.kotlinmania.corefoundation.cinterop.CFDataGetBytePtr
import io.github.kotlinmania.corefoundation.cinterop.CFDataGetBytes
import io.github.kotlinmania.corefoundation.cinterop.CFDataGetLength
import io.github.kotlinmania.corefoundation.cinterop.CFDataGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFDateCompare
import io.github.kotlinmania.corefoundation.cinterop.CFDateCreate
import io.github.kotlinmania.corefoundation.cinterop.CFDateGetAbsoluteTime
import io.github.kotlinmania.corefoundation.cinterop.CFDateGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryAddValue
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryContainsKey
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryCreate
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryCreateMutable
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryCreateMutableCopy
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryGetCount
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryGetKeysAndValues
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryGetValueIfPresent
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryRemoveAllValues
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryRemoveValue
import io.github.kotlinmania.corefoundation.cinterop.CFDictionaryReplaceValue
import io.github.kotlinmania.corefoundation.cinterop.CFDictionarySetValue
import io.github.kotlinmania.corefoundation.cinterop.CFEqual
import io.github.kotlinmania.corefoundation.cinterop.CFErrorCopyDescription
import io.github.kotlinmania.corefoundation.cinterop.CFErrorCopyUserInfo
import io.github.kotlinmania.corefoundation.cinterop.CFErrorCreate
import io.github.kotlinmania.corefoundation.cinterop.CFErrorGetCode
import io.github.kotlinmania.corefoundation.cinterop.CFErrorGetDomain
import io.github.kotlinmania.corefoundation.cinterop.CFErrorGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFErrorRefVar
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorContext
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorCreate
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorCreateRunLoopSource
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorDisableCallBacks
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorEnableCallBacks
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorGetContext
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorGetNativeDescriptor
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorInvalidate
import io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorIsValid
import io.github.kotlinmania.corefoundation.cinterop.CFGetRetainCount
import io.github.kotlinmania.corefoundation.cinterop.CFGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFHash
import io.github.kotlinmania.corefoundation.cinterop.CFIndexVar
import io.github.kotlinmania.corefoundation.cinterop.CFMachPortCreateRunLoopSource
import io.github.kotlinmania.corefoundation.cinterop.CFMachPortGetPort
import io.github.kotlinmania.corefoundation.cinterop.CFMachPortGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFMachPortInvalidate
import io.github.kotlinmania.corefoundation.cinterop.CFMachPortIsValid
import io.github.kotlinmania.corefoundation.cinterop.CFNullGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFNumberCompare
import io.github.kotlinmania.corefoundation.cinterop.CFNumberCreate
import io.github.kotlinmania.corefoundation.cinterop.CFNumberGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFNumberGetValue
import io.github.kotlinmania.corefoundation.cinterop.CFPropertyListCreateData
import io.github.kotlinmania.corefoundation.cinterop.CFPropertyListCreateWithData
import io.github.kotlinmania.corefoundation.cinterop.CFPropertyListFormatVar
import io.github.kotlinmania.corefoundation.cinterop.CFPropertyListIsValid
import io.github.kotlinmania.corefoundation.cinterop.CFRangeMake
import io.github.kotlinmania.corefoundation.cinterop.CFRelease
import io.github.kotlinmania.corefoundation.cinterop.CFRetain
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopAddObserver
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopAddSource
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopAddTimer
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopContainsObserver
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopContainsSource
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopContainsTimer
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopCopyCurrentMode
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopGetCurrent
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopGetMain
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopObserverContext
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopObserverCreate
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopObserverGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopObserverInvalidate
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopObserverIsValid
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopRemoveObserver
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopRemoveSource
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopRemoveTimer
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopRun
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopRunInMode
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopSourceGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopSourceInvalidate
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopSourceIsValid
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopSourceSignal
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopStop
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopTimerContext
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopTimerCreate
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopTimerGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopTimerInvalidate
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopTimerIsValid
import io.github.kotlinmania.corefoundation.cinterop.CFRunLoopWakeUp
import io.github.kotlinmania.corefoundation.cinterop.CFSetContainsValue
import io.github.kotlinmania.corefoundation.cinterop.CFSetCreate
import io.github.kotlinmania.corefoundation.cinterop.CFSetGetCount
import io.github.kotlinmania.corefoundation.cinterop.CFSetGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFSetGetValues
import io.github.kotlinmania.corefoundation.cinterop.CFShow
import io.github.kotlinmania.corefoundation.cinterop.CFStringCompare
import io.github.kotlinmania.corefoundation.cinterop.CFStringCreateWithBytes
import io.github.kotlinmania.corefoundation.cinterop.CFStringGetBytes
import io.github.kotlinmania.corefoundation.cinterop.CFStringGetCStringPtr
import io.github.kotlinmania.corefoundation.cinterop.CFStringGetLength
import io.github.kotlinmania.corefoundation.cinterop.CFStringGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneCopyDefault
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneCopySystem
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneCreateWithName
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneCreateWithTimeIntervalFromGMT
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneGetName
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneGetSecondsFromGMT
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFTimeZoneResetSystem
import io.github.kotlinmania.corefoundation.cinterop.CFURLCopyAbsoluteURL
import io.github.kotlinmania.corefoundation.cinterop.CFURLCopyFileSystemPath
import io.github.kotlinmania.corefoundation.cinterop.CFURLCreateFromFileSystemRepresentation
import io.github.kotlinmania.corefoundation.cinterop.CFURLCreateWithFileSystemPath
import io.github.kotlinmania.corefoundation.cinterop.CFURLCreateWithFileSystemPathRelativeToBase
import io.github.kotlinmania.corefoundation.cinterop.CFURLCreateWithString
import io.github.kotlinmania.corefoundation.cinterop.CFURLGetBytes
import io.github.kotlinmania.corefoundation.cinterop.CFURLGetFileSystemRepresentation
import io.github.kotlinmania.corefoundation.cinterop.CFURLGetString
import io.github.kotlinmania.corefoundation.cinterop.CFURLGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFUUIDBytes
import io.github.kotlinmania.corefoundation.cinterop.CFUUIDCreate
import io.github.kotlinmania.corefoundation.cinterop.CFUUIDCreateFromUUIDBytes
import io.github.kotlinmania.corefoundation.cinterop.CFUUIDCreateString
import io.github.kotlinmania.corefoundation.cinterop.CFUUIDGetTypeID
import io.github.kotlinmania.corefoundation.cinterop.CFUUIDGetUUIDBytes
import io.github.kotlinmania.corefoundation.cinterop.cf_posix_close
import io.github.kotlinmania.corefoundation.cinterop.cf_posix_open
import io.github.kotlinmania.corefoundation.cinterop.cf_pthread_t
import io.github.kotlinmania.corefoundation.cinterop.cf_pthread_tVar
import io.github.kotlinmania.corefoundation.cinterop.kCFAllocatorDefault
import io.github.kotlinmania.corefoundation.cinterop.kCFAllocatorMalloc
import io.github.kotlinmania.corefoundation.cinterop.kCFAllocatorMallocZone
import io.github.kotlinmania.corefoundation.cinterop.kCFAllocatorNull
import io.github.kotlinmania.corefoundation.cinterop.kCFAllocatorSystemDefault
import io.github.kotlinmania.corefoundation.cinterop.kCFAllocatorUseContext
import io.github.kotlinmania.corefoundation.cinterop.kCFBooleanFalse
import io.github.kotlinmania.corefoundation.cinterop.kCFBooleanTrue
import io.github.kotlinmania.corefoundation.cinterop.kCFErrorDomainCocoa
import io.github.kotlinmania.corefoundation.cinterop.kCFErrorDomainMach
import io.github.kotlinmania.corefoundation.cinterop.kCFErrorDomainOSStatus
import io.github.kotlinmania.corefoundation.cinterop.kCFErrorDomainPOSIX
import io.github.kotlinmania.corefoundation.cinterop.kCFNull
import io.github.kotlinmania.corefoundation.cinterop.kCFRunLoopCommonModes
import io.github.kotlinmania.corefoundation.cinterop.kCFRunLoopDefaultMode
import io.github.kotlinmania.corefoundation.cinterop.kCFTypeArrayCallBacks
import io.github.kotlinmania.corefoundation.cinterop.kCFTypeDictionaryKeyCallBacks
import io.github.kotlinmania.corefoundation.cinterop.kCFTypeDictionaryValueCallBacks
import io.github.kotlinmania.corefoundation.cinterop.kCFTypeSetCallBacks
import io.github.kotlinmania.corefoundation.cinterop.pthread_create
import io.github.kotlinmania.corefoundation.cinterop.pthread_join
import io.github.kotlinmania.corefoundationsys.number.kCFNumberFloat32Type
import io.github.kotlinmania.corefoundationsys.number.kCFNumberFloat64Type
import io.github.kotlinmania.corefoundationsys.number.kCFNumberSInt32Type
import io.github.kotlinmania.corefoundationsys.number.kCFNumberSInt64Type
import io.github.kotlinmania.corefoundationsys.string.kCFStringEncodingUTF8
import kotlinx.cinterop.COpaque
import kotlinx.cinterop.COpaquePointer
import kotlinx.cinterop.COpaquePointerVar
import kotlinx.cinterop.DoubleVar
import kotlinx.cinterop.FloatVar
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.LongVar
import kotlinx.cinterop.Pinned
import kotlinx.cinterop.StableRef
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.asStableRef
import kotlinx.cinterop.cValue
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pin
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.set
import kotlinx.cinterop.staticCFunction
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toKString
import kotlinx.cinterop.toLong
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.native.ref.createCleaner

private val UTF8_ENCODING: UInt = kCFStringEncodingUTF8

private fun Boolean.toCfBool(): UByte = if (this) 1u else 0u

private class CfCleanupState(
    val rawPtr: Long,
    val released: AtomicBoolean,
)

private class CfThreadBox(
    val block: () -> Unit,
)

private class PthreadHandle(
    private val thread: cf_pthread_t,
) : CfThreadHandle {
    override fun join() {
        val rc = pthread_join(thread, null)
        check(rc == 0) { "pthread_join failed with $rc" }
    }
}

private class CfAllocatorDeallocateBox(
    val userInfoPtr: Long,
    val deallocate: ((ptr: Long, info: Long) -> Unit)?,
)

private class CfZeroCopyDataBox(
    val pinned: Pinned<ByteArray>,
    val onDeallocate: () -> Unit,
)

private class CfFileDescriptorBox(
    val userInfoPtr: Long,
    val callout: ((fdRawPtr: Long, callbackTypes: ULong, infoPtr: Long) -> Unit)?,
)

private class CfRunLoopTimerBox(
    val userInfoPtr: Long,
    val callout: (timerRawPtr: Long, infoPtr: Long) -> Unit,
)

private class CfRunLoopObserverBox(
    val userInfoPtr: Long,
    val callout: (observerRawPtr: Long, activity: ULong, infoPtr: Long) -> Unit,
)

private val pthreadTrampoline =
    staticCFunction { arg: COpaquePointer? ->
        if (arg != null) {
            val ref = arg.asStableRef<CfThreadBox>()
            val box = ref.get()
            ref.dispose()
            box.block()
        }
        null as COpaquePointer?
    }

private val customAllocatorDeallocateCallback =
    staticCFunction { ptr: COpaquePointer?, info: COpaquePointer? ->
        if (info != null) {
            val box = info.asStableRef<CfAllocatorDeallocateBox>().get()
            box.deallocate?.invoke(ptr.toLong(), box.userInfoPtr)
        }
    }

private val customAllocatorReleaseCallback =
    staticCFunction { info: COpaquePointer? ->
        if (info != null) {
            info.asStableRef<CfAllocatorDeallocateBox>().dispose()
        }
    }

private val zeroCopyDataDeallocateCallback =
    staticCFunction { _: COpaquePointer?, info: COpaquePointer? ->
        if (info != null) {
            val ref = info.asStableRef<CfZeroCopyDataBox>()
            val box = ref.get()
            box.pinned.unpin()
            box.onDeallocate()
        }
    }

private val zeroCopyDataReleaseCallback =
    staticCFunction { info: COpaquePointer? ->
        if (info != null) {
            info.asStableRef<CfZeroCopyDataBox>().dispose()
        }
    }

private val fileDescriptorCallbackTrampoline =
    staticCFunction { f: io.github.kotlinmania.corefoundation.cinterop.CFFileDescriptorRef?, callbackTypes: ULong, info: COpaquePointer? ->
        if (info != null) {
            val box = info.asStableRef<CfFileDescriptorBox>().get()
            box.callout?.invoke(f.toLong(), callbackTypes, box.userInfoPtr)
        }
    }

private val fileDescriptorReleaseCallback =
    staticCFunction { info: COpaquePointer? ->
        if (info != null) {
            info.asStableRef<CfFileDescriptorBox>().dispose()
        }
    }

private val runLoopTimerCallbackTrampoline =
    staticCFunction { timer: io.github.kotlinmania.corefoundation.cinterop.CFRunLoopTimerRef?, info: COpaquePointer? ->
        if (info != null) {
            val box = info.asStableRef<CfRunLoopTimerBox>().get()
            box.callout(timer.toLong(), box.userInfoPtr)
        }
    }

private val runLoopTimerReleaseCallback =
    staticCFunction { info: COpaquePointer? ->
        if (info != null) {
            info.asStableRef<CfRunLoopTimerBox>().dispose()
        }
    }

private val runLoopObserverCallbackTrampoline =
    staticCFunction { observer: io.github.kotlinmania.corefoundation.cinterop.CFRunLoopObserverRef?, activity: ULong, info: COpaquePointer? ->
        if (info != null) {
            val box = info.asStableRef<CfRunLoopObserverBox>().get()
            box.callout(observer.toLong(), activity, box.userInfoPtr)
        }
    }

private val runLoopObserverReleaseCallback =
    staticCFunction { info: COpaquePointer? ->
        if (info != null) {
            info.asStableRef<CfRunLoopObserverBox>().dispose()
        }
    }

internal actual object CfNative {
    actual fun createCfCleaner(rawPtr: Long, released: AtomicBoolean): Any? {
        if (rawPtr == 0L) return null
        val state = CfCleanupState(rawPtr, released)
        return createCleaner(state) { target ->
            if (target.released.compareAndSet(expectedValue = false, newValue = true)) {
                target.rawPtr.toCPointer<COpaque>()?.let { CFRelease(it) }
            }
        }
    }

    actual fun spawnThreadAndJoin(block: () -> Unit): CfThreadHandle =
        memScoped {
            val threadVar = alloc<cf_pthread_tVar>()
            val ref = StableRef.create(CfThreadBox(block))
            val rc = pthread_create(threadVar.ptr, null, pthreadTrampoline, ref.asCPointer())
            if (rc != 0) {
                ref.dispose()
                error("pthread_create failed with $rc")
            }
            val handle = checkNotNull(threadVar.value) { "pthread_create returned null handle" }
            PthreadHandle(handle)
        }

    actual fun posixOpen(path: String, oflag: Int, mode: Int): Int = cf_posix_open(path, oflag, mode)

    actual fun posixClose(fd: Int): Int = cf_posix_close(fd)

    // Base
    actual fun cfRetain(rawPtr: Long): Long = CFRetain(rawPtr.toCPointer<COpaque>()).toLong()

    actual fun cfRelease(rawPtr: Long) {
        rawPtr.toCPointer<COpaque>()?.let { CFRelease(it) }
    }

    actual fun cfGetTypeID(rawPtr: Long): ULong = CFGetTypeID(rawPtr.toCPointer<COpaque>())

    actual fun cfGetRetainCount(rawPtr: Long): Long = CFGetRetainCount(rawPtr.toCPointer<COpaque>())

    actual fun cfEqual(rawPtr1: Long, rawPtr2: Long): Boolean =
        CFEqual(rawPtr1.toCPointer<COpaque>(), rawPtr2.toCPointer<COpaque>()) != 0u.toUByte()

    actual fun cfHash(rawPtr: Long): ULong = CFHash(rawPtr.toCPointer<COpaque>())

    actual fun cfShow(rawPtr: Long) {
        CFShow(rawPtr.toCPointer<COpaque>())
    }

    actual fun cfCopyDescription(rawPtr: Long): Long =
        CFCopyDescription(rawPtr.toCPointer<COpaque>()).toLong()

    actual fun cfNullPtr(): Long = kCFNull.toLong()

    actual fun cfNullGetTypeID(): ULong = CFNullGetTypeID()

    actual fun cfAllocatorDefaultPtr(): Long = kCFAllocatorDefault.toLong()

    actual fun cfAllocatorSystemDefaultPtr(): Long = kCFAllocatorSystemDefault.toLong()

    actual fun cfAllocatorMallocPtr(): Long = kCFAllocatorMalloc.toLong()

    actual fun cfAllocatorMallocZonePtr(): Long = kCFAllocatorMallocZone.toLong()

    actual fun cfAllocatorNullPtr(): Long = kCFAllocatorNull.toLong()

    actual fun cfAllocatorUseContextPtr(): Long = kCFAllocatorUseContext.toLong()

    actual fun cfAllocatorGetTypeID(): ULong = CFAllocatorGetTypeID()

    actual fun cfAllocatorCreateDeallocator(
        infoPtr: Long,
        deallocate: ((ptr: Long, info: Long) -> Unit)?,
    ): Long =
        memScoped {
            val boxRef = StableRef.create(CfAllocatorDeallocateBox(infoPtr, deallocate))
            val ctx = alloc<CFAllocatorContext>()
            ctx.version = 0L
            ctx.info = boxRef.asCPointer()
            ctx.retain = null
            ctx.release = customAllocatorReleaseCallback
            ctx.copyDescription = null
            ctx.allocate = null
            ctx.reallocate = null
            ctx.deallocate = customAllocatorDeallocateCallback
            ctx.preferredSize = null
            val ref = CFAllocatorCreate(kCFAllocatorDefault, ctx.ptr)
            if (ref == null) {
                boxRef.dispose()
                0L
            } else {
                ref.toLong()
            }
        }

    // String
    actual fun cfStringGetTypeID(): ULong = CFStringGetTypeID()

    actual fun cfStringCreateWithBytes(
        bytes: ByteArray,
        encoding: UInt,
        isExternalRepresentation: Boolean,
    ): Long =
        if (bytes.isEmpty()) {
            CFStringCreateWithBytes(
                kCFAllocatorDefault,
                null,
                0L,
                encoding,
                isExternalRepresentation.toCfBool(),
            ).toLong()
        } else {
            bytes.usePinned { pinned ->
                CFStringCreateWithBytes(
                    kCFAllocatorDefault,
                    pinned.addressOf(0).reinterpret(),
                    bytes.size.toLong(),
                    encoding,
                    isExternalRepresentation.toCfBool(),
                ).toLong()
            }
        }

    actual fun cfStringGetLength(rawPtr: Long): Long = CFStringGetLength(rawPtr.toCPointer())

    actual fun cfStringToKotlinString(rawPtr: Long): String {
        val cfStr: io.github.kotlinmania.corefoundation.cinterop.CFStringRef = rawPtr.toCPointer() ?: return ""
        val cStr = CFStringGetCStringPtr(cfStr, UTF8_ENCODING)
        if (cStr != null) {
            return cStr.toKString()
        }
        val charLen = CFStringGetLength(cfStr)
        if (charLen == 0L) return ""
        return memScoped {
            val bytesRequired = alloc<CFIndexVar>()
            val measured =
                CFStringGetBytes(
                    cfStr,
                    CFRangeMake(0L, charLen),
                    UTF8_ENCODING,
                    0u,
                    0u,
                    null,
                    0L,
                    bytesRequired.ptr,
                )
            check(measured == charLen) { "Failed to measure CFString UTF-8 length" }
            if (bytesRequired.value == 0L) return@memScoped ""
            check(bytesRequired.value in 1..Int.MAX_VALUE.toLong()) { "CFString exceeds Int.MAX_VALUE bytes" }
            val buffer = ByteArray(bytesRequired.value.toInt())
            val bytesUsed = alloc<CFIndexVar>()
            buffer.usePinned { pinned ->
                val written =
                    CFStringGetBytes(
                        cfStr,
                        CFRangeMake(0L, charLen),
                        UTF8_ENCODING,
                        0u,
                        0u,
                        pinned.addressOf(0).reinterpret(),
                        buffer.size.toLong(),
                        bytesUsed.ptr,
                    )
                check(written == charLen) { "Failed to convert CFString to UTF-8" }
                check(bytesUsed.value == buffer.size.toLong()) { "Unexpected UTF-8 byte count" }
            }
            buffer.decodeToString()
        }
    }

    actual fun cfStringCompare(rawPtr1: Long, rawPtr2: Long, compareOptions: ULong): Long =
        CFStringCompare(rawPtr1.toCPointer(), rawPtr2.toCPointer(), compareOptions)

    // Boolean & Number
    actual fun cfBooleanTruePtr(): Long = kCFBooleanTrue.toLong()

    actual fun cfBooleanFalsePtr(): Long = kCFBooleanFalse.toLong()

    actual fun cfBooleanGetTypeID(): ULong = CFBooleanGetTypeID()

    actual fun cfBooleanGetValue(rawPtr: Long): Boolean =
        CFBooleanGetValue(rawPtr.toCPointer()) != 0u.toUByte()

    actual fun cfNumberGetTypeID(): ULong = CFNumberGetTypeID()

    actual fun cfNumberCreateI32(value: Int): Long =
        memScoped {
            val slot = alloc<IntVar>()
            slot.value = value
            CFNumberCreate(kCFAllocatorDefault, kCFNumberSInt32Type.toLong(), slot.ptr).toLong()
        }

    actual fun cfNumberCreateI64(value: Long): Long =
        memScoped {
            val slot = alloc<LongVar>()
            slot.value = value
            CFNumberCreate(kCFAllocatorDefault, kCFNumberSInt64Type.toLong(), slot.ptr).toLong()
        }

    actual fun cfNumberCreateF32(value: Float): Long =
        memScoped {
            val slot = alloc<FloatVar>()
            slot.value = value
            CFNumberCreate(kCFAllocatorDefault, kCFNumberFloat32Type.toLong(), slot.ptr).toLong()
        }

    actual fun cfNumberCreateF64(value: Double): Long =
        memScoped {
            val slot = alloc<DoubleVar>()
            slot.value = value
            CFNumberCreate(kCFAllocatorDefault, kCFNumberFloat64Type.toLong(), slot.ptr).toLong()
        }

    actual fun cfNumberGetI32(rawPtr: Long): Int? =
        memScoped {
            val slot = alloc<IntVar>()
            val ok = CFNumberGetValue(rawPtr.toCPointer(), kCFNumberSInt32Type.toLong(), slot.ptr)
            if (ok != 0u.toUByte()) slot.value else null
        }

    actual fun cfNumberGetI64(rawPtr: Long): Long? =
        memScoped {
            val slot = alloc<LongVar>()
            val ok = CFNumberGetValue(rawPtr.toCPointer(), kCFNumberSInt64Type.toLong(), slot.ptr)
            if (ok != 0u.toUByte()) slot.value else null
        }

    actual fun cfNumberGetF32(rawPtr: Long): Float? =
        memScoped {
            val slot = alloc<FloatVar>()
            val ok = CFNumberGetValue(rawPtr.toCPointer(), kCFNumberFloat32Type.toLong(), slot.ptr)
            if (ok != 0u.toUByte()) slot.value else null
        }

    actual fun cfNumberGetF64(rawPtr: Long): Double? =
        memScoped {
            val slot = alloc<DoubleVar>()
            val ok = CFNumberGetValue(rawPtr.toCPointer(), kCFNumberFloat64Type.toLong(), slot.ptr)
            if (ok != 0u.toUByte()) slot.value else null
        }

    actual fun cfNumberCompare(rawPtr1: Long, rawPtr2: Long): Long =
        CFNumberCompare(rawPtr1.toCPointer(), rawPtr2.toCPointer(), null)

    // Data
    actual fun cfDataGetTypeID(): ULong = CFDataGetTypeID()

    actual fun cfDataCreate(bytes: ByteArray): Long =
        if (bytes.isEmpty()) {
            CFDataCreate(kCFAllocatorDefault, null, 0L).toLong()
        } else {
            bytes.usePinned { pinned ->
                CFDataCreate(
                    kCFAllocatorDefault,
                    pinned.addressOf(0).reinterpret(),
                    bytes.size.toLong(),
                ).toLong()
            }
        }

    actual fun cfDataCreateZeroCopy(bytes: ByteArray, onDeallocate: () -> Unit): Long =
        memScoped {
            val nonEmpty = if (bytes.isEmpty()) ByteArray(1) else bytes
            val pinned = nonEmpty.pin()
            val boxRef = StableRef.create(CfZeroCopyDataBox(pinned, onDeallocate))
            val ctx = alloc<CFAllocatorContext>()
            ctx.version = 0L
            ctx.info = boxRef.asCPointer()
            ctx.retain = null
            ctx.release = zeroCopyDataReleaseCallback
            ctx.copyDescription = null
            ctx.allocate = null
            ctx.reallocate = null
            ctx.deallocate = zeroCopyDataDeallocateCallback
            ctx.preferredSize = null
            val allocator = CFAllocatorCreate(kCFAllocatorDefault, ctx.ptr)
            if (allocator == null) {
                pinned.unpin()
                boxRef.dispose()
                error("Failed to create zero-copy CFAllocator")
            }
            val ptr = if (bytes.isEmpty()) null else pinned.addressOf(0).reinterpret<UByteVarOfCompat>()
            val dataRef =
                CFDataCreateWithBytesNoCopy(
                    kCFAllocatorDefault,
                    ptr,
                    bytes.size.toLong(),
                    allocator,
                )
            CFRelease(allocator)
            if (dataRef == null) {
                error("Failed to create zero-copy CFData")
            }
            dataRef.toLong()
        }

    actual fun cfDataGetLength(rawPtr: Long): Long = CFDataGetLength(rawPtr.toCPointer())

    actual fun cfDataGetBytePtrRaw(rawPtr: Long): Long = CFDataGetBytePtr(rawPtr.toCPointer()).toLong()

    actual fun cfDataGetBytes(rawPtr: Long): ByteArray {
        val len = CFDataGetLength(rawPtr.toCPointer())
        if (len <= 0L) return ByteArray(0)
        check(len <= Int.MAX_VALUE.toLong()) { "CFData exceeds Int.MAX_VALUE bytes" }
        val result = ByteArray(len.toInt())
        result.usePinned { pinned ->
            CFDataGetBytes(
                rawPtr.toCPointer(),
                CFRangeMake(0L, len),
                pinned.addressOf(0).reinterpret(),
            )
        }
        return result
    }

    // Date
    actual fun cfAbsoluteTimeGetCurrent(): Double = CFAbsoluteTimeGetCurrent()

    actual fun cfDateGetTypeID(): ULong = CFDateGetTypeID()

    actual fun cfDateCreate(time: Double): Long = CFDateCreate(kCFAllocatorDefault, time).toLong()

    actual fun cfDateGetAbsoluteTime(rawPtr: Long): Double = CFDateGetAbsoluteTime(rawPtr.toCPointer())

    actual fun cfDateCompare(rawPtr1: Long, rawPtr2: Long): Long =
        CFDateCompare(rawPtr1.toCPointer(), rawPtr2.toCPointer(), null)

    // Array
    actual fun cfArrayGetTypeID(): ULong = CFArrayGetTypeID()

    actual fun cfArrayCreateCFTypes(rawPtrs: LongArray): Long =
        memScoped {
            if (rawPtrs.isEmpty()) {
                CFArrayCreate(kCFAllocatorDefault, null, 0L, kCFTypeArrayCallBacks.ptr).toLong()
            } else {
                val cValues = allocArray<COpaquePointerVar>(rawPtrs.size)
                for (i in rawPtrs.indices) {
                    cValues[i] = rawPtrs[i].toCPointer()
                }
                CFArrayCreate(
                    kCFAllocatorDefault,
                    cValues,
                    rawPtrs.size.toLong(),
                    kCFTypeArrayCallBacks.ptr,
                ).toLong()
            }
        }

    actual fun cfArrayCreateRawValues(rawValues: LongArray): Long =
        memScoped {
            if (rawValues.isEmpty()) {
                CFArrayCreate(kCFAllocatorDefault, null, 0L, null).toLong()
            } else {
                val cValues = allocArray<COpaquePointerVar>(rawValues.size)
                for (i in rawValues.indices) {
                    cValues[i] = rawValues[i].toCPointer()
                }
                CFArrayCreate(kCFAllocatorDefault, cValues, rawValues.size.toLong(), null).toLong()
            }
        }

    actual fun cfArrayGetCount(rawPtr: Long): Long = CFArrayGetCount(rawPtr.toCPointer())

    actual fun cfArrayGetValueAtIndex(rawPtr: Long, index: Long): Long =
        CFArrayGetValueAtIndex(rawPtr.toCPointer(), index).toLong()

    actual fun cfArrayGetValues(rawPtr: Long, location: Long, length: Long): LongArray {
        if (length <= 0L) return LongArray(0)
        check(length <= Int.MAX_VALUE.toLong()) { "CFArray range exceeds Int.MAX_VALUE" }
        val count = length.toInt()
        return memScoped {
            val out = allocArray<COpaquePointerVar>(count)
            CFArrayGetValues(rawPtr.toCPointer(), CFRangeMake(location, length), out)
            LongArray(count) { i -> out[i].toLong() }
        }
    }

    // Dictionary
    actual fun cfDictionaryGetTypeID(): ULong = CFDictionaryGetTypeID()

    actual fun cfDictionaryCreateCFTypes(keys: LongArray, values: LongArray): Long =
        memScoped {
            require(keys.size == values.size) { "Keys and values must have equal length" }
            if (keys.isEmpty()) {
                CFDictionaryCreate(
                    kCFAllocatorDefault,
                    null,
                    null,
                    0L,
                    kCFTypeDictionaryKeyCallBacks.ptr,
                    kCFTypeDictionaryValueCallBacks.ptr,
                ).toLong()
            } else {
                val cKeys = allocArray<COpaquePointerVar>(keys.size)
                val cVals = allocArray<COpaquePointerVar>(values.size)
                for (i in keys.indices) {
                    cKeys[i] = keys[i].toCPointer()
                    cVals[i] = values[i].toCPointer()
                }
                CFDictionaryCreate(
                    kCFAllocatorDefault,
                    cKeys,
                    cVals,
                    keys.size.toLong(),
                    kCFTypeDictionaryKeyCallBacks.ptr,
                    kCFTypeDictionaryValueCallBacks.ptr,
                ).toLong()
            }
        }

    actual fun cfDictionaryCreateMutable(capacity: Long): Long =
        CFDictionaryCreateMutable(
            kCFAllocatorDefault,
            capacity,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr,
        ).toLong()

    actual fun cfDictionaryCreateMutableCopy(capacity: Long, dictRawPtr: Long): Long =
        CFDictionaryCreateMutableCopy(kCFAllocatorDefault, capacity, dictRawPtr.toCPointer()).toLong()

    actual fun cfDictionaryGetCount(rawPtr: Long): Long = CFDictionaryGetCount(rawPtr.toCPointer())

    actual fun cfDictionaryContainsKey(rawPtr: Long, keyRawPtr: Long): Boolean =
        CFDictionaryContainsKey(rawPtr.toCPointer(), keyRawPtr.toCPointer<COpaque>()) != 0u.toUByte()

    actual fun cfDictionaryFindValue(rawPtr: Long, keyRawPtr: Long): CfFoundValue =
        memScoped {
            val outVal = alloc<COpaquePointerVar>()
            val ok =
                CFDictionaryGetValueIfPresent(
                    rawPtr.toCPointer(),
                    keyRawPtr.toCPointer<COpaque>(),
                    outVal.ptr,
                )
            CfFoundValue(ok != 0u.toUByte(), outVal.value.toLong())
        }

    actual fun cfDictionaryGetKeysAndValues(rawPtr: Long): CfKeysValuesRaw {
        val len = CFDictionaryGetCount(rawPtr.toCPointer())
        if (len <= 0L) return CfKeysValuesRaw(LongArray(0), LongArray(0))
        check(len <= Int.MAX_VALUE.toLong()) { "CFDictionary count exceeds Int.MAX_VALUE" }
        val count = len.toInt()
        return memScoped {
            val cKeys = allocArray<COpaquePointerVar>(count)
            val cVals = allocArray<COpaquePointerVar>(count)
            CFDictionaryGetKeysAndValues(rawPtr.toCPointer(), cKeys, cVals)
            CfKeysValuesRaw(
                LongArray(count) { i -> cKeys[i].toLong() },
                LongArray(count) { i -> cVals[i].toLong() },
            )
        }
    }

    actual fun cfDictionaryAddValue(rawPtr: Long, keyRawPtr: Long, valueRawPtr: Long) {
        CFDictionaryAddValue(
            rawPtr.toCPointer(),
            keyRawPtr.toCPointer<COpaque>(),
            valueRawPtr.toCPointer<COpaque>(),
        )
    }

    actual fun cfDictionarySetValue(rawPtr: Long, keyRawPtr: Long, valueRawPtr: Long) {
        CFDictionarySetValue(
            rawPtr.toCPointer(),
            keyRawPtr.toCPointer<COpaque>(),
            valueRawPtr.toCPointer<COpaque>(),
        )
    }

    actual fun cfDictionaryReplaceValue(rawPtr: Long, keyRawPtr: Long, valueRawPtr: Long) {
        CFDictionaryReplaceValue(
            rawPtr.toCPointer(),
            keyRawPtr.toCPointer<COpaque>(),
            valueRawPtr.toCPointer<COpaque>(),
        )
    }

    actual fun cfDictionaryRemoveValue(rawPtr: Long, keyRawPtr: Long) {
        CFDictionaryRemoveValue(rawPtr.toCPointer(), keyRawPtr.toCPointer<COpaque>())
    }

    actual fun cfDictionaryRemoveAllValues(rawPtr: Long) {
        CFDictionaryRemoveAllValues(rawPtr.toCPointer())
    }

    // Set
    actual fun cfSetGetTypeID(): ULong = CFSetGetTypeID()

    actual fun cfSetCreateCFTypes(rawPtrs: LongArray): Long =
        memScoped {
            if (rawPtrs.isEmpty()) {
                CFSetCreate(kCFAllocatorDefault, null, 0L, kCFTypeSetCallBacks.ptr).toLong()
            } else {
                val cValues = allocArray<COpaquePointerVar>(rawPtrs.size)
                for (i in rawPtrs.indices) {
                    cValues[i] = rawPtrs[i].toCPointer()
                }
                CFSetCreate(
                    kCFAllocatorDefault,
                    cValues,
                    rawPtrs.size.toLong(),
                    kCFTypeSetCallBacks.ptr,
                ).toLong()
            }
        }

    actual fun cfSetGetCount(rawPtr: Long): Long = CFSetGetCount(rawPtr.toCPointer())

    actual fun cfSetContainsValue(rawPtr: Long, valueRawPtr: Long): Boolean =
        CFSetContainsValue(rawPtr.toCPointer(), valueRawPtr.toCPointer<COpaque>()) != 0u.toUByte()

    actual fun cfSetGetValues(rawPtr: Long): LongArray {
        val len = CFSetGetCount(rawPtr.toCPointer())
        if (len <= 0L) return LongArray(0)
        check(len <= Int.MAX_VALUE.toLong()) { "CFSet count exceeds Int.MAX_VALUE" }
        val count = len.toInt()
        return memScoped {
            val out = allocArray<COpaquePointerVar>(count)
            CFSetGetValues(rawPtr.toCPointer(), out)
            LongArray(count) { i -> out[i].toLong() }
        }
    }

    // CharacterSet
    actual fun cfCharacterSetGetTypeID(): ULong = CFCharacterSetGetTypeID()

    actual fun cfCharacterSetGetPredefined(setId: Long): Long = CFCharacterSetGetPredefined(setId).toLong()

    actual fun cfCharacterSetCreateWithCharactersInRange(location: Long, length: Long): Long =
        CFCharacterSetCreateWithCharactersInRange(kCFAllocatorDefault, CFRangeMake(location, length)).toLong()

    actual fun cfCharacterSetCreateWithCharactersInString(stringRawPtr: Long): Long =
        CFCharacterSetCreateWithCharactersInString(kCFAllocatorDefault, stringRawPtr.toCPointer()).toLong()

    actual fun cfCharacterSetIsLongCharacterMember(rawPtr: Long, theChar: UInt): Boolean =
        CFCharacterSetIsLongCharacterMember(rawPtr.toCPointer(), theChar) != 0u.toUByte()

    // AttributedString
    actual fun cfAttributedStringGetTypeID(): ULong = CFAttributedStringGetTypeID()

    actual fun cfAttributedStringCreate(stringRawPtr: Long, attributesRawPtr: Long): Long =
        CFAttributedStringCreate(
            kCFAllocatorDefault,
            stringRawPtr.toCPointer(),
            attributesRawPtr.toCPointer(),
        ).toLong()

    actual fun cfAttributedStringCreateMutable(maxLength: Long): Long =
        CFAttributedStringCreateMutable(kCFAllocatorDefault, maxLength).toLong()

    actual fun cfAttributedStringGetLength(rawPtr: Long): Long =
        CFAttributedStringGetLength(rawPtr.toCPointer())

    actual fun cfAttributedStringGetString(rawPtr: Long): Long =
        CFAttributedStringGetString(rawPtr.toCPointer()).toLong()

    actual fun cfAttributedStringReplaceString(
        rawPtr: Long,
        location: Long,
        length: Long,
        replacementRawPtr: Long,
    ) {
        CFAttributedStringReplaceString(
            rawPtr.toCPointer(),
            CFRangeMake(location, length),
            replacementRawPtr.toCPointer(),
        )
    }

    actual fun cfAttributedStringSetAttribute(
        rawPtr: Long,
        location: Long,
        length: Long,
        attrNameRawPtr: Long,
        valueRawPtr: Long,
    ) {
        CFAttributedStringSetAttribute(
            rawPtr.toCPointer(),
            CFRangeMake(location, length),
            attrNameRawPtr.toCPointer(),
            valueRawPtr.toCPointer<COpaque>(),
        )
    }

    actual fun cfAttributedStringGetAttribute(rawPtr: Long, loc: Long, attrNameRawPtr: Long): Long =
        CFAttributedStringGetAttribute(
            rawPtr.toCPointer(),
            loc,
            attrNameRawPtr.toCPointer(),
            null,
        ).toLong()

    // Error
    actual fun cfErrorDomainPOSIXPtr(): Long = kCFErrorDomainPOSIX.toLong()

    actual fun cfErrorDomainOSStatusPtr(): Long = kCFErrorDomainOSStatus.toLong()

    actual fun cfErrorDomainMachPtr(): Long = kCFErrorDomainMach.toLong()

    actual fun cfErrorDomainCocoaPtr(): Long = kCFErrorDomainCocoa.toLong()

    actual fun cfErrorGetTypeID(): ULong = CFErrorGetTypeID()

    actual fun cfErrorCreate(domainRawPtr: Long, code: Long, userInfoRawPtr: Long): Long =
        CFErrorCreate(
            kCFAllocatorDefault,
            domainRawPtr.toCPointer(),
            code,
            userInfoRawPtr.toCPointer(),
        ).toLong()

    actual fun cfErrorGetDomain(rawPtr: Long): Long = CFErrorGetDomain(rawPtr.toCPointer()).toLong()

    actual fun cfErrorGetCode(rawPtr: Long): Long = CFErrorGetCode(rawPtr.toCPointer())

    actual fun cfErrorCopyDescription(rawPtr: Long): Long = CFErrorCopyDescription(rawPtr.toCPointer()).toLong()

    actual fun cfErrorCopyUserInfo(rawPtr: Long): Long = CFErrorCopyUserInfo(rawPtr.toCPointer()).toLong()

    // URL
    actual fun cfUrlGetTypeID(): ULong = CFURLGetTypeID()

    actual fun cfUrlCreateWithString(urlStringRawPtr: Long, baseUrlRawPtr: Long): Long =
        CFURLCreateWithString(
            kCFAllocatorDefault,
            urlStringRawPtr.toCPointer(),
            baseUrlRawPtr.toCPointer(),
        ).toLong()

    actual fun cfUrlCreateFromFileSystemRepresentation(pathBytes: ByteArray, isDirectory: Boolean): Long =
        if (pathBytes.isEmpty()) {
            0L
        } else {
            pathBytes.usePinned { pinned ->
                CFURLCreateFromFileSystemRepresentation(
                    kCFAllocatorDefault,
                    pinned.addressOf(0).reinterpret(),
                    pathBytes.size.toLong(),
                    isDirectory.toCfBool(),
                ).toLong()
            }
        }

    actual fun cfUrlCreateWithFileSystemPath(
        filePathRawPtr: Long,
        pathStyle: Long,
        isDirectory: Boolean,
    ): Long =
        CFURLCreateWithFileSystemPath(
            kCFAllocatorDefault,
            filePathRawPtr.toCPointer(),
            pathStyle,
            isDirectory.toCfBool(),
        ).toLong()

    actual fun cfUrlCreateWithFileSystemPathRelativeToBase(
        filePathRawPtr: Long,
        pathStyle: Long,
        isDirectory: Boolean,
        baseUrlRawPtr: Long,
    ): Long =
        CFURLCreateWithFileSystemPathRelativeToBase(
            kCFAllocatorDefault,
            filePathRawPtr.toCPointer(),
            pathStyle,
            isDirectory.toCfBool(),
            baseUrlRawPtr.toCPointer(),
        ).toLong()

    actual fun cfUrlGetFileSystemRepresentation(
        rawPtr: Long,
        resolveAgainstBase: Boolean,
        maxBufLen: Int,
    ): ByteArray? {
        val buf = ByteArray(maxBufLen)
        val ok =
            buf.usePinned { pinned ->
                CFURLGetFileSystemRepresentation(
                    rawPtr.toCPointer(),
                    resolveAgainstBase.toCfBool(),
                    pinned.addressOf(0).reinterpret(),
                    buf.size.toLong(),
                )
            }
        if (ok == 0u.toUByte()) return null
        val nulIndex = buf.indexOf(0.toByte())
        val actualLen = if (nulIndex >= 0) nulIndex else buf.size
        return buf.copyOfRange(0, actualLen)
    }

    actual fun cfUrlGetString(rawPtr: Long): Long = CFURLGetString(rawPtr.toCPointer()).toLong()

    actual fun cfUrlCopyFileSystemPath(rawPtr: Long, pathStyle: Long): Long =
        CFURLCopyFileSystemPath(rawPtr.toCPointer(), pathStyle).toLong()

    actual fun cfUrlCopyAbsoluteURL(rawPtr: Long): Long = CFURLCopyAbsoluteURL(rawPtr.toCPointer()).toLong()

    actual fun cfUrlGetBytesLength(rawPtr: Long): Long = CFURLGetBytes(rawPtr.toCPointer(), null, 0L)

    actual fun cfUrlGetBytes(rawPtr: Long): ByteArray {
        val len = CFURLGetBytes(rawPtr.toCPointer(), null, 0L)
        if (len <= 0L) return ByteArray(0)
        check(len <= Int.MAX_VALUE.toLong()) { "CFURL bytes exceed Int.MAX_VALUE" }
        val buf = ByteArray(len.toInt())
        buf.usePinned { pinned ->
            CFURLGetBytes(rawPtr.toCPointer(), pinned.addressOf(0).reinterpret(), buf.size.toLong())
        }
        return buf
    }

    // Bundle
    actual fun cfBundleGetTypeID(): ULong = CFBundleGetTypeID()

    actual fun cfBundleCreate(bundleUrlRawPtr: Long): Long =
        CFBundleCreate(kCFAllocatorDefault, bundleUrlRawPtr.toCPointer()).toLong()

    actual fun cfBundleGetBundleWithIdentifier(identifierRawPtr: Long): Long =
        CFBundleGetBundleWithIdentifier(identifierRawPtr.toCPointer()).toLong()

    actual fun cfBundleGetFunctionPointerForName(rawPtr: Long, functionNameRawPtr: Long): Long =
        CFBundleGetFunctionPointerForName(rawPtr.toCPointer(), functionNameRawPtr.toCPointer()).toLong()

    actual fun cfBundleGetMainBundle(): Long = CFBundleGetMainBundle().toLong()

    actual fun cfBundleGetInfoDictionary(rawPtr: Long): Long =
        CFBundleGetInfoDictionary(rawPtr.toCPointer()).toLong()

    actual fun cfBundleCopyExecutableURL(rawPtr: Long): Long =
        CFBundleCopyExecutableURL(rawPtr.toCPointer()).toLong()

    actual fun cfBundleCopyBundleURL(rawPtr: Long): Long =
        CFBundleCopyBundleURL(rawPtr.toCPointer()).toLong()

    actual fun cfBundleCopyResourcesDirectoryURL(rawPtr: Long): Long =
        CFBundleCopyResourcesDirectoryURL(rawPtr.toCPointer()).toLong()

    actual fun cfBundleCopyPrivateFrameworksURL(rawPtr: Long): Long =
        CFBundleCopyPrivateFrameworksURL(rawPtr.toCPointer()).toLong()

    actual fun cfBundleCopySharedSupportURL(rawPtr: Long): Long =
        CFBundleCopySharedSupportURL(rawPtr.toCPointer()).toLong()

    // PropertyList
    actual fun cfPropertyListCreateWithData(dataRawPtr: Long, options: ULong): CfPropertyListReadRaw =
        memScoped {
            val formatVar = alloc<CFPropertyListFormatVar>()
            val errorVar = alloc<CFErrorRefVar>()
            val plist =
                CFPropertyListCreateWithData(
                    kCFAllocatorDefault,
                    dataRawPtr.toCPointer(),
                    options,
                    formatVar.ptr,
                    errorVar.ptr,
                )
            CfPropertyListReadRaw(plist.toLong(), formatVar.value, errorVar.value.toLong())
        }

    actual fun cfPropertyListCreateData(
        plistRawPtr: Long,
        format: Long,
        options: ULong,
    ): CfPropertyListWriteRaw =
        memScoped {
            val errorVar = alloc<CFErrorRefVar>()
            val data =
                CFPropertyListCreateData(
                    kCFAllocatorDefault,
                    plistRawPtr.toCPointer<COpaque>(),
                    format,
                    options,
                    errorVar.ptr,
                )
            CfPropertyListWriteRaw(data.toLong(), errorVar.value.toLong())
        }

    actual fun cfPropertyListIsValid(plistRawPtr: Long, format: Long): Boolean =
        CFPropertyListIsValid(plistRawPtr.toCPointer<COpaque>(), format) != 0u.toUByte()

    // TimeZone
    actual fun cfTimeZoneGetTypeID(): ULong = CFTimeZoneGetTypeID()

    actual fun cfTimeZoneCopyDefault(): Long = CFTimeZoneCopyDefault().toLong()

    actual fun cfTimeZoneCopySystem(): Long = CFTimeZoneCopySystem().toLong()

    actual fun cfTimeZoneResetSystem() {
        CFTimeZoneResetSystem()
    }

    actual fun cfTimeZoneCreateWithTimeIntervalFromGMT(interval: Double): Long =
        CFTimeZoneCreateWithTimeIntervalFromGMT(kCFAllocatorDefault, interval).toLong()

    actual fun cfTimeZoneCreateWithName(nameRawPtr: Long, tryAbbrev: Boolean): Long =
        CFTimeZoneCreateWithName(
            kCFAllocatorDefault,
            nameRawPtr.toCPointer(),
            tryAbbrev.toCfBool(),
        ).toLong()

    actual fun cfTimeZoneGetSecondsFromGMT(rawPtr: Long, absTime: Double): Double =
        CFTimeZoneGetSecondsFromGMT(rawPtr.toCPointer(), absTime)

    actual fun cfTimeZoneGetName(rawPtr: Long): Long = CFTimeZoneGetName(rawPtr.toCPointer()).toLong()

    // UUID
    actual fun cfUuidGetTypeID(): ULong = CFUUIDGetTypeID()

    actual fun cfUuidCreate(): Long = CFUUIDCreate(kCFAllocatorDefault).toLong()

    actual fun cfUuidCreateFromBytes(bytes: ByteArray): Long {
        require(bytes.size == 16) { "UUID byte array must be 16 bytes" }
        val cBytes =
            cValue<CFUUIDBytes> {
                byte0 = bytes[0].toUByte()
                byte1 = bytes[1].toUByte()
                byte2 = bytes[2].toUByte()
                byte3 = bytes[3].toUByte()
                byte4 = bytes[4].toUByte()
                byte5 = bytes[5].toUByte()
                byte6 = bytes[6].toUByte()
                byte7 = bytes[7].toUByte()
                byte8 = bytes[8].toUByte()
                byte9 = bytes[9].toUByte()
                byte10 = bytes[10].toUByte()
                byte11 = bytes[11].toUByte()
                byte12 = bytes[12].toUByte()
                byte13 = bytes[13].toUByte()
                byte14 = bytes[14].toUByte()
                byte15 = bytes[15].toUByte()
            }
        return CFUUIDCreateFromUUIDBytes(kCFAllocatorDefault, cBytes).toLong()
    }

    actual fun cfUuidGetBytes(rawPtr: Long): ByteArray =
        CFUUIDGetUUIDBytes(rawPtr.toCPointer()).useContents {
            byteArrayOf(
                byte0.toByte(),
                byte1.toByte(),
                byte2.toByte(),
                byte3.toByte(),
                byte4.toByte(),
                byte5.toByte(),
                byte6.toByte(),
                byte7.toByte(),
                byte8.toByte(),
                byte9.toByte(),
                byte10.toByte(),
                byte11.toByte(),
                byte12.toByte(),
                byte13.toByte(),
                byte14.toByte(),
                byte15.toByte(),
            )
        }

    actual fun cfUuidCreateString(rawPtr: Long): Long =
        CFUUIDCreateString(kCFAllocatorDefault, rawPtr.toCPointer()).toLong()

    // FileDescriptor
    actual fun cfFileDescriptorGetTypeID(): ULong = CFFileDescriptorGetTypeID()

    actual fun cfFileDescriptorCreate(
        fd: Int,
        closeOnInvalidate: Boolean,
        userInfoPtr: Long,
        callout: ((fdRawPtr: Long, callbackTypes: ULong, infoPtr: Long) -> Unit)?,
    ): Long =
        memScoped {
            val boxRef = StableRef.create(CfFileDescriptorBox(userInfoPtr, callout))
            val ctx = alloc<CFFileDescriptorContext>()
            ctx.version = 0L
            ctx.info = boxRef.asCPointer()
            ctx.retain = null
            ctx.release = fileDescriptorReleaseCallback
            ctx.copyDescription = null
            val ref =
                CFFileDescriptorCreate(
                    kCFAllocatorDefault,
                    fd,
                    closeOnInvalidate.toCfBool(),
                    if (callout != null) fileDescriptorCallbackTrampoline else null,
                    ctx.ptr,
                )
            if (ref == null) {
                boxRef.dispose()
                0L
            } else {
                ref.toLong()
            }
        }

    actual fun cfFileDescriptorGetNativeDescriptor(rawPtr: Long): Int =
        CFFileDescriptorGetNativeDescriptor(rawPtr.toCPointer())

    actual fun cfFileDescriptorGetContextInfo(rawPtr: Long): Long =
        memScoped {
            val ctx = alloc<CFFileDescriptorContext>()
            CFFileDescriptorGetContext(rawPtr.toCPointer(), ctx.ptr)
            val info = ctx.info ?: return@memScoped 0L
            info.asStableRef<CfFileDescriptorBox>().get().userInfoPtr
        }

    actual fun cfFileDescriptorEnableCallBacks(rawPtr: Long, callbackTypes: ULong) {
        CFFileDescriptorEnableCallBacks(rawPtr.toCPointer(), callbackTypes)
    }

    actual fun cfFileDescriptorDisableCallBacks(rawPtr: Long, callbackTypes: ULong) {
        CFFileDescriptorDisableCallBacks(rawPtr.toCPointer(), callbackTypes)
    }

    actual fun cfFileDescriptorInvalidate(rawPtr: Long) {
        CFFileDescriptorInvalidate(rawPtr.toCPointer())
    }

    actual fun cfFileDescriptorIsValid(rawPtr: Long): Boolean =
        CFFileDescriptorIsValid(rawPtr.toCPointer()) != 0u.toUByte()

    actual fun cfFileDescriptorCreateRunLoopSource(rawPtr: Long, order: Long): Long =
        CFFileDescriptorCreateRunLoopSource(kCFAllocatorDefault, rawPtr.toCPointer(), order).toLong()

    // MachPort
    actual fun cfMachPortGetTypeID(): ULong = CFMachPortGetTypeID()

    actual fun cfMachPortCreateRunLoopSource(rawPtr: Long, order: Long): Long =
        CFMachPortCreateRunLoopSource(kCFAllocatorDefault, rawPtr.toCPointer(), order).toLong()

    actual fun cfMachPortGetPort(rawPtr: Long): UInt = CFMachPortGetPort(rawPtr.toCPointer())

    actual fun cfMachPortInvalidate(rawPtr: Long) {
        CFMachPortInvalidate(rawPtr.toCPointer())
    }

    actual fun cfMachPortIsValid(rawPtr: Long): Boolean =
        CFMachPortIsValid(rawPtr.toCPointer()) != 0u.toUByte()

    // RunLoop
    actual fun cfRunLoopDefaultModePtr(): Long = kCFRunLoopDefaultMode.toLong()

    actual fun cfRunLoopCommonModesPtr(): Long = kCFRunLoopCommonModes.toLong()

    actual fun cfRunLoopGetTypeID(): ULong = CFRunLoopGetTypeID()

    actual fun cfRunLoopGetCurrent(): Long = CFRunLoopGetCurrent().toLong()

    actual fun cfRunLoopGetMain(): Long = CFRunLoopGetMain().toLong()

    actual fun cfRunLoopRun() {
        CFRunLoopRun()
    }

    actual fun cfRunLoopRunInMode(
        modeRawPtr: Long,
        seconds: Double,
        returnAfterSourceHandled: Boolean,
    ): Int = CFRunLoopRunInMode(modeRawPtr.toCPointer(), seconds, returnAfterSourceHandled.toCfBool())

    actual fun cfRunLoopStop(rawPtr: Long) {
        CFRunLoopStop(rawPtr.toCPointer())
    }

    actual fun cfRunLoopWakeUp(rawPtr: Long) {
        CFRunLoopWakeUp(rawPtr.toCPointer())
    }

    actual fun cfRunLoopCopyCurrentMode(rawPtr: Long): Long =
        CFRunLoopCopyCurrentMode(rawPtr.toCPointer()).toLong()

    actual fun cfRunLoopContainsTimer(rawPtr: Long, timerRawPtr: Long, modeRawPtr: Long): Boolean =
        CFRunLoopContainsTimer(
            rawPtr.toCPointer(),
            timerRawPtr.toCPointer(),
            modeRawPtr.toCPointer(),
        ) != 0u.toUByte()

    actual fun cfRunLoopAddTimer(rawPtr: Long, timerRawPtr: Long, modeRawPtr: Long) {
        CFRunLoopAddTimer(rawPtr.toCPointer(), timerRawPtr.toCPointer(), modeRawPtr.toCPointer())
    }

    actual fun cfRunLoopRemoveTimer(rawPtr: Long, timerRawPtr: Long, modeRawPtr: Long) {
        CFRunLoopRemoveTimer(rawPtr.toCPointer(), timerRawPtr.toCPointer(), modeRawPtr.toCPointer())
    }

    actual fun cfRunLoopContainsSource(rawPtr: Long, sourceRawPtr: Long, modeRawPtr: Long): Boolean =
        CFRunLoopContainsSource(
            rawPtr.toCPointer(),
            sourceRawPtr.toCPointer(),
            modeRawPtr.toCPointer(),
        ) != 0u.toUByte()

    actual fun cfRunLoopAddSource(rawPtr: Long, sourceRawPtr: Long, modeRawPtr: Long) {
        CFRunLoopAddSource(rawPtr.toCPointer(), sourceRawPtr.toCPointer(), modeRawPtr.toCPointer())
    }

    actual fun cfRunLoopRemoveSource(rawPtr: Long, sourceRawPtr: Long, modeRawPtr: Long) {
        CFRunLoopRemoveSource(rawPtr.toCPointer(), sourceRawPtr.toCPointer(), modeRawPtr.toCPointer())
    }

    actual fun cfRunLoopContainsObserver(rawPtr: Long, observerRawPtr: Long, modeRawPtr: Long): Boolean =
        CFRunLoopContainsObserver(
            rawPtr.toCPointer(),
            observerRawPtr.toCPointer(),
            modeRawPtr.toCPointer(),
        ) != 0u.toUByte()

    actual fun cfRunLoopAddObserver(rawPtr: Long, observerRawPtr: Long, modeRawPtr: Long) {
        CFRunLoopAddObserver(rawPtr.toCPointer(), observerRawPtr.toCPointer(), modeRawPtr.toCPointer())
    }

    actual fun cfRunLoopRemoveObserver(rawPtr: Long, observerRawPtr: Long, modeRawPtr: Long) {
        CFRunLoopRemoveObserver(rawPtr.toCPointer(), observerRawPtr.toCPointer(), modeRawPtr.toCPointer())
    }

    actual fun cfRunLoopTimerGetTypeID(): ULong = CFRunLoopTimerGetTypeID()

    actual fun cfRunLoopTimerCreate(
        fireDate: Double,
        interval: Double,
        flags: ULong,
        order: Long,
        userInfoPtr: Long,
        callout: (timerRawPtr: Long, infoPtr: Long) -> Unit,
    ): Long =
        memScoped {
            val boxRef = StableRef.create(CfRunLoopTimerBox(userInfoPtr, callout))
            val ctx = alloc<CFRunLoopTimerContext>()
            ctx.version = 0L
            ctx.info = boxRef.asCPointer()
            ctx.retain = null
            ctx.release = runLoopTimerReleaseCallback
            ctx.copyDescription = null
            val ref =
                CFRunLoopTimerCreate(
                    kCFAllocatorDefault,
                    fireDate,
                    interval,
                    flags,
                    order,
                    runLoopTimerCallbackTrampoline,
                    ctx.ptr,
                )
            if (ref == null) {
                boxRef.dispose()
                0L
            } else {
                ref.toLong()
            }
        }

    actual fun cfRunLoopTimerInvalidate(rawPtr: Long) {
        CFRunLoopTimerInvalidate(rawPtr.toCPointer())
    }

    actual fun cfRunLoopTimerIsValid(rawPtr: Long): Boolean =
        CFRunLoopTimerIsValid(rawPtr.toCPointer()) != 0u.toUByte()

    actual fun cfRunLoopSourceGetTypeID(): ULong = CFRunLoopSourceGetTypeID()

    actual fun cfRunLoopSourceInvalidate(rawPtr: Long) {
        CFRunLoopSourceInvalidate(rawPtr.toCPointer())
    }

    actual fun cfRunLoopSourceIsValid(rawPtr: Long): Boolean =
        CFRunLoopSourceIsValid(rawPtr.toCPointer()) != 0u.toUByte()

    actual fun cfRunLoopSourceSignal(rawPtr: Long) {
        CFRunLoopSourceSignal(rawPtr.toCPointer())
    }

    actual fun cfRunLoopObserverGetTypeID(): ULong = CFRunLoopObserverGetTypeID()

    actual fun cfRunLoopObserverCreate(
        activities: ULong,
        repeats: Boolean,
        order: Long,
        userInfoPtr: Long,
        callout: (observerRawPtr: Long, activity: ULong, infoPtr: Long) -> Unit,
    ): Long =
        memScoped {
            val boxRef = StableRef.create(CfRunLoopObserverBox(userInfoPtr, callout))
            val ctx = alloc<CFRunLoopObserverContext>()
            ctx.version = 0L
            ctx.info = boxRef.asCPointer()
            ctx.retain = null
            ctx.release = runLoopObserverReleaseCallback
            ctx.copyDescription = null
            val ref =
                CFRunLoopObserverCreate(
                    kCFAllocatorDefault,
                    activities,
                    repeats.toCfBool(),
                    order,
                    runLoopObserverCallbackTrampoline,
                    ctx.ptr,
                )
            if (ref == null) {
                boxRef.dispose()
                0L
            } else {
                ref.toLong()
            }
        }

    actual fun cfRunLoopObserverInvalidate(rawPtr: Long) {
        CFRunLoopObserverInvalidate(rawPtr.toCPointer())
    }

    actual fun cfRunLoopObserverIsValid(rawPtr: Long): Boolean =
        CFRunLoopObserverIsValid(rawPtr.toCPointer()) != 0u.toUByte()
}

private typealias UByteVarOfCompat = kotlinx.cinterop.UByteVar
