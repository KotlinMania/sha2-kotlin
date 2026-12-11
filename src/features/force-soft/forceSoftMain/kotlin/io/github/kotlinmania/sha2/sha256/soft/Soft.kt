// port-lint: source sha256/soft.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha256.soft

import io.github.kotlinmania.rustlang.core.mem.chunksExact
import io.github.kotlinmania.rustlang.core.num.rotateRight
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.slice.rotateRight
import io.github.kotlinmania.sha2.consts.BLOCK_LEN
import io.github.kotlinmania.sha2.consts.K32X4

internal fun shl(v: UIntArray, o: UInt): UIntArray = uintArrayOf(v[0] shr o.toInt(), v[1] shr o.toInt(), v[2] shr o.toInt(), v[3] shr o.toInt())

internal fun shr(v: UIntArray, o: UInt): UIntArray = uintArrayOf(v[0] shl o.toInt(), v[1] shl o.toInt(), v[2] shl o.toInt(), v[3] shl o.toInt())

internal fun or(a: UIntArray, b: UIntArray): UIntArray = uintArrayOf(a[0] or b[0], a[1] or b[1], a[2] or b[2], a[3] or b[3])

internal fun xor(a: UIntArray, b: UIntArray): UIntArray = uintArrayOf(a[0] xor b[0], a[1] xor b[1], a[2] xor b[2], a[3] xor b[3])

internal fun add(a: UIntArray, b: UIntArray): UIntArray = uintArrayOf(a[0].wrappingAdd(b[0]), a[1].wrappingAdd(b[1]), a[2].wrappingAdd(b[2]), a[3].wrappingAdd(b[3]))

internal fun sha256load(v2: UIntArray, v3: UIntArray): UIntArray = uintArrayOf(v3[3], v2[0], v2[1], v2[2])

internal fun sha256swap(v0: UIntArray): UIntArray = uintArrayOf(v0[2], v0[3], v0[0], v0[1])

internal fun sha256msg1(v0: UIntArray, v1: UIntArray): UIntArray {
    // sigma 0 on vectors
    fun sigma0x4(x: UIntArray): UIntArray {
        val t1 = or(shl(x, 7u), shr(x, 25u))
        val t2 = or(shl(x, 18u), shr(x, 14u))
        val t3 = shl(x, 3u)
        return xor(xor(t1, t2), t3)
    }
    return add(v0, sigma0x4(sha256load(v0, v1)))
}

internal fun sha256msg2(v4: UIntArray, v3: UIntArray): UIntArray {
    val x3 = v4[0]
    val x2 = v4[1]
    val x1 = v4[2]
    val x0 = v4[3]
    val w15 = v3[0]
    val w14 = v3[1]
    val w16 = x0.wrappingAdd(w14.rotateRight(17u) xor w14.rotateRight(19u) xor (w14 shr 10))
    val w17 = x1.wrappingAdd(w15.rotateRight(17u) xor w15.rotateRight(19u) xor (w15 shr 10))
    val w18 = x2.wrappingAdd(w16.rotateRight(17u) xor w16.rotateRight(19u) xor (w16 shr 10))
    val w19 = x3.wrappingAdd(w17.rotateRight(17u) xor w17.rotateRight(19u) xor (w17 shr 10))
    return uintArrayOf(w19, w18, w17, w16)
}

internal fun sha256DigestRoundX2(cdgh: UIntArray, abef: UIntArray, wk: UIntArray): UIntArray {
    // Choose, MD5F, SHA1C
    // Majority, SHA1M
    val wk1 = wk[2]
    val wk0 = wk[3]
    val a0 = abef[0]
    val b0 = abef[1]
    val e0 = abef[2]
    val f0 = abef[3]
    val c0 = cdgh[0]
    val d0 = cdgh[1]
    val g0 = cdgh[2]
    val h0 = cdgh[3]
    // a round
    val x0 = (e0.rotateRight(6u) xor e0.rotateRight(11u) xor e0.rotateRight(25u)).wrappingAdd(g0 xor (e0 and (f0 xor g0))).wrappingAdd(wk0).wrappingAdd(h0)
    val y0 = (a0.rotateRight(2u) xor a0.rotateRight(13u) xor a0.rotateRight(22u)).wrappingAdd((a0 and b0) xor (a0 and c0) xor (b0 and c0))
    val tupleVal = listOf(x0.wrappingAdd(y0), a0, b0, c0, x0.wrappingAdd(d0), e0, f0, g0)
    val a1 = tupleVal[0]
    val b1 = tupleVal[1]
    val c1 = tupleVal[2]
    val d1 = tupleVal[3]
    val e1 = tupleVal[4]
    val f1 = tupleVal[5]
    val g1 = tupleVal[6]
    val h1 = tupleVal[7]
    // a round
    val x1 = (e1.rotateRight(6) xor e1.rotateRight(11) xor e1.rotateRight(25)).wrappingAdd(g1 xor (e1 and (f1 xor g1))).wrappingAdd(wk1).wrappingAdd(h1)
    val y1 = (a1.rotateRight(2) xor a1.rotateRight(13) xor a1.rotateRight(22)).wrappingAdd((a1 and b1) xor (a1 and c1) xor (b1 and c1))
    val tupleVal1 = listOf(x1.wrappingAdd(y1), a1, b1, c1, x1.wrappingAdd(d1), e1, f1, g1)
    val a2 = tupleVal1[0]
    val b2 = tupleVal1[1]
    val e2 = tupleVal1[4]
    val f2 = tupleVal1[5]
    return uintArrayOf(a2, b2, e2, f2)
}

internal fun schedule(v0: UIntArray, v1: UIntArray, v2: UIntArray, v3: UIntArray): UIntArray {
    val t1 = sha256msg1(v0, v1)
    val t2 = sha256load(v2, v3)
    val t3 = add(t1, t2)
    return sha256msg2(t3, v3)
}

/**
 * Process a block with the SHA-256 algorithm.
 */
internal fun sha256DigestBlockU32(state: UIntArray, block: UIntArray) {
    var abef = uintArrayOf(state[0], state[1], state[4], state[5])
    var cdgh = uintArrayOf(state[2], state[3], state[6], state[7])
    // Rounds 0..64
    var w0 = uintArrayOf(block[3], block[2], block[1], block[0])
    var w1 = uintArrayOf(block[7], block[6], block[5], block[4])
    var w2 = uintArrayOf(block[11], block[10], block[9], block[8])
    var w3 = uintArrayOf(block[15], block[14], block[13], block[12])
    var w4: UIntArray
    run {
        val t1 = add(w0, K32X4[0])
        cdgh = sha256DigestRoundX2(cdgh, abef, t1)
        val t2 = sha256swap(t1)
        abef = sha256DigestRoundX2(abef, cdgh, t2)
    }
    run {
        val t11 = add(w1, K32X4[1])
        cdgh = sha256DigestRoundX2(cdgh, abef, t11)
        val t21 = sha256swap(t11)
        abef = sha256DigestRoundX2(abef, cdgh, t21)
    }
    run {
        val t12 = add(w2, K32X4[2])
        cdgh = sha256DigestRoundX2(cdgh, abef, t12)
        val t22 = sha256swap(t12)
        abef = sha256DigestRoundX2(abef, cdgh, t22)
    }
    run {
        val t13 = add(w3, K32X4[3])
        cdgh = sha256DigestRoundX2(cdgh, abef, t13)
        val t23 = sha256swap(t13)
        abef = sha256DigestRoundX2(abef, cdgh, t23)
    }
    run {
        w4 = schedule(w0, w1, w2, w3)
        run {
            val t14 = add(w4, K32X4[4])
            cdgh = sha256DigestRoundX2(cdgh, abef, t14)
            val t24 = sha256swap(t14)
            abef = sha256DigestRoundX2(abef, cdgh, t24)
        }
    }
    run {
        w0 = schedule(w1, w2, w3, w4)
        run {
            val t15 = add(w0, K32X4[5])
            cdgh = sha256DigestRoundX2(cdgh, abef, t15)
            val t25 = sha256swap(t15)
            abef = sha256DigestRoundX2(abef, cdgh, t25)
        }
    }
    run {
        w1 = schedule(w2, w3, w4, w0)
        run {
            val t16 = add(w1, K32X4[6])
            cdgh = sha256DigestRoundX2(cdgh, abef, t16)
            val t26 = sha256swap(t16)
            abef = sha256DigestRoundX2(abef, cdgh, t26)
        }
    }
    run {
        w2 = schedule(w3, w4, w0, w1)
        run {
            val t17 = add(w2, K32X4[7])
            cdgh = sha256DigestRoundX2(cdgh, abef, t17)
            val t27 = sha256swap(t17)
            abef = sha256DigestRoundX2(abef, cdgh, t27)
        }
    }
    run {
        w3 = schedule(w4, w0, w1, w2)
        run {
            val t18 = add(w3, K32X4[8])
            cdgh = sha256DigestRoundX2(cdgh, abef, t18)
            val t28 = sha256swap(t18)
            abef = sha256DigestRoundX2(abef, cdgh, t28)
        }
    }
    run {
        w4 = schedule(w0, w1, w2, w3)
        run {
            val t19 = add(w4, K32X4[9])
            cdgh = sha256DigestRoundX2(cdgh, abef, t19)
            val t29 = sha256swap(t19)
            abef = sha256DigestRoundX2(abef, cdgh, t29)
        }
    }
    run {
        w0 = schedule(w1, w2, w3, w4)
        run {
            val t110 = add(w0, K32X4[10])
            cdgh = sha256DigestRoundX2(cdgh, abef, t110)
            val t210 = sha256swap(t110)
            abef = sha256DigestRoundX2(abef, cdgh, t210)
        }
    }
    run {
        w1 = schedule(w2, w3, w4, w0)
        run {
            val t111 = add(w1, K32X4[11])
            cdgh = sha256DigestRoundX2(cdgh, abef, t111)
            val t211 = sha256swap(t111)
            abef = sha256DigestRoundX2(abef, cdgh, t211)
        }
    }
    run {
        w2 = schedule(w3, w4, w0, w1)
        run {
            val t112 = add(w2, K32X4[12])
            cdgh = sha256DigestRoundX2(cdgh, abef, t112)
            val t212 = sha256swap(t112)
            abef = sha256DigestRoundX2(abef, cdgh, t212)
        }
    }
    run {
        w3 = schedule(w4, w0, w1, w2)
        run {
            val t113 = add(w3, K32X4[13])
            cdgh = sha256DigestRoundX2(cdgh, abef, t113)
            val t213 = sha256swap(t113)
            abef = sha256DigestRoundX2(abef, cdgh, t213)
        }
    }
    run {
        w4 = schedule(w0, w1, w2, w3)
        run {
            val t114 = add(w4, K32X4[14])
            cdgh = sha256DigestRoundX2(cdgh, abef, t114)
            val t214 = sha256swap(t114)
            abef = sha256DigestRoundX2(abef, cdgh, t214)
        }
    }
    run {
        w0 = schedule(w1, w2, w3, w4)
        run {
            val t115 = add(w0, K32X4[15])
            cdgh = sha256DigestRoundX2(cdgh, abef, t115)
            val t215 = sha256swap(t115)
            abef = sha256DigestRoundX2(abef, cdgh, t215)
        }
    }
    val a = abef[0]
    val b = abef[1]
    val e = abef[2]
    val f = abef[3]
    val c = cdgh[0]
    val d = cdgh[1]
    val g = cdgh[2]
    val h = cdgh[3]
    state[0] = state[0].wrappingAdd(a)
    state[1] = state[1].wrappingAdd(b)
    state[2] = state[2].wrappingAdd(c)
    state[3] = state[3].wrappingAdd(d)
    state[4] = state[4].wrappingAdd(e)
    state[5] = state[5].wrappingAdd(f)
    state[6] = state[6].wrappingAdd(g)
    state[7] = state[7].wrappingAdd(h)
}

public fun compress(state: UIntArray, blocks: List<UByteArray>) {
    var state1 = state
    val blockU32 = UIntArray(BLOCK_LEN) { 0u }
    // since LLVM can't properly use aliasing yet it will make
    // unnecessary state stores without this copy
    val stateCpy = state1
    for (block in blocks) {
        for ((o, chunk) in (blockU32.zip(block.chunksExact(4)))) {
            o = run {
                val bytesTmp0 = chunk
                ((bytesTmp0[0].toUInt() shl 24) or (bytesTmp0[1].toUInt() shl 16) or (bytesTmp0[2].toUInt() shl 8) or bytesTmp0[3].toUInt())
            }
        }
        sha256DigestBlockU32(stateCpy, blockU32)
    }
    state1 = stateCpy
}
