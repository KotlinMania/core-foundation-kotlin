// port-lint: tests data.rs
package io.github.kotlinmania.corefoundation.data

import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicBool
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering.SeqCst
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.store

// Core Foundation byte buffers.

public class DataInlineTests {
    @kotlin.test.Test
    public fun testDataProvider() {
        open class VecWrapper(
            public var inner: List<UByte>,
            public var dropped: AtomicBool,
        ) : AsRef<List<UByte>> {
            public open fun drop() {
                this.dropped.store(true, SeqCst)
            }

            public open fun asRef(): List<UByte> = this.inner
        }
        val l = mutableListOf(5)
        CFData.fromArc(l)
        val l1 = mutableListOf(5)
        CFData.fromArc(l1.intoBoxedSlice())
        val dropped = AtomicBool.default()
        val l2 = VecWrapper(inner = mutableListOf(5u.toUByte()), dropped = dropped.clone())
        val m = l2.clone()
        val dp = CFData.fromArc(l2)
        (m).let { }
        check(!dropped.load(SeqCst))
        (dp).let { }
        check(dropped.load(SeqCst))
    }
}
