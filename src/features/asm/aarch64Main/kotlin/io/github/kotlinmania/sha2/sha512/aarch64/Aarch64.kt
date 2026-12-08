// port-lint: source sha512/aarch64.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha512.aarch64

import io.github.kotlinmania.rustlang.core.arch.aarch64.*
import io.github.kotlinmania.rustlang.core.mem.asMutPtr
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.sha2.consts.K64
import io.github.kotlinmania.sha3hwcap.get

public fun compress(state: ULongArray, blocks: List<UByteArray>) {
    // Note: Replace with https://github.com/rust-lang/rfcs/pull/2725
    // after stabilization
    if (get()) {
        sha512Compress(state, blocks)
    } else {
        io.github.kotlinmania.sha2.sha512.soft.compress(state, blocks)
    }
}

internal fun sha512Compress(state: ULongArray, blocks: List<UByteArray>) {
    // SAFETY: Requires the sha3 feature.
    // Load state into vectors.
    var ab = vld1qU64(((state).sliceArray(0 until 2)).asPtr())
    var cd = vld1qU64(((state).sliceArray(2 until 4)).asPtr())
    var ef = vld1qU64(((state).sliceArray(4 until 6)).asPtr())
    var gh = vld1qU64(((state).sliceArray(6 until 8)).asPtr())
    // Iterate through the message blocks.
    for (block in blocks) {
        // Keep original state values.
        val abOrig = ab
        val cdOrig = cd
        val efOrig = ef
        val ghOrig = gh
        // Load the message block into vectors, assuming little endianness.
        var s0 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(0 until 16)).asPtr())))
        var s1 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(16 until 32)).asPtr())))
        var s2 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(32 until 48)).asPtr())))
        var s3 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(48 until 64)).asPtr())))
        var s4 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(64 until 80)).asPtr())))
        var s5 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(80 until 96)).asPtr())))
        var s6 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(96 until 112)).asPtr())))
        var s7 = vreinterpretqU64U8(vrev64qU8(vld1qU8(((block).sliceArray(112 until 128)).asPtr())))
        // Rounds 0 and 1
        var initialSum = vaddqU64(s0, vld1qU64(K64[0]))
        var sum = vaddqU64(vextqU64(initialSum, initialSum, 1), gh)
        var intermed = vsha512hqU64(sum, vextqU64(ef, gh, 1), vextqU64(cd, ef, 1))
        gh = vsha512h2qU64(intermed, cd, ab)
        cd = vaddqU64(cd, intermed)
        // Rounds 2 and 3
        initialSum = vaddqU64(s1, vld1qU64(K64[2]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ef)
        intermed = vsha512hqU64(sum, vextqU64(cd, ef, 1), vextqU64(ab, cd, 1))
        ef = vsha512h2qU64(intermed, ab, gh)
        ab = vaddqU64(ab, intermed)
        // Rounds 4 and 5
        initialSum = vaddqU64(s2, vld1qU64(K64[4]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), cd)
        intermed = vsha512hqU64(sum, vextqU64(ab, cd, 1), vextqU64(gh, ab, 1))
        cd = vsha512h2qU64(intermed, gh, ef)
        gh = vaddqU64(gh, intermed)
        // Rounds 6 and 7
        initialSum = vaddqU64(s3, vld1qU64(K64[6]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ab)
        intermed = vsha512hqU64(sum, vextqU64(gh, ab, 1), vextqU64(ef, gh, 1))
        ab = vsha512h2qU64(intermed, ef, cd)
        ef = vaddqU64(ef, intermed)
        // Rounds 8 and 9
        initialSum = vaddqU64(s4, vld1qU64(K64[8]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), gh)
        intermed = vsha512hqU64(sum, vextqU64(ef, gh, 1), vextqU64(cd, ef, 1))
        gh = vsha512h2qU64(intermed, cd, ab)
        cd = vaddqU64(cd, intermed)
        // Rounds 10 and 11
        initialSum = vaddqU64(s5, vld1qU64(K64[10]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ef)
        intermed = vsha512hqU64(sum, vextqU64(cd, ef, 1), vextqU64(ab, cd, 1))
        ef = vsha512h2qU64(intermed, ab, gh)
        ab = vaddqU64(ab, intermed)
        // Rounds 12 and 13
        initialSum = vaddqU64(s6, vld1qU64(K64[12]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), cd)
        intermed = vsha512hqU64(sum, vextqU64(ab, cd, 1), vextqU64(gh, ab, 1))
        cd = vsha512h2qU64(intermed, gh, ef)
        gh = vaddqU64(gh, intermed)
        // Rounds 14 and 15
        initialSum = vaddqU64(s7, vld1qU64(K64[14]))
        sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ab)
        intermed = vsha512hqU64(sum, vextqU64(gh, ab, 1), vextqU64(ef, gh, 1))
        ab = vsha512h2qU64(intermed, ef, cd)
        ef = vaddqU64(ef, intermed)
        for (t in (16 until 80).stepBy(16)) {
            // Rounds t and t + 1
            s0 = vsha512su1qU64(vsha512su0qU64(s0, s1), s7, vextqU64(s4, s5, 1))
            initialSum = vaddqU64(s0, vld1qU64(K64[t]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), gh)
            intermed = vsha512hqU64(sum, vextqU64(ef, gh, 1), vextqU64(cd, ef, 1))
            gh = vsha512h2qU64(intermed, cd, ab)
            cd = vaddqU64(cd, intermed)
            // Rounds t + 2 and t + 3
            s1 = vsha512su1qU64(vsha512su0qU64(s1, s2), s0, vextqU64(s5, s6, 1))
            initialSum = vaddqU64(s1, vld1qU64(K64[t + 2]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ef)
            intermed = vsha512hqU64(sum, vextqU64(cd, ef, 1), vextqU64(ab, cd, 1))
            ef = vsha512h2qU64(intermed, ab, gh)
            ab = vaddqU64(ab, intermed)
            // Rounds t + 4 and t + 5
            s2 = vsha512su1qU64(vsha512su0qU64(s2, s3), s1, vextqU64(s6, s7, 1))
            initialSum = vaddqU64(s2, vld1qU64(K64[t + 4]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), cd)
            intermed = vsha512hqU64(sum, vextqU64(ab, cd, 1), vextqU64(gh, ab, 1))
            cd = vsha512h2qU64(intermed, gh, ef)
            gh = vaddqU64(gh, intermed)
            // Rounds t + 6 and t + 7
            s3 = vsha512su1qU64(vsha512su0qU64(s3, s4), s2, vextqU64(s7, s0, 1))
            initialSum = vaddqU64(s3, vld1qU64(K64[t + 6]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ab)
            intermed = vsha512hqU64(sum, vextqU64(gh, ab, 1), vextqU64(ef, gh, 1))
            ab = vsha512h2qU64(intermed, ef, cd)
            ef = vaddqU64(ef, intermed)
            // Rounds t + 8 and t + 9
            s4 = vsha512su1qU64(vsha512su0qU64(s4, s5), s3, vextqU64(s0, s1, 1))
            initialSum = vaddqU64(s4, vld1qU64(K64[t + 8]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), gh)
            intermed = vsha512hqU64(sum, vextqU64(ef, gh, 1), vextqU64(cd, ef, 1))
            gh = vsha512h2qU64(intermed, cd, ab)
            cd = vaddqU64(cd, intermed)
            // Rounds t + 10 and t + 11
            s5 = vsha512su1qU64(vsha512su0qU64(s5, s6), s4, vextqU64(s1, s2, 1))
            initialSum = vaddqU64(s5, vld1qU64(K64[t + 10]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ef)
            intermed = vsha512hqU64(sum, vextqU64(cd, ef, 1), vextqU64(ab, cd, 1))
            ef = vsha512h2qU64(intermed, ab, gh)
            ab = vaddqU64(ab, intermed)
            // Rounds t + 12 and t + 13
            s6 = vsha512su1qU64(vsha512su0qU64(s6, s7), s5, vextqU64(s2, s3, 1))
            initialSum = vaddqU64(s6, vld1qU64(K64[t + 12]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), cd)
            intermed = vsha512hqU64(sum, vextqU64(ab, cd, 1), vextqU64(gh, ab, 1))
            cd = vsha512h2qU64(intermed, gh, ef)
            gh = vaddqU64(gh, intermed)
            // Rounds t + 14 and t + 15
            s7 = vsha512su1qU64(vsha512su0qU64(s7, s0), s6, vextqU64(s3, s4, 1))
            initialSum = vaddqU64(s7, vld1qU64(K64[t + 14]))
            sum = vaddqU64(vextqU64(initialSum, initialSum, 1), ab)
            intermed = vsha512hqU64(sum, vextqU64(gh, ab, 1), vextqU64(ef, gh, 1))
            ab = vsha512h2qU64(intermed, ef, cd)
            ef = vaddqU64(ef, intermed)
        }
        // Add the block-specific state to the original state.
        ab = vaddqU64(ab, abOrig)
        cd = vaddqU64(cd, cdOrig)
        ef = vaddqU64(ef, efOrig)
        gh = vaddqU64(gh, ghOrig)
    }
    // Store vectors into state.
    vst1qU64(((state).sliceArray(0 until 2)).asMutPtr(), ab)
    vst1qU64(((state).sliceArray(2 until 4)).asMutPtr(), cd)
    vst1qU64(((state).sliceArray(4 until 6)).asMutPtr(), ef)
    vst1qU64(((state).sliceArray(6 until 8)).asMutPtr(), gh)
}

// Note remove these polyfills once SHA3 intrinsics land
internal fun vsha512hqU64(hashEd: Uint64x2T, hashGf: Uint64x2T, kwhKwh2: Uint64x2T): Uint64x2T {
    Unit
    return hashEd
}

internal fun vsha512h2qU64(sumAb: Uint64x2T, hashC: Uint64x2T, hashAb: Uint64x2T): Uint64x2T {
    Unit
    return sumAb
}

internal fun vsha512su0qU64(w01: Uint64x2T, w2: Uint64x2T): Uint64x2T {
    Unit
    return w01
}

internal fun vsha512su1qU64(s01S02: Uint64x2T, w1415: Uint64x2T, w910: Uint64x2T): Uint64x2T {
    Unit
    return s01S02
}
