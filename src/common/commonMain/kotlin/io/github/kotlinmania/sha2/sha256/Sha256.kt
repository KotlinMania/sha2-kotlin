// port-lint: source sha256.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha256

import io.github.kotlinmania.digest.genericarray.GenericArray
import io.github.kotlinmania.digest.typenum.U64
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.sha2.sha256.soft.compress

/**
 * Raw SHA-256 compression function.
 *
 * This is a low-level "hazmat" API which provides direct access to the core
 * functionality of SHA-256.
 */
public fun compress256(state: UIntArray, blocks: List<GenericArray<UByte>>) {
    // SAFETY: GenericArray<u8, U64> and [u8; 64] have
    // exactly the same memory layout
    val p = (blocks.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }
    val blocks1 = linearSliceView(p, blocks.size, PrimitiveArrayLayouts.uByteArray((64).toInt()))
    compress(state, blocks1)
}
