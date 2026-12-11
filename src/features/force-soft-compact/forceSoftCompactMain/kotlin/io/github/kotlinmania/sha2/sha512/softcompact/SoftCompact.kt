// port-lint: source sha512/soft_compact.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha512.softcompact

import io.github.kotlinmania.rustlang.core.num.rotateRight
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.slice.rotateRight
import io.github.kotlinmania.sha2.consts.K64

internal fun toU64s(block: UByteArray): ULongArray {
    val res = ULongArray(16) { 0uL }
    for (i in 0 until 16) {
        val chunk = ((((block).sliceArray(8 * i until block.size))).sliceArray(0 until 8)).toULongArray()
        res[i] = run {
            val bytesTmp0 = chunk
            ((bytesTmp0[0].toULong() shl 56) or (bytesTmp0[1].toULong() shl 48) or (bytesTmp0[2].toULong() shl 40) or (bytesTmp0[3].toULong() shl 32) or (bytesTmp0[4].toULong() shl 24) or (bytesTmp0[5].toULong() shl 16) or (bytesTmp0[6].toULong() shl 8) or bytesTmp0[7].toULong())
        }
    }
    return res
}

internal fun compressU64(state: ULongArray, block: ULongArray) {
    var a = state[0]
    var b = state[1]
    var c = state[2]
    var d = state[3]
    var e = state[4]
    var f = state[5]
    var g = state[6]
    var h = state[7]
    val w = MutableList(80) { 0 }
    run { val dstTmp1 = w; val srcTmp1 = block; for (idxTmp1 in srcTmp1.indices) dstTmp1[idxTmp1] = srcTmp1[idxTmp1] }
    for (i in 16 until 80) {
        val w15 = w[i - 15]
        val s0 = (w15.rotateRight(1)) xor (w15.rotateRight(8)) xor (w15 shr 7)
        val w2 = w[i - 2]
        val s1 = (w2.rotateRight(19)) xor (w2.rotateRight(61)) xor (w2 shr 6)
        w[i] = w[i - 16].wrappingAdd(s0).wrappingAdd(w[i - 7]).wrappingAdd(s1)
    }
    for (i1 in 0 until 80) {
        val s11 = e.rotateRight(14u) xor e.rotateRight(18u) xor e.rotateRight(41u)
        val ch = (e and f) xor ((e.inv()) and g)
        val t1 = s11.wrappingAdd(ch).wrappingAdd(K64[i1].toULong()).wrappingAdd(w[i1].toULong()).wrappingAdd(h)
        val s01 = a.rotateRight(28u) xor a.rotateRight(34u) xor a.rotateRight(39u)
        val maj = (a and b) xor (a and c) xor (b and c)
        val t2 = s01.wrappingAdd(maj)
        h = g
        g = f
        f = e
        e = d.wrappingAdd(t1)
        d = c
        c = b
        b = a
        a = t1.wrappingAdd(t2)
    }
    state[0] = state[0].wrappingAdd(a)
    state[1] = state[1].wrappingAdd(b)
    state[2] = state[2].wrappingAdd(c)
    state[3] = state[3].wrappingAdd(d)
    state[4] = state[4].wrappingAdd(e)
    state[5] = state[5].wrappingAdd(f)
    state[6] = state[6].wrappingAdd(g)
    state[7] = state[7].wrappingAdd(h)
}

public fun compress(state: ULongArray, blocks: List<UByteArray>) {
    for (block in ArrayDeque(blocks)) {
        compressU64(state, toU64s(block))
    }
}
