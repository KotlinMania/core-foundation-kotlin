// port-lint: tests src/uuid.rs
package io.github.kotlinmania.corefoundation.uuid

import io.github.kotlinmania.uuid.Uuid
import kotlin.test.Test
import kotlin.test.assertEquals

class UuidInlineTests {
    @Test
    fun uuidConversion() {
        val cfUuid = CFUUID.new()
        val uuid: Uuid = Uuid.from(cfUuid.clone())
        val converted = CFUUID.from(uuid)
        assertEquals(cfUuid, converted)
        converted.drop()
        cfUuid.drop()
    }
}
