// port-lint: tests runloop.rs
package io.github.kotlinmania.corefoundation.runloop

import io.github.kotlinmania.corefoundation.Boolean
import io.github.kotlinmania.corefoundation.CFAbsoluteTime
import io.github.kotlinmania.corefoundation.date.CFDate
import io.github.kotlinmania.corefoundationsys.base.kCFAllocatorDefault
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.transmuteWithLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.time.Duration

public open class Info internal constructor(
    public var startTime: CFAbsoluteTime,
    elapsedTxCtorArg: mpsc.Sender<Double>,
) {
    public var elapsedTx: mpsc.Sender<Double> = elapsedTxCtorArg
        internal set

    public companion object {
        public operator fun invoke(
            startTime: CFAbsoluteTime,
            elapsedTx: mpsc.Sender<Double>,
        ): Info = Info(
            startTime = startTime,
            elapsedTxCtorArg = elapsedTx,
        )
    }
}

public fun timerPopped(timer: CFRunLoopTimerRef, rawInfo: MutPtr) {
    val info: MutPtr = transmuteWithLayouts<MutPtr, MutPtr>(rawInfo, PrimitiveLayouts.mutPtrLayout(64L), UnresolvedTypeLayout<MutPtr>())
    val now = CFDate.now().absTime()
    val elapsed = now - (UnresolvedTypeLayout<Info>()).readNative((info).rawAddress).startTime
    (UnresolvedTypeLayout<Info>()).readNative((info).rawAddress).elapsedTx.send(elapsed)
    CFRunLoop.getCurrent().stop()
}

public fun observe(arg0: CFRunLoopObserverRef, arg1: CFRunLoopActivity, context: MutPtr) {
    val tx: mpsc.Sender<CFRunLoop> = (UnresolvedTypeLayout<Any?>()).readNative(((ConstPtr(context.rawAddress, context.rawMeta))).rawAddress)
    tx.send(CFRunLoop.getCurrent())
}

public fun observeTimerPopped(arg0: CFRunLoopTimerRef, arg1: MutPtr) {
    error("timer popped unexpectedly")
}

public class RunloopInlineTests {
    @kotlin.test.Test
    public fun wait200Milliseconds() {
        val runLoop = CFRunLoop.getCurrent()
        val now = CFDate.now().absTime()
        val (elapsedTx, elapsedRx) = mpsc.channel()
        val localStorageL211C8 = AddressableLocal(Info(startTime = now, elapsedTx = elapsedTx), UnresolvedTypeLayout<Info>())
        val localStorageL215C8 = AddressableLocal(CFRunLoopTimerContext(version = 0, info = (MutPtr(localStorageL211C8.asMutPtr().rawAddress)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }, retain = null, release = null, copyDescription = null), UnresolvedTypeLayout<CFRunLoopTimerContext>())
        val runLoopTimer = CFRunLoopTimer.new(now + 0.20, 0.0, 0, 0, ::timerPopped, RustMutableReference(localStorageL215C8.asMutPtr(), localStorageL215C8.layout))
        run {
            runLoop.addTimer(runLoopTimer, kCFRunLoopDefaultMode)
        }
        CFRunLoop.runCurrent()
        val elapsed = elapsedRx.tryRecv().unwrap()
        println("wait_200_milliseconds, elapsed: $elapsed")
        check(elapsed > 0.19 && elapsed < 0.35)
    }

    @kotlin.test.Test
    public fun observeRunloop() {
        val (tx, rx) = mpsc.channel()
        spawn({
            var context = CFRunLoopObserverContext(version = 0, info = (constPtrFromRustCast(tx)).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }, retain = null, release = null, copyDescription = null)
            val observer = CFRunLoopObserver.wrapUnderCreateRule(CFRunLoopObserverCreate(kCFAllocatorDefault, kCFRunLoopEntry, ((false as Any?) as Boolean), 0, ::observe, context))
            val runloop = CFRunLoop.getCurrent()
            runloop.addObserver(observer, kCFRunLoopDefaultMode)
            val timer = CFRunLoopTimer.new(CFDate.now().absTime() + 1.0, 0.0, 0, 0, ::observeTimerPopped, MutPtr(0L))
            runloop.addTimer(timer, kCFRunLoopDefaultMode)
            val result = CFRunLoop.runInMode(kCFRunLoopDefaultMode, Duration.fromSecs(10), false)
            check(result == CFRunLoopRunResult.Stopped)
            (tx).let { }
        })
        val runloop: CFRunLoop = rx.recv().unwrap()
        runloop.stop()
    }
}
