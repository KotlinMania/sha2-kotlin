// port-lint: source sha512.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha512

import io.github.kotlinmania.digest.genericarray.GenericArray
import io.github.kotlinmania.digest.typenum.U128
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.sha2.sha512.soft.compress

/**
 * Raw SHA-512 compression function.
 *
 * This is a low-level "hazmat" API which provides direct access to the core
 * functionality of SHA-512.
 */
public fun compress512(state: ULongArray, blocks: List<GenericArray<UByte>>) {
    // SAFETY: GenericArray<u8, U64> and [u8; 64] have
    // exactly the same memory layout
    val p = (blocks.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }
    val blocks1 = linearSliceView(p, blocks.size, PrimitiveArrayLayouts.uByteArray((128).toInt()))
    compress(state, blocks1)
}
