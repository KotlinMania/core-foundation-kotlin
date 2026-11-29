@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.corefoundation.usemacrooutsidecrate

import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public actual fun cFFooBarGetTypeID(): CFTypeID =
    throw UnsupportedOperationException("Native FFI addon is not available")

public actual fun fakeCompare(thisRef: CFFooBarRef, other: CFFooBarRef, context: MutPtr): CFComparisonResult =
    throw UnsupportedOperationException("Native FFI addon is not available")
