// port-lint: tests uuid.rs
package io.github.kotlinmania.corefoundation.uuid

import io.github.kotlinmania.corefoundation.Uuid
import io.github.kotlinmania.rustlang.core.clone.clone

// Core Foundation UUID objects.

public class UuidInlineTests {
    @kotlin.test.Test
    public fun uuidConversion() {
        val cfUuid = Cfuuid.new()
        val uuid: Uuid = cfUuid.clone().into()
        val converted = Cfuuid.from(uuid)
        check(cfUuid == converted)
    }
}
