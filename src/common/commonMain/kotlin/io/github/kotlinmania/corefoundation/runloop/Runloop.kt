// port-lint: source src/runloop.rs
package io.github.kotlinmania.corefoundation.runloop

import io.github.kotlinmania.corefoundation.CFTypeRegistry
import io.github.kotlinmania.corefoundation.ConcreteCFType
import io.github.kotlinmania.corefoundation.ConcreteCFTypeClass
import io.github.kotlinmania.corefoundation.TCFTypeOwner
import io.github.kotlinmania.corefoundation.base.CFIndex
import io.github.kotlinmania.corefoundation.base.CFOptionFlags
import io.github.kotlinmania.corefoundation.base.CFType
import io.github.kotlinmania.corefoundation.base.CFTypeID
import io.github.kotlinmania.corefoundation.base.CFTypeRef
import io.github.kotlinmania.corefoundation.base.TCFTypeRef
import io.github.kotlinmania.corefoundation.date.CFAbsoluteTime
import io.github.kotlinmania.corefoundation.date.CFTimeInterval
import io.github.kotlinmania.corefoundation.filedescriptor.CFFileDescriptor
import io.github.kotlinmania.corefoundation.implCftypeDescription
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.corefoundation.string.CFString
import io.github.kotlinmania.corefoundation.string.CFStringRef
import io.github.kotlinmania.corefoundation.transferIntoCFType
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.time.Duration

public typealias CFRunLoopMode = CFStringRef
public typealias CFRunLoopActivity = CFOptionFlags

public const val kCFRunLoopEntry: CFRunLoopActivity = 1uL
public const val kCFRunLoopBeforeTimers: CFRunLoopActivity = 2uL
public const val kCFRunLoopBeforeSources: CFRunLoopActivity = 4uL
public const val kCFRunLoopBeforeWaiting: CFRunLoopActivity = 32uL
public const val kCFRunLoopAfterWaiting: CFRunLoopActivity = 64uL
public const val kCFRunLoopExit: CFRunLoopActivity = 128uL
public const val kCFRunLoopAllActivities: CFRunLoopActivity = 0x0FFFFFFFuL

public val kCFRunLoopDefaultMode: CFRunLoopMode
    get() = CFStringRef(CfNative.cfRunLoopDefaultModePtr())

public val kCFRunLoopCommonModes: CFRunLoopMode
    get() = CFStringRef(CfNative.cfRunLoopCommonModesPtr())

public class CFRunLoopRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFRunLoopRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFRunLoopRef = CFRunLoopRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFRunLoopRef = CFRunLoopRef(ptr.rawAddress)
    }
}

public class CFRunLoopTimerRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFRunLoopTimerRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFRunLoopTimerRef = CFRunLoopTimerRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFRunLoopTimerRef = CFRunLoopTimerRef(ptr.rawAddress)
    }
}

public class CFRunLoopSourceRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFRunLoopSourceRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFRunLoopSourceRef = CFRunLoopSourceRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFRunLoopSourceRef = CFRunLoopSourceRef(ptr.rawAddress)
    }
}

public class CFRunLoopObserverRef(
    public override val rawPtr: Long,
) : TCFTypeRef {
    override fun equals(other: Any?): Boolean = other is TCFTypeRef && rawPtr == other.rawPtr

    override fun hashCode(): Int = rawPtr.hashCode()

    override fun toString(): String = "CFRunLoopObserverRef(0x${rawPtr.toULong().toString(16)})"

    public companion object {
        public val NULL: CFRunLoopObserverRef = CFRunLoopObserverRef(0L)

        public fun fromVoidPtr(ptr: ConstPtr): CFRunLoopObserverRef = CFRunLoopObserverRef(ptr.rawAddress)
    }
}

public fun CFRunLoopGetTypeID(): CFTypeID = CfNative.cfRunLoopGetTypeID()

public fun CFRunLoopTimerGetTypeID(): CFTypeID = CfNative.cfRunLoopTimerGetTypeID()

public fun CFRunLoopSourceGetTypeID(): CFTypeID = CfNative.cfRunLoopSourceGetTypeID()

public fun CFRunLoopObserverGetTypeID(): CFTypeID = CfNative.cfRunLoopObserverGetTypeID()

public enum class CFRunLoopRunResult(
    public val rawCode: Int,
) {
    Finished(1),
    Stopped(2),
    TimedOut(3),
    HandledSource(4),
}

public fun interface CFRunLoopTimerCallBack {
    public fun invoke(timer: CFRunLoopTimerRef, info: MutPtr)
}

public class CFRunLoopTimerContext(
    public val version: CFIndex = 0L,
    public val info: MutPtr = MutPtr(0L),
)

public fun interface CFRunLoopObserverCallBack {
    public fun invoke(observer: CFRunLoopObserverRef, activity: CFRunLoopActivity, info: MutPtr)
}

public class CFRunLoopObserverContext(
    public val version: CFIndex = 0L,
    public val info: MutPtr = MutPtr(0L),
)

/**
 * Core Foundation run loop wrapper.
 */
public class CFRunLoop internal constructor(
    private val ref: CFRunLoopRef,
    owned: Boolean = true,
) : ConcreteCFType<CFRunLoopRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFRunLoopRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFRunLoopRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFRunLoop = wrapUnderGetRule(ref)

    public fun stop() {
        CfNative.cfRunLoopStop(ref.rawPtr)
    }

    public fun wakeUp() {
        CfNative.cfRunLoopWakeUp(ref.rawPtr)
    }

    public fun currentMode(): String? {
        val raw = CfNative.cfRunLoopCopyCurrentMode(ref.rawPtr)
        if (raw == 0L) return null
        val cfStr = CFString.wrapUnderCreateRule(CFStringRef(raw))
        val text = cfStr.toString()
        cfStr.drop()
        return text
    }

    public fun containsTimer(timer: CFRunLoopTimer, mode: CFRunLoopMode): Boolean =
        CfNative.cfRunLoopContainsTimer(ref.rawPtr, timer.asConcreteTypeRef().rawPtr, mode.rawPtr)

    public fun addTimer(timer: CFRunLoopTimer, mode: CFRunLoopMode) {
        CfNative.cfRunLoopAddTimer(ref.rawPtr, timer.asConcreteTypeRef().rawPtr, mode.rawPtr)
    }

    public fun removeTimer(timer: CFRunLoopTimer, mode: CFRunLoopMode) {
        CfNative.cfRunLoopRemoveTimer(ref.rawPtr, timer.asConcreteTypeRef().rawPtr, mode.rawPtr)
    }

    public fun containsSource(source: CFRunLoopSource, mode: CFRunLoopMode): Boolean =
        CfNative.cfRunLoopContainsSource(ref.rawPtr, source.asConcreteTypeRef().rawPtr, mode.rawPtr)

    public fun addSource(source: CFRunLoopSource, mode: CFRunLoopMode) {
        CfNative.cfRunLoopAddSource(ref.rawPtr, source.asConcreteTypeRef().rawPtr, mode.rawPtr)
    }

    public fun removeSource(source: CFRunLoopSource, mode: CFRunLoopMode) {
        CfNative.cfRunLoopRemoveSource(ref.rawPtr, source.asConcreteTypeRef().rawPtr, mode.rawPtr)
    }

    public fun containsObserver(observer: CFRunLoopObserver, mode: CFRunLoopMode): Boolean =
        CfNative.cfRunLoopContainsObserver(ref.rawPtr, observer.asConcreteTypeRef().rawPtr, mode.rawPtr)

    public fun addObserver(observer: CFRunLoopObserver, mode: CFRunLoopMode) {
        CfNative.cfRunLoopAddObserver(ref.rawPtr, observer.asConcreteTypeRef().rawPtr, mode.rawPtr)
    }

    public fun removeObserver(observer: CFRunLoopObserver, mode: CFRunLoopMode) {
        CfNative.cfRunLoopRemoveObserver(ref.rawPtr, observer.asConcreteTypeRef().rawPtr, mode.rawPtr)
    }

    public fun eq(other: CFRunLoop): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFRunLoop && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFRunLoop, CFRunLoopRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFRunLoop::class,
                this,
            ) { ptr -> CFRunLoop(CFRunLoopRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfRunLoopGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFRunLoopRef = CFRunLoopRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFRunLoopRef): CFRunLoop {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoop(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFRunLoopRef): CFRunLoop {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFRunLoop(CFRunLoopRef(retained), owned = true)
        }

        public fun getCurrent(): CFRunLoop =
            wrapUnderGetRule(CFRunLoopRef(CfNative.cfRunLoopGetCurrent()))

        public fun getMain(): CFRunLoop =
            wrapUnderGetRule(CFRunLoopRef(CfNative.cfRunLoopGetMain()))

        public fun runCurrent() {
            CfNative.cfRunLoopRun()
        }

        public fun runInModeSeconds(
            mode: CFRunLoopMode,
            seconds: CFTimeInterval,
            returnAfterSourceHandled: Boolean,
        ): CFRunLoopRunResult =
            when (CfNative.cfRunLoopRunInMode(mode.rawPtr, seconds, returnAfterSourceHandled)) {
                2 -> CFRunLoopRunResult.Stopped
                3 -> CFRunLoopRunResult.TimedOut
                4 -> CFRunLoopRunResult.HandledSource
                else -> CFRunLoopRunResult.Finished
            }

        public fun runInMode(
            mode: CFRunLoopMode,
            duration: Duration,
            returnAfterSourceHandled: Boolean,
        ): CFRunLoopRunResult = runInModeSeconds(mode, duration.asSecsF64(), returnAfterSourceHandled)
    }
}

public class CFRunLoopTimer internal constructor(
    private val ref: CFRunLoopTimerRef,
    owned: Boolean = true,
) : ConcreteCFType<CFRunLoopTimerRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFRunLoopTimerRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFRunLoopTimerRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFRunLoopTimer = wrapUnderGetRule(ref)

    public fun invalidate() {
        CfNative.cfRunLoopTimerInvalidate(ref.rawPtr)
    }

    public fun valid(): Boolean = CfNative.cfRunLoopTimerIsValid(ref.rawPtr)

    public fun eq(other: CFRunLoopTimer): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFRunLoopTimer && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFRunLoopTimer, CFRunLoopTimerRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFRunLoopTimer::class,
                this,
            ) { ptr -> CFRunLoopTimer(CFRunLoopTimerRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfRunLoopTimerGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFRunLoopTimerRef =
            CFRunLoopTimerRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFRunLoopTimerRef): CFRunLoopTimer {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoopTimer(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFRunLoopTimerRef): CFRunLoopTimer {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFRunLoopTimer(CFRunLoopTimerRef(retained), owned = true)
        }

        public fun new(
            fireDate: CFAbsoluteTime,
            interval: CFTimeInterval,
            flags: CFOptionFlags,
            order: CFIndex,
            callout: CFRunLoopTimerCallBack,
            context: CFRunLoopTimerContext? = null,
        ): CFRunLoopTimer {
            val userInfo = context?.info?.rawAddress ?: 0L
            val raw =
                CfNative.cfRunLoopTimerCreate(
                    fireDate = fireDate,
                    interval = interval,
                    flags = flags,
                    order = order,
                    userInfoPtr = userInfo,
                    callout = { timerRaw, infoRaw ->
                        callout.invoke(CFRunLoopTimerRef(timerRaw), MutPtr(infoRaw))
                    },
                )
            return wrapUnderCreateRule(CFRunLoopTimerRef(raw))
        }
    }
}

public class CFRunLoopSource internal constructor(
    private val ref: CFRunLoopSourceRef,
    owned: Boolean = true,
) : ConcreteCFType<CFRunLoopSourceRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFRunLoopSourceRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFRunLoopSourceRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFRunLoopSource = wrapUnderGetRule(ref)

    public fun invalidate() {
        CfNative.cfRunLoopSourceInvalidate(ref.rawPtr)
    }

    public fun valid(): Boolean = CfNative.cfRunLoopSourceIsValid(ref.rawPtr)

    public fun signal() {
        CfNative.cfRunLoopSourceSignal(ref.rawPtr)
    }

    public fun eq(other: CFRunLoopSource): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFRunLoopSource && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFRunLoopSource, CFRunLoopSourceRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFRunLoopSource::class,
                this,
            ) { ptr -> CFRunLoopSource(CFRunLoopSourceRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfRunLoopSourceGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFRunLoopSourceRef =
            CFRunLoopSourceRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFRunLoopSourceRef): CFRunLoopSource {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoopSource(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFRunLoopSourceRef): CFRunLoopSource {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFRunLoopSource(CFRunLoopSourceRef(retained), owned = true)
        }

        public fun fromFileDescriptor(fd: CFFileDescriptor, order: CFIndex): CFRunLoopSource? =
            fd.toRunLoopSource(order)
    }
}

public class CFRunLoopObserver internal constructor(
    private val ref: CFRunLoopObserverRef,
    owned: Boolean = true,
) : ConcreteCFType<CFRunLoopObserverRef> {
    private val owner: TCFTypeOwner = TCFTypeOwner(ref.rawPtr, owned)

    public val value: CFRunLoopObserverRef
        get() = ref

    public fun drop() {
        owner.releaseNow()
    }

    public fun close() {
        drop()
    }

    public override fun asConcreteTypeRef(): CFRunLoopObserverRef = ref

    public override fun asCftypeRef(): CFTypeRef = CFTypeRef(ref.rawPtr)

    public override fun intoCftype(): CFType = transferIntoCFType(owner)

    public fun clone(): CFRunLoopObserver = wrapUnderGetRule(ref)

    public fun invalidate() {
        CfNative.cfRunLoopObserverInvalidate(ref.rawPtr)
    }

    public fun valid(): Boolean = CfNative.cfRunLoopObserverIsValid(ref.rawPtr)

    public fun eq(other: CFRunLoopObserver): Boolean = CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun equals(other: Any?): Boolean =
        other is CFRunLoopObserver && CfNative.cfEqual(ref.rawPtr, other.ref.rawPtr)

    override fun hashCode(): Int = CfNative.cfHash(ref.rawPtr).toInt()

    override fun toString(): String = implCftypeDescription(this)

    public companion object : ConcreteCFTypeClass<CFRunLoopObserver, CFRunLoopObserverRef> {
        init {
            CFTypeRegistry.registerConcreteCFTypeClass(
                CFRunLoopObserver::class,
                this,
            ) { ptr -> CFRunLoopObserver(CFRunLoopObserverRef(ptr.rawAddress), owned = false) }
        }

        public override fun typeId(): CFTypeID = CfNative.cfRunLoopObserverGetTypeID()

        public override fun refFromVoidPtr(ptr: ConstPtr): CFRunLoopObserverRef =
            CFRunLoopObserverRef.fromVoidPtr(ptr)

        public override fun wrapUnderCreateRule(reference: CFRunLoopObserverRef): CFRunLoopObserver {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            return CFRunLoopObserver(reference, owned = true)
        }

        public override fun wrapUnderGetRule(reference: CFRunLoopObserverRef): CFRunLoopObserver {
            check(!reference.isNull()) { "Attempted to create a NULL object." }
            val retained = CfNative.cfRetain(reference.rawPtr)
            return CFRunLoopObserver(CFRunLoopObserverRef(retained), owned = true)
        }

        public fun new(
            activities: CFRunLoopActivity,
            repeats: Boolean,
            order: CFIndex,
            callout: CFRunLoopObserverCallBack,
            context: CFRunLoopObserverContext? = null,
        ): CFRunLoopObserver {
            val userInfo = context?.info?.rawAddress ?: 0L
            val raw =
                CfNative.cfRunLoopObserverCreate(
                    activities = activities,
                    repeats = repeats,
                    order = order,
                    userInfoPtr = userInfo,
                    callout = { obsRaw, activity, infoRaw ->
                        callout.invoke(CFRunLoopObserverRef(obsRaw), activity, MutPtr(infoRaw))
                    },
                )
            return wrapUnderCreateRule(CFRunLoopObserverRef(raw))
        }
    }
}
