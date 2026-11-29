// port-lint: source runloop.rs
package io.github.kotlinmania.corefoundation.runloop

import io.github.kotlinmania.corefoundation.CFAbsoluteTime
import io.github.kotlinmania.corefoundation.CFRelease
import io.github.kotlinmania.corefoundation.CFRetain
import io.github.kotlinmania.corefoundation.CFTimeInterval
import io.github.kotlinmania.corefoundation.CFTypeID
import io.github.kotlinmania.corefoundation.CFTypeRef
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.base.TCFType
import io.github.kotlinmania.corefoundation.base.ToVoid
import io.github.kotlinmania.corefoundation.base.toVoid
import io.github.kotlinmania.corefoundation.filedescriptor.CFFileDescriptor
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundationsys.base.CFIndex
import io.github.kotlinmania.corefoundationsys.base.CFOptionFlags
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.corefoundationsys.string.CFStringRef
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull

public typealias CFRunLoopMode = CFStringRef

public open class CFRunLoop(
    public var value: CFRunLoopRef,
) : TCFType<CFRunLoop, CFRunLoopRef>, ToVoid<CFRunLoop>, ConcreteCFType<CFRunLoop, Any>, AutoCloseable {
    public var field0: CFRunLoopRef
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

    public override fun asConcreteTypeRef(): CFRunLoopRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFRunLoop = CFRunLoop.wrapUnderGetRule(this.value)

    public open fun eq(other: CFRunLoop): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFRunLoop(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun fmt(f: StringBuilder) {
        this.asCftype().fmt(f)
    }

    // https://github.com/servo/core-foundation-rs/issues/550

    public open fun stop() {
        run {
            CFRunLoopStop(this.value)
        }
    }

    public open fun currentMode(): String? {
        return run {
            val stringRef = CFRunLoopCopyCurrentMode(this.value)
            if (stringRef.isNull()) {
                return null
            }
            val cfString: CFString = TCFType.wrapUnderCreateRule(stringRef)
            cfString.toString()
        }
    }

    public open fun containsTimer(timer: CFRunLoopTimer, mode: CFRunLoopMode): Boolean = CFRunLoopContainsTimer(this.value, timer.value, mode) != 0

    public open fun addTimer(timer: CFRunLoopTimer, mode: CFRunLoopMode) {
        run {
            CFRunLoopAddTimer(this.value, timer.value, mode)
        }
    }

    public open fun removeTimer(timer: CFRunLoopTimer, mode: CFRunLoopMode) {
        run {
            CFRunLoopRemoveTimer(this.value, timer.value, mode)
        }
    }

    public open fun containsSource(source: CFRunLoopSource, mode: CFRunLoopMode): Boolean = CFRunLoopContainsSource(this.value, source.value, mode) != 0

    public open fun addSource(source: CFRunLoopSource, mode: CFRunLoopMode) {
        run {
            CFRunLoopAddSource(this.value, source.value, mode)
        }
    }

    public open fun removeSource(source: CFRunLoopSource, mode: CFRunLoopMode) {
        run {
            CFRunLoopRemoveSource(this.value, source.value, mode)
        }
    }

    public open fun containsObserver(observer: CFRunLoopObserver, mode: CFRunLoopMode): Boolean = CFRunLoopContainsObserver(this.value, observer.value, mode) != 0

    public open fun addObserver(observer: CFRunLoopObserver, mode: CFRunLoopMode) {
        run {
            CFRunLoopAddObserver(this.value, observer.value, mode)
        }
    }

    public open fun removeObserver(observer: CFRunLoopObserver, mode: CFRunLoopMode) {
        run {
            CFRunLoopRemoveObserver(this.value, observer.value, mode)
        }
    }

    public companion object {
        public fun wrapUnderGetRule(reference: CFRunLoopRef): CFRunLoop {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFRunLoopRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFRunLoopRef): CFRunLoop {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoop(reference)
        }

        public fun typeId(): CFTypeID = CFRunLoopGetTypeID()

        public fun getCurrent(): CFRunLoop =
            run {
                val runLoopRef = CFRunLoopGetCurrent()
                TCFType.wrapUnderGetRule(runLoopRef)
            }

        public fun getMain(): CFRunLoop =
            run {
                val runLoopRef = CFRunLoopGetMain()
                TCFType.wrapUnderGetRule(runLoopRef)
            }

        public fun runCurrent() {
            run {
                CFRunLoopRun()
            }
        }

        public fun runInMode(mode: CFStringRef, duration: Duration, returnAfterSourceHandled: Boolean): CFRunLoopRunResult {
            val seconds = duration.asSecsF64()
            val returnAfterSourceHandled1 =
                if (returnAfterSourceHandled) {
                    1
                } else {
                    0
                }
            return when (CFRunLoopRunInMode(mode, seconds, returnAfterSourceHandled1)) {
                2 -> CFRunLoopRunResult.Stopped
                3 -> CFRunLoopRunResult.TimedOut
                4 -> CFRunLoopRunResult.HandledSource
                else -> CFRunLoopRunResult.Finished
            }
        }
    }
}

public fun CFRunLoopRef.toVoid(): ConstPtr = this.asVoidPtr()

public sealed class CFRunLoopRunResult(
    public val value: Int,
) {
    public data object Finished : CFRunLoopRunResult(1)
    public data object Stopped : CFRunLoopRunResult(2)
    public data object TimedOut : CFRunLoopRunResult(3)
    public data object HandledSource : CFRunLoopRunResult(4)

    public fun rustEquals(other: CFRunLoopRunResult): Boolean = this == other

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()
}

public open class CFRunLoopTimer(
    public var value: CFRunLoopTimerRef,
) : TCFType<CFRunLoopTimer, CFRunLoopTimerRef>, ToVoid<CFRunLoopTimer>, ConcreteCFType<CFRunLoopTimer, Any>, AutoCloseable {
    public var field0: CFRunLoopTimerRef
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

    public override fun asConcreteTypeRef(): CFRunLoopTimerRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFRunLoopTimer = CFRunLoopTimer.wrapUnderGetRule(this.value)

    public open fun eq(other: CFRunLoopTimer): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFRunLoopTimer(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public companion object {
        public fun wrapUnderGetRule(reference: CFRunLoopTimerRef): CFRunLoopTimer {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFRunLoopTimerRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFRunLoopTimerRef): CFRunLoopTimer {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoopTimer(reference)
        }

        public fun typeId(): CFTypeID = CFRunLoopTimerGetTypeID()

        public fun new(fireDate: CFAbsoluteTime, interval: CFTimeInterval, flags: CFOptionFlags, order: CFIndex, callout: CFRunLoopTimerCallBack, context: MutPtr): CFRunLoopTimer =
            run {
                val timerRef = CFRunLoopTimerCreate(kCFAllocatorDefault, fireDate, interval, flags, order, callout, context)
                TCFType.wrapUnderCreateRule(timerRef)
            }
    }
}

public fun CFRunLoopTimerRef.toVoid(): ConstPtr = this.asVoidPtr()

public open class CFRunLoopSource(
    public var value: CFRunLoopSourceRef,
) : TCFType<CFRunLoopSource, CFRunLoopSourceRef>, ToVoid<CFRunLoopSource>, ConcreteCFType<CFRunLoopSource, Any>, AutoCloseable {
    public var field0: CFRunLoopSourceRef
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

    public override fun asConcreteTypeRef(): CFRunLoopSourceRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFRunLoopSource = CFRunLoopSource.wrapUnderGetRule(this.value)

    public open fun eq(other: CFRunLoopSource): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFRunLoopSource(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public companion object {
        public fun wrapUnderGetRule(reference: CFRunLoopSourceRef): CFRunLoopSource {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFRunLoopSourceRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFRunLoopSourceRef): CFRunLoopSource {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoopSource(reference)
        }

        public fun typeId(): CFTypeID = CFRunLoopSourceGetTypeID()

        public fun fromFileDescriptor(fd: CFFileDescriptor, order: CFIndex): CFRunLoopSource? = fd.toRunLoopSource(order)
    }
}

public fun CFRunLoopSourceRef.toVoid(): ConstPtr = this.asVoidPtr()

public open class CFRunLoopObserver(
    public var value: CFRunLoopObserverRef,
) : TCFType<CFRunLoopObserver, CFRunLoopObserverRef>, ToVoid<CFRunLoopObserver>, ConcreteCFType<CFRunLoopObserver, Any>, AutoCloseable {
    public var field0: CFRunLoopObserverRef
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

    public override fun asConcreteTypeRef(): CFRunLoopObserverRef = this.value

    public override fun asCftypeRef(): CFTypeRef = ((this.asConcreteTypeRef() as Any?) as CFTypeRef)

    public open fun clone(): CFRunLoopObserver = CFRunLoopObserver.wrapUnderGetRule(this.value)

    public open fun eq(other: CFRunLoopObserver): Boolean = this.asCftype().eq(other.asCftype())

    public override fun toVoid(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public open fun toVoidCFRunLoopObserver(): ConstPtr = this.asConcreteTypeRef().asVoidPtr()

    public companion object {
        public fun wrapUnderGetRule(reference: CFRunLoopObserverRef): CFRunLoopObserver {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val reference1 = ((CFRetain(constPtrFromRustCast(reference)) as Any?) as CFRunLoopObserverRef)
            return TCFType.wrapUnderCreateRule(reference1)
        }

        public fun wrapUnderCreateRule(reference: CFRunLoopObserverRef): CFRunLoopObserver {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoopObserver(reference)
        }

        public fun typeId(): CFTypeID = CFRunLoopObserverGetTypeID()
    }
}

public fun CFRunLoopObserverRef.toVoid(): ConstPtr = this.asVoidPtr()
