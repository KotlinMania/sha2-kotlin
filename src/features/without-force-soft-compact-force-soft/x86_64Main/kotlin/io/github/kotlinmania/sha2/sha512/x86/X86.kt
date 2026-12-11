// port-lint: source sha512/x86.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha512.x86

import io.github.kotlinmania.avx2cpuid.get
import io.github.kotlinmania.rustlang.core.arch.x8664.*
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.mem.constPtrFromRustCast
import io.github.kotlinmania.rustlang.core.mem.rustDerefPtr
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.rotateRight
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.constptr.wrappingAdd
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.sha2.consts.K64

// SHA-512 `x86`/`x8664` backend

public fun compress(state: ULongArray, blocks: List<UByteArray>) {
    // Note: Replace with https://github.com/rust-lang/rfcs/pull/2725
    // after stabilization
    if (get()) {
        run {
            sha512CompressX8664Avx2(state, blocks)
        }
    } else {
        io.github.kotlinmania.sha2.sha512.soft.compress(state, blocks)
    }
}

internal fun sha512CompressX8664Avx2(state: ULongArray, blocks: List<UByteArray>) {
    var startBlock = 0
    if (blocks.size and 0x1 != 0) {
        sha512CompressX8664Avx(state, blocks[0])
        startBlock += 1
    }
    val ms: MsgSchedule = run { val repeatElem0 = mmSetzeroSi128(); List(8) { repeatElem0 } }
    val t2: RoundStates = run { val repeatElem1 = mmSetzeroSi128(); List(40) { repeatElem1 } }
    val x = run { val repeatElem2 = mm256SetzeroSi256(); MutableList(8) { repeatElem2 } }
    for (i in (startBlock until blocks.size).stepBy(2)) {
        loadDataAvx2(x, ms, t2, (blocks.asPtr().add(i.toInt(), PrimitiveArrayLayouts.uByteArray((128).toInt()))).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
        // First block
        var currentState = state
        rounds063Avx2(currentState, x, ms, t2)
        rounds6479(currentState, ms)
        accumulateState(state, currentState)
        // Second block
        currentState = state
        processSecondBlock(currentState, t2)
        accumulateState(state, currentState)
    }
}

internal fun sha512CompressX8664Avx(state: ULongArray, block: UByteArray) {
    val ms = run { val repeatElem3 = mmSetzeroSi128(); MutableList(8) { repeatElem3 } }
    val x = run { val repeatElem4 = mmSetzeroSi128(); MutableList(8) { repeatElem4 } }
    // Reduced to single iteration
    val currentState = state
    loadDataAvx(x, ms, (block.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) })
    rounds063Avx(currentState, x, ms)
    rounds6479(currentState, ms)
    accumulateState(state, currentState)
}

internal fun loadDataAvx(x: List<M128i>, ms: MsgSchedule, data: ConstPtr) {
    val mask = mmSetrEpi32(0x04050607, 0x00010203, 0x0c0d0e0f, 0x08090a0b)
    x[0] = mmLoaduSi128(data.add(0, NativeHandleTypeLayout<M128i>()))
    x[0] = mmShuffleEpi8(x[0], mask)
    val y = mmAddEpi64(x[0], mmLoaduSi128(constPtrFromRustCast(K64[2 * 0])))
    ms[0] = y
    x[1] = mmLoaduSi128(data.add(1, NativeHandleTypeLayout<M128i>()))
    x[1] = mmShuffleEpi8(x[1], mask)
    val y1 = mmAddEpi64(x[1], mmLoaduSi128(constPtrFromRustCast(K64[2 * 1])))
    ms[1] = y1
    x[2] = mmLoaduSi128(data.add(2, NativeHandleTypeLayout<M128i>()))
    x[2] = mmShuffleEpi8(x[2], mask)
    val y2 = mmAddEpi64(x[2], mmLoaduSi128(constPtrFromRustCast(K64[2 * 2])))
    ms[2] = y2
    x[3] = mmLoaduSi128(data.add(3, NativeHandleTypeLayout<M128i>()))
    x[3] = mmShuffleEpi8(x[3], mask)
    val y3 = mmAddEpi64(x[3], mmLoaduSi128(constPtrFromRustCast(K64[2 * 3])))
    ms[3] = y3
    x[4] = mmLoaduSi128(data.add(4, NativeHandleTypeLayout<M128i>()))
    x[4] = mmShuffleEpi8(x[4], mask)
    val y4 = mmAddEpi64(x[4], mmLoaduSi128(constPtrFromRustCast(K64[2 * 4])))
    ms[4] = y4
    x[5] = mmLoaduSi128(data.add(5, NativeHandleTypeLayout<M128i>()))
    x[5] = mmShuffleEpi8(x[5], mask)
    val y5 = mmAddEpi64(x[5], mmLoaduSi128(constPtrFromRustCast(K64[2 * 5])))
    ms[5] = y5
    x[6] = mmLoaduSi128(data.add(6, NativeHandleTypeLayout<M128i>()))
    x[6] = mmShuffleEpi8(x[6], mask)
    val y6 = mmAddEpi64(x[6], mmLoaduSi128(constPtrFromRustCast(K64[2 * 6])))
    ms[6] = y6
    x[7] = mmLoaduSi128(data.add(7, NativeHandleTypeLayout<M128i>()))
    x[7] = mmShuffleEpi8(x[7], mask)
    val y7 = mmAddEpi64(x[7], mmLoaduSi128(constPtrFromRustCast(K64[2 * 7])))
    ms[7] = y7
}

internal fun loadDataAvx2(x: List<M256i>, ms: MsgSchedule, t2: RoundStates, data: ConstPtr) {
    val mask = mm256SetEpi64x(0x08090A0B0C0D0E0FL, 0x0001020304050607L, 0x08090A0B0C0D0E0FL, 0x0001020304050607L)
    x[0] = mm256Insertf128Si256(x[0], mmLoaduSi128(data.add((8 + 0).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[0] = mm256Insertf128Si256(x[0], mmLoaduSi128(data.add(0, NativeHandleTypeLayout<M128i>())), 0)
    x[0] = mm256ShuffleEpi8(x[0], mask)
    val t = mmLoaduSi128(K64.asPtr().add((0 * 2).toInt(), PrimitiveLayouts.U64))
    val y = mm256AddEpi64(x[0], mm256SetM128i(t, t))
    ms[0] = mm256Extracti128Si256(y, 0)
    t2[0] = mm256Extracti128Si256(y, 1)
    x[1] = mm256Insertf128Si256(x[1], mmLoaduSi128(data.add((8 + 1).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[1] = mm256Insertf128Si256(x[1], mmLoaduSi128(data.add(1, NativeHandleTypeLayout<M128i>())), 0)
    x[1] = mm256ShuffleEpi8(x[1], mask)
    val t1 = mmLoaduSi128(K64.asPtr().add((1 * 2).toInt(), PrimitiveLayouts.U64))
    val y1 = mm256AddEpi64(x[1], mm256SetM128i(t1, t1))
    ms[1] = mm256Extracti128Si256(y1, 0)
    t2[1] = mm256Extracti128Si256(y1, 1)
    x[2] = mm256Insertf128Si256(x[2], mmLoaduSi128(data.add((8 + 2).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[2] = mm256Insertf128Si256(x[2], mmLoaduSi128(data.add(2, NativeHandleTypeLayout<M128i>())), 0)
    x[2] = mm256ShuffleEpi8(x[2], mask)
    val t3 = mmLoaduSi128(K64.asPtr().add((2 * 2).toInt(), PrimitiveLayouts.U64))
    val y2 = mm256AddEpi64(x[2], mm256SetM128i(t3, t3))
    ms[2] = mm256Extracti128Si256(y2, 0)
    t2[2] = mm256Extracti128Si256(y2, 1)
    x[3] = mm256Insertf128Si256(x[3], mmLoaduSi128(data.add((8 + 3).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[3] = mm256Insertf128Si256(x[3], mmLoaduSi128(data.add(3, NativeHandleTypeLayout<M128i>())), 0)
    x[3] = mm256ShuffleEpi8(x[3], mask)
    val t4 = mmLoaduSi128(K64.asPtr().add((3 * 2).toInt(), PrimitiveLayouts.U64))
    val y3 = mm256AddEpi64(x[3], mm256SetM128i(t4, t4))
    ms[3] = mm256Extracti128Si256(y3, 0)
    t2[3] = mm256Extracti128Si256(y3, 1)
    x[4] = mm256Insertf128Si256(x[4], mmLoaduSi128(data.add((8 + 4).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[4] = mm256Insertf128Si256(x[4], mmLoaduSi128(data.add(4, NativeHandleTypeLayout<M128i>())), 0)
    x[4] = mm256ShuffleEpi8(x[4], mask)
    val t5 = mmLoaduSi128(K64.asPtr().add((4 * 2).toInt(), PrimitiveLayouts.U64))
    val y4 = mm256AddEpi64(x[4], mm256SetM128i(t5, t5))
    ms[4] = mm256Extracti128Si256(y4, 0)
    t2[4] = mm256Extracti128Si256(y4, 1)
    x[5] = mm256Insertf128Si256(x[5], mmLoaduSi128(data.add((8 + 5).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[5] = mm256Insertf128Si256(x[5], mmLoaduSi128(data.add(5, NativeHandleTypeLayout<M128i>())), 0)
    x[5] = mm256ShuffleEpi8(x[5], mask)
    val t6 = mmLoaduSi128(K64.asPtr().add((5 * 2).toInt(), PrimitiveLayouts.U64))
    val y5 = mm256AddEpi64(x[5], mm256SetM128i(t6, t6))
    ms[5] = mm256Extracti128Si256(y5, 0)
    t2[5] = mm256Extracti128Si256(y5, 1)
    x[6] = mm256Insertf128Si256(x[6], mmLoaduSi128(data.add((8 + 6).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[6] = mm256Insertf128Si256(x[6], mmLoaduSi128(data.add(6, NativeHandleTypeLayout<M128i>())), 0)
    x[6] = mm256ShuffleEpi8(x[6], mask)
    val t7 = mmLoaduSi128(K64.asPtr().add((6 * 2).toInt(), PrimitiveLayouts.U64))
    val y6 = mm256AddEpi64(x[6], mm256SetM128i(t7, t7))
    ms[6] = mm256Extracti128Si256(y6, 0)
    t2[6] = mm256Extracti128Si256(y6, 1)
    x[7] = mm256Insertf128Si256(x[7], mmLoaduSi128(data.add((8 + 7).toInt(), NativeHandleTypeLayout<M128i>())), 1)
    x[7] = mm256Insertf128Si256(x[7], mmLoaduSi128(data.add(7, NativeHandleTypeLayout<M128i>())), 0)
    x[7] = mm256ShuffleEpi8(x[7], mask)
    val t8 = mmLoaduSi128(K64.asPtr().add((7 * 2).toInt(), PrimitiveLayouts.U64))
    val y7 = mm256AddEpi64(x[7], mm256SetM128i(t8, t8))
    ms[7] = mm256Extracti128Si256(y7, 0)
    t2[7] = mm256Extracti128Si256(y7, 1)
}

internal fun rounds063Avx(currentState: State, x: List<M128i>, ms: MsgSchedule) {
    var k64Idx: Int = SHA512_BLOCK_WORDS_NUM
    for (unused in 0 until 4) {
        for (j in 0 until 8) {
            val k64 = mmLoaduSi128(constPtrFromRustCast(K64[k64Idx]))
            val y = sha512UpdateXAvx(x, k64)
            run {
                val ms1 = castMs(ms)
                shaRound(currentState, ms1[2 * j])
                shaRound(currentState, ms1[2 * j + 1])
            }
            ms[j] = y
            k64Idx += 2
        }
    }
}

internal fun rounds063Avx2(currentState: State, x: List<M256i>, ms: MsgSchedule, t2: RoundStates) {
    var k64x4Idx: Int = SHA512_BLOCK_WORDS_NUM
    for (i in 1 until 5) {
        for (j in 0 until 8) {
            val t = mmLoaduSi128(K64.asPtr().add(k64x4Idx, PrimitiveLayouts.U64))
            val y = sha512UpdateXAvx2(x, mm256SetM128i(t, t))
            run {
                val ms1 = castMs(ms)
                shaRound(currentState, ms1[2 * j])
                shaRound(currentState, ms1[2 * j + 1])
            }
            ms[j] = mm256Extracti128Si256(y, 0)
            t2[8 * i + j] = mm256Extracti128Si256(y, 1)
            k64x4Idx += 2
        }
    }
}

internal fun rounds6479(currentState: State, ms: MsgSchedule) {
    val ms1 = castMs(ms)
    for (i in 64 until 80) {
        shaRound(currentState, ms1[i and 0xf])
    }
}

internal fun processSecondBlock(currentState: State, t2: RoundStates) {
    for (t21 in castRs(t2)) {
        shaRound(currentState, t21)
    }
}

internal fun shaRound(s: State, x: ULong) {
    // Choose, MD5F, SHA1C

    // Majority, SHA1M
    val t = x.wrappingAdd(s[7]).wrappingAdd(s[4].rotateRight(14u) xor s[4].rotateRight(18u) xor s[4].rotateRight(41u)).wrappingAdd(s[6] xor (s[4] and (s[5] xor s[6])))
    s[7] = t.wrappingAdd(s[0].rotateRight(28u) xor s[0].rotateRight(34u) xor s[0].rotateRight(39u)).wrappingAdd((s[0] and s[1]) xor (s[0] and s[2]) xor (s[1] and s[2]))
    s[3] = s[3].wrappingAdd(t)
    run {
        val tmp = s[7]
        s[7] = s[6]
        s[6] = s[5]
        s[5] = s[4]
        s[4] = s[3]
        s[3] = s[2]
        s[2] = s[1]
        s[1] = s[0]
        s[0] = tmp
    }
}

internal fun accumulateState(dst: State, src: State) {
    for (i in 0 until SHA512_HASH_WORDS_NUM) {
        dst[i] = dst[i].wrappingAdd(src[i])
    }
}

internal fun sha512UpdateXAvx(x: List<M128i>, k64: M128i): M128i {
    var t0 = mmAlignrEpi8(x[1], x[0], 8)
    var t3 = mmAlignrEpi8(x[5], x[4], 8)
    var t2 = mmSrliEpi64(t0, 1)
    x[0] = mmAddEpi64(x[0], t3)
    t3 = mmSrliEpi64(t0, 7)
    var t1 = mmSlliEpi64(t0, 64 - 8)
    t0 = mmXorSi128(t3, t2)
    t2 = mmSrliEpi64(t2, 8 - 1)
    t0 = mmXorSi128(t0, t1)
    t1 = mmSlliEpi64(t1, 8 - 1)
    t0 = mmXorSi128(t0, t2)
    t0 = mmXorSi128(t0, t1)
    t3 = mmSrliEpi64(x[7], 6)
    t2 = mmSlliEpi64(x[7], 64 - 61)
    x[0] = mmAddEpi64(x[0], t0)
    t1 = mmSrliEpi64(x[7], 19)
    t3 = mmXorSi128(t3, t2)
    t2 = mmSlliEpi64(t2, 61 - 19)
    t3 = mmXorSi128(t3, t1)
    t1 = mmSrliEpi64(t1, 61 - 19)
    t3 = mmXorSi128(t3, t2)
    t3 = mmXorSi128(t3, t1)
    x[0] = mmAddEpi64(x[0], t3)
    val temp = x[0]
    x[0] = x[1]
    x[1] = x[2]
    x[2] = x[3]
    x[3] = x[4]
    x[4] = x[5]
    x[5] = x[6]
    x[6] = x[7]
    x[7] = temp
    return mmAddEpi64(x[7], k64)
}

internal fun sha512UpdateXAvx2(x: List<M256i>, k64: M256i): M256i {
    var t0 = mm256AlignrEpi8(x[1], x[0], 8)
    var t3 = mm256AlignrEpi8(x[5], x[4], 8)
    var t2 = mm256SrliEpi64(t0, 1)
    x[0] = mm256AddEpi64(x[0], t3)
    t3 = mm256SrliEpi64(t0, 7)
    var t1 = mm256SlliEpi64(t0, 64 - 8)
    t0 = mm256XorSi256(t3, t2)
    t2 = mm256SrliEpi64(t2, 8 - 1)
    t0 = mm256XorSi256(t0, t1)
    t1 = mm256SlliEpi64(t1, 8 - 1)
    t0 = mm256XorSi256(t0, t2)
    t0 = mm256XorSi256(t0, t1)
    t3 = mm256SrliEpi64(x[7], 6)
    t2 = mm256SlliEpi64(x[7], 64 - 61)
    x[0] = mm256AddEpi64(x[0], t0)
    t1 = mm256SrliEpi64(x[7], 19)
    t3 = mm256XorSi256(t3, t2)
    t2 = mm256SlliEpi64(t2, 61 - 19)
    t3 = mm256XorSi256(t3, t1)
    t1 = mm256SrliEpi64(t1, 61 - 19)
    t3 = mm256XorSi256(t3, t2)
    t3 = mm256XorSi256(t3, t1)
    x[0] = mm256AddEpi64(x[0], t3)
    val temp = x[0]
    x[0] = x[1]
    x[1] = x[2]
    x[2] = x[3]
    x[3] = x[4]
    x[4] = x[5]
    x[5] = x[6]
    x[6] = x[7]
    x[7] = temp
    return mm256AddEpi64(x[7], k64)
}

internal fun castMs(ms: MsgSchedule): ULongArray = rustDerefPtr<List<M128i>>((constPtrFromRustCast(ms)))

internal fun castRs(rs: RoundStates): ULongArray = rustDerefPtr<List<M128i>>((constPtrFromRustCast(rs)))

public typealias State = ULongArray

public typealias MsgSchedule = List<M128i>

public typealias RoundStates = List<M128i>

public val SHA512_BLOCK_BYTE_LEN: Int = 128

public val SHA512_ROUNDS_NUM: Int = 80

public val SHA512_HASH_BYTE_LEN: Int = 64

public val SHA512_HASH_WORDS_NUM: Int = SHA512_HASH_BYTE_LEN / sizeOf<ULong>(typeLayoutT = PrimitiveLayouts.U64)

public val SHA512_BLOCK_WORDS_NUM: Int = SHA512_BLOCK_BYTE_LEN / sizeOf<ULong>(typeLayoutT = PrimitiveLayouts.U64)
