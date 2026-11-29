@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.corefoundation.usemacrooutsidecrate

import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host must provide the C companion wrapper exports in import module corefoundationkotlin.
public actual fun cFFooBarGetTypeID(): CFTypeID =
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for corefoundationUseMacroOutsideCrateCFFooBarGetTypeID")

public actual fun fakeCompare(thisRef: CFFooBarRef, other: CFFooBarRef, context: MutPtr): CFComparisonResult =
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for corefoundationUseMacroOutsideCrateFakeCompare")
