@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.corefoundation.usemacrooutsidecrate

import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public actual fun cFFooBarGetTypeID(): CFTypeID =
    null as CFTypeID

public actual fun fakeCompare(thisRef: CFFooBarRef, other: CFFooBarRef, context: MutPtr): CFComparisonResult =
    null as CFComparisonResult
