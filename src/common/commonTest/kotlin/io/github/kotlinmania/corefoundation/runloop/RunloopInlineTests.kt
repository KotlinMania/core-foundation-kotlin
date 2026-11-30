// port-lint: tests src/runloop.rs
@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)

package io.github.kotlinmania.corefoundation.runloop

import io.github.kotlinmania.corefoundation.date.CFDate
import io.github.kotlinmania.corefoundation.internal.CfNative
import io.github.kotlinmania.rustlang.core.num.nichetypes.Nanoseconds
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.time.Duration
import io.github.kotlinmania.rustlang.std.thread.functions.sleep
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RunloopInlineTests {
    @Test
    fun wait200Milliseconds() {
        val runLoop = CFRunLoop.getCurrent()
        val startTime = CFDate.now().absTime()
        var elapsed = -1.0
        val context = CFRunLoopTimerContext(version = 0L, info = MutPtr(0x55L))

        val runLoopTimer =
            CFRunLoopTimer.new(
                fireDate = startTime + 0.20,
                interval = 0.0,
                flags = 0uL,
                order = 0L,
                callout = { _, info ->
                    assertEquals(0x55L, info.rawAddress)
                    val now = CFDate.now().absTime()
                    elapsed = now - startTime
                    val current = CFRunLoop.getCurrent()
                    current.stop()
                    current.drop()
                },
                context = context,
            )
        runLoop.addTimer(runLoopTimer, kCFRunLoopDefaultMode)
        CFRunLoop.runCurrent()

        assertTrue(elapsed > 0.15 && elapsed < 2.0, "Expected ~0.20s elapsed, got $elapsed")
        runLoopTimer.drop()
        runLoop.drop()
    }

    @Test
    fun observeRunloop() {
        val observedRunLoopPtr = AtomicLong(0L)
        val workerResult = AtomicReference<CFRunLoopRunResult?>(null)

        val thread =
            CfNative.spawnThreadAndJoin {
                val context = CFRunLoopObserverContext(version = 0L, info = MutPtr(0x99L))
                val observer =
                    CFRunLoopObserver.new(
                        activities = kCFRunLoopEntry,
                        repeats = false,
                        order = 0L,
                        callout = { _, _, info ->
                            if (info.rawAddress == 0x99L) {
                                val current = CFRunLoop.getCurrent()
                                observedRunLoopPtr.store(CfNative.cfRetain(current.asConcreteTypeRef().rawPtr))
                                current.drop()
                            }
                        },
                        context = context,
                    )

                val runloop = CFRunLoop.getCurrent()
                runloop.addObserver(observer, kCFRunLoopDefaultMode)

                val timer =
                    CFRunLoopTimer.new(
                        fireDate = CFDate.now().absTime() + 5.0,
                        interval = 0.0,
                        flags = 0uL,
                        order = 0L,
                        callout = { _, _ -> error("timer popped unexpectedly") },
                        context = null,
                    )
                runloop.addTimer(timer, kCFRunLoopDefaultMode)

                val result = CFRunLoop.runInMode(kCFRunLoopDefaultMode, Duration(10uL, Nanoseconds(0u)), false)
                workerResult.store(result)

                runloop.removeTimer(timer, kCFRunLoopDefaultMode)
                timer.invalidate()
                timer.drop()
                observer.invalidate()
                observer.drop()
                runloop.drop()
            }

        var rawLoop = observedRunLoopPtr.load()
        var spins = 0
        while (rawLoop == 0L && spins < 500) {
            sleep(Duration(0uL, Nanoseconds(5_000_000u)))
            rawLoop = observedRunLoopPtr.load()
            spins += 1
        }
        assertTrue(rawLoop != 0L, "Timed out waiting for worker CFRunLoop entry observer")

        val workerLoop = CFRunLoop.wrapUnderCreateRule(CFRunLoopRef(rawLoop))
        workerLoop.stop()
        workerLoop.wakeUp()
        thread.join()
        workerLoop.drop()

        assertEquals(CFRunLoopRunResult.Stopped, workerResult.load())
    }
}
