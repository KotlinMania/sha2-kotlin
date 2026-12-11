// port-lint: source sha512/soft.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha512.soft

import io.github.kotlinmania.rustlang.core.mem.chunksExact
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.slice.rotateRight
import io.github.kotlinmania.sha2.consts.BLOCK_LEN
import io.github.kotlinmania.sha2.consts.K64X2

internal fun add(a: ULongArray, b: ULongArray): ULongArray = ulongArrayOf(a[0].wrappingAdd(b[0]), a[1].wrappingAdd(b[1]))

/**
 * Not an intrinsic, but works like an unaligned load.
 */
internal fun sha512load(v0: ULongArray, v1: ULongArray): ULongArray = ulongArrayOf(v1[1], v0[0])

/**
 * Performs 2 rounds of the SHA-512 message schedule update.
 */
public fun sha512ScheduleX2(v0: ULongArray, v1: ULongArray, v4to5: ULongArray, v7: ULongArray): ULongArray {
    // sigma 0
    fun sigma0(x: ULong): ULong = ((x shl 63) or (x shr 1)) xor ((x shl 56) or (x shr 8)) xor (x shr 7)

    // sigma 1
    fun sigma1(x: ULong): ULong = ((x shl 45) or (x shr 19)) xor ((x shl 3) or (x shr 61)) xor (x shr 6)
    val (w1, w0) = v0
    val w2 = v1
    val (w10, w9) = v4to5
    val (w15, w14) = v7
    val w16 = sigma1(w14).wrappingAdd(w9.toULong()).wrappingAdd(sigma0(w1)).wrappingAdd(w0.toULong())
    val w17 = sigma1(w15).wrappingAdd(w10.toULong()).wrappingAdd(sigma0(w2)).wrappingAdd(w1.toULong())
    return ulongArrayOf(w17, w16)
}

/**
 * Performs one round of the SHA-512 message block digest.
 */
public fun sha512DigestRound(ae: ULongArray, bf: ULongArray, cg: ULongArray, dh: ULongArray, wk0: ULong): ULongArray {
    // Choose, MD5F, SHA1C
    // Majority, SHA1M
    val (a0, e0) = ae
    val (b0, f0) = bf
    val (c0, g0) = cg
    val (d0, h0) = dh
    // a round
    val x0 = (e0.rotateRight(14) xor e0.rotateRight(18) xor e0.rotateRight(41)).wrappingAdd(g0 xor (e0 and (f0 xor g0))).wrappingAdd(wk0).wrappingAdd(h0)
    val y0 = (a0.rotateRight(28) xor a0.rotateRight(34) xor a0.rotateRight(39)).wrappingAdd((a0 and b0) xor (a0 and c0) xor (b0 and c0))
    val tupleVal = listOf(x0.wrappingAdd(y0), a0, b0, c0, x0.wrappingAdd(d0), e0, f0, g0)
    val a1 = tupleVal[0]
    val e1 = tupleVal[4]
    return ulongArrayOf(a1, e1)
}

/**
 * Process a block with the SHA-512 algorithm.
 */
public fun sha512DigestBlockU64(state: ULongArray, block: ULongArray) {
    val k = K64X2
    var ae = ulongArrayOf(state[0], state[4])
    var bf = ulongArrayOf(state[1], state[5])
    var cg = ulongArrayOf(state[2], state[6])
    var dh = ulongArrayOf(state[3], state[7])
    // Rounds 0..20
    var (w1, w0) = Pair(ulongArrayOf(block[3], block[2]), ulongArrayOf(block[1], block[0]))
    run {
        val (u, t) = add(k[0], w0)
        val (w, v) = add(k[1], w1)
        dh = sha512DigestRound(ae, bf, cg, dh, t)
        cg = sha512DigestRound(dh, ae, bf, cg, u)
        bf = sha512DigestRound(cg, dh, ae, bf, v)
        ae = sha512DigestRound(bf, cg, dh, ae, w)
    }
    var (w3, w2) = Pair(ulongArrayOf(block[7], block[6]), ulongArrayOf(block[5], block[4]))
    run {
        val (u1, t1) = add(k[2], w2)
        val (w4, v1) = add(k[3], w3)
        dh = sha512DigestRound(ae, bf, cg, dh, t1)
        cg = sha512DigestRound(dh, ae, bf, cg, u1)
        bf = sha512DigestRound(cg, dh, ae, bf, v1)
        ae = sha512DigestRound(bf, cg, dh, ae, w4)
    }
    var (w5, w41) = Pair(ulongArrayOf(block[11], block[10]), ulongArrayOf(block[9], block[8]))
    run {
        val (u2, t2) = add(k[4], w41)
        val (w6, v2) = add(k[5], w5)
        dh = sha512DigestRound(ae, bf, cg, dh, t2)
        cg = sha512DigestRound(dh, ae, bf, cg, u2)
        bf = sha512DigestRound(cg, dh, ae, bf, v2)
        ae = sha512DigestRound(bf, cg, dh, ae, w6)
    }
    var (w7, w61) = Pair(ulongArrayOf(block[15], block[14]), ulongArrayOf(block[13], block[12]))
    run {
        val (u3, t3) = add(k[6], w61)
        val (w8, v3) = add(k[7], w7)
        dh = sha512DigestRound(ae, bf, cg, dh, t3)
        cg = sha512DigestRound(dh, ae, bf, cg, u3)
        bf = sha512DigestRound(cg, dh, ae, bf, v3)
        ae = sha512DigestRound(bf, cg, dh, ae, w8)
    }
    var w81 = sha512ScheduleX2(w0, w1, sha512load(w41, w5), w7)
    var w9 = sha512ScheduleX2(w1, w2, sha512load(w5, w61), w81)
    run {
        val (u4, t4) = add(k[8], w81)
        val (w10, v4) = add(k[9], w9)
        dh = sha512DigestRound(ae, bf, cg, dh, t4)
        cg = sha512DigestRound(dh, ae, bf, cg, u4)
        bf = sha512DigestRound(cg, dh, ae, bf, v4)
        ae = sha512DigestRound(bf, cg, dh, ae, w10)
    }
    // Rounds 20..40
    w0 = sha512ScheduleX2(w2, w3, sha512load(w61, w7), w9)
    w1 = sha512ScheduleX2(w3, w41, sha512load(w7, w81), w0)
    run {
        val (u5, t5) = add(k[10], w0)
        val (w11, v5) = add(k[11], w1)
        dh = sha512DigestRound(ae, bf, cg, dh, t5)
        cg = sha512DigestRound(dh, ae, bf, cg, u5)
        bf = sha512DigestRound(cg, dh, ae, bf, v5)
        ae = sha512DigestRound(bf, cg, dh, ae, w11)
    }
    w2 = sha512ScheduleX2(w41, w5, sha512load(w81, w9), w1)
    w3 = sha512ScheduleX2(w5, w61, sha512load(w9, w0), w2)
    run {
        val (u6, t6) = add(k[12], w2)
        val (w12, v6) = add(k[13], w3)
        dh = sha512DigestRound(ae, bf, cg, dh, t6)
        cg = sha512DigestRound(dh, ae, bf, cg, u6)
        bf = sha512DigestRound(cg, dh, ae, bf, v6)
        ae = sha512DigestRound(bf, cg, dh, ae, w12)
    }
    w41 = sha512ScheduleX2(w61, w7, sha512load(w0, w1), w3)
    w5 = sha512ScheduleX2(w7, w81, sha512load(w1, w2), w41)
    run {
        val (u7, t7) = add(k[14], w41)
        val (w13, v7) = add(k[15], w5)
        dh = sha512DigestRound(ae, bf, cg, dh, t7)
        cg = sha512DigestRound(dh, ae, bf, cg, u7)
        bf = sha512DigestRound(cg, dh, ae, bf, v7)
        ae = sha512DigestRound(bf, cg, dh, ae, w13)
    }
    w61 = sha512ScheduleX2(w81, w9, sha512load(w2, w3), w5)
    w7 = sha512ScheduleX2(w9, w0, sha512load(w3, w41), w61)
    run {
        val (u8, t8) = add(k[16], w61)
        val (w14, v8) = add(k[17], w7)
        dh = sha512DigestRound(ae, bf, cg, dh, t8)
        cg = sha512DigestRound(dh, ae, bf, cg, u8)
        bf = sha512DigestRound(cg, dh, ae, bf, v8)
        ae = sha512DigestRound(bf, cg, dh, ae, w14)
    }
    w81 = sha512ScheduleX2(w0, w1, sha512load(w41, w5), w7)
    w9 = sha512ScheduleX2(w1, w2, sha512load(w5, w61), w81)
    run {
        val (u9, t9) = add(k[18], w81)
        val (w15, v9) = add(k[19], w9)
        dh = sha512DigestRound(ae, bf, cg, dh, t9)
        cg = sha512DigestRound(dh, ae, bf, cg, u9)
        bf = sha512DigestRound(cg, dh, ae, bf, v9)
        ae = sha512DigestRound(bf, cg, dh, ae, w15)
    }
    // Rounds 40..60
    w0 = sha512ScheduleX2(w2, w3, sha512load(w61, w7), w9)
    w1 = sha512ScheduleX2(w3, w41, sha512load(w7, w81), w0)
    run {
        val (u10, t10) = add(k[20], w0)
        val (w16, v10) = add(k[21], w1)
        dh = sha512DigestRound(ae, bf, cg, dh, t10)
        cg = sha512DigestRound(dh, ae, bf, cg, u10)
        bf = sha512DigestRound(cg, dh, ae, bf, v10)
        ae = sha512DigestRound(bf, cg, dh, ae, w16)
    }
    w2 = sha512ScheduleX2(w41, w5, sha512load(w81, w9), w1)
    w3 = sha512ScheduleX2(w5, w61, sha512load(w9, w0), w2)
    run {
        val (u11, t11) = add(k[22], w2)
        val (w17, v11) = add(k[23], w3)
        dh = sha512DigestRound(ae, bf, cg, dh, t11)
        cg = sha512DigestRound(dh, ae, bf, cg, u11)
        bf = sha512DigestRound(cg, dh, ae, bf, v11)
        ae = sha512DigestRound(bf, cg, dh, ae, w17)
    }
    w41 = sha512ScheduleX2(w61, w7, sha512load(w0, w1), w3)
    w5 = sha512ScheduleX2(w7, w81, sha512load(w1, w2), w41)
    run {
        val (u12, t12) = add(k[24], w41)
        val (w18, v12) = add(k[25], w5)
        dh = sha512DigestRound(ae, bf, cg, dh, t12)
        cg = sha512DigestRound(dh, ae, bf, cg, u12)
        bf = sha512DigestRound(cg, dh, ae, bf, v12)
        ae = sha512DigestRound(bf, cg, dh, ae, w18)
    }
    w61 = sha512ScheduleX2(w81, w9, sha512load(w2, w3), w5)
    w7 = sha512ScheduleX2(w9, w0, sha512load(w3, w41), w61)
    run {
        val (u13, t13) = add(k[26], w61)
        val (w19, v13) = add(k[27], w7)
        dh = sha512DigestRound(ae, bf, cg, dh, t13)
        cg = sha512DigestRound(dh, ae, bf, cg, u13)
        bf = sha512DigestRound(cg, dh, ae, bf, v13)
        ae = sha512DigestRound(bf, cg, dh, ae, w19)
    }
    w81 = sha512ScheduleX2(w0, w1, sha512load(w41, w5), w7)
    w9 = sha512ScheduleX2(w1, w2, sha512load(w5, w61), w81)
    run {
        val (u14, t14) = add(k[28], w81)
        val (w20, v14) = add(k[29], w9)
        dh = sha512DigestRound(ae, bf, cg, dh, t14)
        cg = sha512DigestRound(dh, ae, bf, cg, u14)
        bf = sha512DigestRound(cg, dh, ae, bf, v14)
        ae = sha512DigestRound(bf, cg, dh, ae, w20)
    }
    // Rounds 60..80
    w0 = sha512ScheduleX2(w2, w3, sha512load(w61, w7), w9)
    w1 = sha512ScheduleX2(w3, w41, sha512load(w7, w81), w0)
    run {
        val (u15, t15) = add(k[30], w0)
        val (w21, v15) = add(k[31], w1)
        dh = sha512DigestRound(ae, bf, cg, dh, t15)
        cg = sha512DigestRound(dh, ae, bf, cg, u15)
        bf = sha512DigestRound(cg, dh, ae, bf, v15)
        ae = sha512DigestRound(bf, cg, dh, ae, w21)
    }
    w2 = sha512ScheduleX2(w41, w5, sha512load(w81, w9), w1)
    w3 = sha512ScheduleX2(w5, w61, sha512load(w9, w0), w2)
    run {
        val (u16, t16) = add(k[32], w2)
        val (w22, v16) = add(k[33], w3)
        dh = sha512DigestRound(ae, bf, cg, dh, t16)
        cg = sha512DigestRound(dh, ae, bf, cg, u16)
        bf = sha512DigestRound(cg, dh, ae, bf, v16)
        ae = sha512DigestRound(bf, cg, dh, ae, w22)
    }
    w41 = sha512ScheduleX2(w61, w7, sha512load(w0, w1), w3)
    w5 = sha512ScheduleX2(w7, w81, sha512load(w1, w2), w41)
    run {
        val (u17, t17) = add(k[34], w41)
        val (w23, v17) = add(k[35], w5)
        dh = sha512DigestRound(ae, bf, cg, dh, t17)
        cg = sha512DigestRound(dh, ae, bf, cg, u17)
        bf = sha512DigestRound(cg, dh, ae, bf, v17)
        ae = sha512DigestRound(bf, cg, dh, ae, w23)
    }
    w61 = sha512ScheduleX2(w81, w9, sha512load(w2, w3), w5)
    w7 = sha512ScheduleX2(w9, w0, sha512load(w3, w41), w61)
    run {
        val (u18, t18) = add(k[36], w61)
        val (w24, v18) = add(k[37], w7)
        dh = sha512DigestRound(ae, bf, cg, dh, t18)
        cg = sha512DigestRound(dh, ae, bf, cg, u18)
        bf = sha512DigestRound(cg, dh, ae, bf, v18)
        ae = sha512DigestRound(bf, cg, dh, ae, w24)
    }
    w81 = sha512ScheduleX2(w0, w1, sha512load(w41, w5), w7)
    w9 = sha512ScheduleX2(w1, w2, sha512load(w5, w61), w81)
    run {
        val (u19, t19) = add(k[38], w81)
        val (w25, v19) = add(k[39], w9)
        dh = sha512DigestRound(ae, bf, cg, dh, t19)
        cg = sha512DigestRound(dh, ae, bf, cg, u19)
        bf = sha512DigestRound(cg, dh, ae, bf, v19)
        ae = sha512DigestRound(bf, cg, dh, ae, w25)
    }
    val (a, e) = ae
    val (b, f) = bf
    val (c, g) = cg
    val (d, h) = dh
    state[0] = state[0].wrappingAdd(a.toULong())
    state[1] = state[1].wrappingAdd(b.toULong())
    state[2] = state[2].wrappingAdd(c.toULong())
    state[3] = state[3].wrappingAdd(d.toULong())
    state[4] = state[4].wrappingAdd(e.toULong())
    state[5] = state[5].wrappingAdd(f.toULong())
    state[6] = state[6].wrappingAdd(g.toULong())
    state[7] = state[7].wrappingAdd(h.toULong())
}

public fun compress(state: ULongArray, blocks: List<UByteArray>) {
    var state1 = state
    val blockU32 = ULongArray(BLOCK_LEN) { 0uL }
    // since LLVM can't properly use aliasing yet it will make
    // unnecessary state stores without this copy
    val stateCpy = state1
    for (block in blocks) {
        for ((o, chunk) in (blockU32.zip(block.chunksExact(8)))) {
            o = run {
                val bytesTmp0 = chunk
                ((bytesTmp0[0].toULong() shl 56) or (bytesTmp0[1].toULong() shl 48) or (bytesTmp0[2].toULong() shl 40) or (bytesTmp0[3].toULong() shl 32) or (bytesTmp0[4].toULong() shl 24) or (bytesTmp0[5].toULong() shl 16) or (bytesTmp0[6].toULong() shl 8) or bytesTmp0[7].toULong())
            }
        }
        sha512DigestBlockU64(stateCpy, blockU32)
    }
    state1 = stateCpy
}
