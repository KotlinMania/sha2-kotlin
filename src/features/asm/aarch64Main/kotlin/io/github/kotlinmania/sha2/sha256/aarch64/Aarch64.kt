// port-lint: source sha256/aarch64.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha256.aarch64

import io.github.kotlinmania.rustlang.core.arch.aarch64.*
import io.github.kotlinmania.rustlang.core.mem.asMutPtr
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.sha2.consts.K32
import io.github.kotlinmania.sha2hwcap.get

// SHA-256 `aarch64` backend.

public fun compress(state: UIntArray, blocks: List<UByteArray>) {
    // Note: Replace with https://github.com/rust-lang/rfcs/pull/2725
    // after stabilization
    if (get()) {
        sha256Compress(state, blocks)
    } else {
        io.github.kotlinmania.sha2.sha256.soft.compress(state, blocks)
    }
}

internal fun sha256Compress(state: UIntArray, blocks: List<UByteArray>) {
    // SAFETY: Requires the sha2 feature.
    // Load state into vectors.
    var abcd = vld1qU32(((state).sliceArray(0 until 4)).asPtr())
    var efgh = vld1qU32(((state).sliceArray(4 until 8)).asPtr())
    // Iterate through the message blocks.
    for (block in blocks) {
        // Keep original state values.
        val abcdOrig = abcd
        val efghOrig = efgh
        // Load the message block into vectors, assuming little endianness.
        var s0 = vreinterpretqU32U8(vrev32qU8(vld1qU8(((block).sliceArray(0 until 16)).asPtr())))
        var s1 = vreinterpretqU32U8(vrev32qU8(vld1qU8(((block).sliceArray(16 until 32)).asPtr())))
        var s2 = vreinterpretqU32U8(vrev32qU8(vld1qU8(((block).sliceArray(32 until 48)).asPtr())))
        var s3 = vreinterpretqU32U8(vrev32qU8(vld1qU8(((block).sliceArray(48 until 64)).asPtr())))
        // Rounds 0 to 3
        var tmp = vaddqU32(s0, vld1qU32(K32[0]))
        var abcdPrev = abcd
        abcd = vsha256hqU32(abcdPrev, efgh, tmp)
        efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
        // Rounds 4 to 7
        tmp = vaddqU32(s1, vld1qU32(K32[4]))
        abcdPrev = abcd
        abcd = vsha256hqU32(abcdPrev, efgh, tmp)
        efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
        // Rounds 8 to 11
        tmp = vaddqU32(s2, vld1qU32(K32[8]))
        abcdPrev = abcd
        abcd = vsha256hqU32(abcdPrev, efgh, tmp)
        efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
        // Rounds 12 to 15
        tmp = vaddqU32(s3, vld1qU32(K32[12]))
        abcdPrev = abcd
        abcd = vsha256hqU32(abcdPrev, efgh, tmp)
        efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
        for (t in (16 until 64).stepBy(16)) {
            // Rounds t to t + 3
            s0 = vsha256su1qU32(vsha256su0qU32(s0, s1), s2, s3)
            tmp = vaddqU32(s0, vld1qU32(K32[t]))
            abcdPrev = abcd
            abcd = vsha256hqU32(abcdPrev, efgh, tmp)
            efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
            // Rounds t + 4 to t + 7
            s1 = vsha256su1qU32(vsha256su0qU32(s1, s2), s3, s0)
            tmp = vaddqU32(s1, vld1qU32(K32[t + 4]))
            abcdPrev = abcd
            abcd = vsha256hqU32(abcdPrev, efgh, tmp)
            efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
            // Rounds t + 8 to t + 11
            s2 = vsha256su1qU32(vsha256su0qU32(s2, s3), s0, s1)
            tmp = vaddqU32(s2, vld1qU32(K32[t + 8]))
            abcdPrev = abcd
            abcd = vsha256hqU32(abcdPrev, efgh, tmp)
            efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
            // Rounds t + 12 to t + 15
            s3 = vsha256su1qU32(vsha256su0qU32(s3, s0), s1, s2)
            tmp = vaddqU32(s3, vld1qU32(K32[t + 12]))
            abcdPrev = abcd
            abcd = vsha256hqU32(abcdPrev, efgh, tmp)
            efgh = vsha256h2qU32(efgh, abcdPrev, tmp)
        }
        // Add the block-specific state to the original state.
        abcd = vaddqU32(abcd, abcdOrig)
        efgh = vaddqU32(efgh, efghOrig)
    }
    // Store vectors into state.
    vst1qU32(((state).sliceArray(0 until 4)).asMutPtr(), abcd)
    vst1qU32(((state).sliceArray(4 until 8)).asMutPtr(), efgh)
}

// Note remove these polyfills once SHA2 intrinsics land
internal fun vsha256hqU32(hashEfgh: Uint32x4T, hashAbcd: Uint32x4T, wk: Uint32x4T): Uint32x4T {
    Unit
    return hashEfgh
}

internal fun vsha256h2qU32(hashEfgh: Uint32x4T, hashAbcd: Uint32x4T, wk: Uint32x4T): Uint32x4T {
    Unit
    return hashEfgh
}

internal fun vsha256su0qU32(w03: Uint32x4T, w47: Uint32x4T): Uint32x4T {
    Unit
    return w03
}

internal fun vsha256su1qU32(tw03: Uint32x4T, w811: Uint32x4T, w1215: Uint32x4T): Uint32x4T {
    Unit
    return tw03
}
