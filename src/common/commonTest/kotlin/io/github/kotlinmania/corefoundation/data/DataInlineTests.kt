// port-lint: tests src/data.rs
@file:OptIn(kotlin.concurrent.atomics.ExperimentalAtomicApi::class)

package io.github.kotlinmania.corefoundation.data

import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DataInlineTests {
    private class VecWrapper(
        private val inner: ByteArray,
        private val dropped: AtomicBoolean,
    ) : CFByteBuffer {
        override fun asBytes(): ByteArray = inner

        override fun onDrop() {
            dropped.store(true)
        }
    }

    @Test
    fun testDataProvider() {
        val d1 = CFData.fromArc(CFArc.fromBytes(byteArrayOf(5)))
        assertEquals(1L, d1.len())
        assertContentEquals(byteArrayOf(5), d1.bytes())
        d1.drop()

        val dropped = AtomicBoolean(false)
        val l = CFArc.new(VecWrapper(byteArrayOf(5), dropped))
        val m = l.clone()
        val dp = CFData.fromArc(l)
        assertContentEquals(byteArrayOf(5), dp.bytes())

        m.drop()
        assertFalse(dropped.load())

        dp.drop()
        assertTrue(dropped.load())
    }
}
