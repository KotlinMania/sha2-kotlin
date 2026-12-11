// port-lint: source sha256/x86.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.sha2.sha256.x86

import io.github.kotlinmania.rustlang.core.arch.x8664.*
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.asMutPtr
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.mutptr.add
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.sha2.consts.K32X4
import io.github.kotlinmania.shanicpuid.get

// SHA-256 `x86`/`x8664` backend

internal fun schedule(v0: M128i, v1: M128i, v2: M128i, v3: M128i): M128i {
    val t1 = mmSha256msg1Epu32(v0, v1)
    val t2 = mmAlignrEpi8(v3, v2, 4)
    val t3 = mmAddEpi32(t1, t2)
    return mmSha256msg2Epu32(t3, v3)
}

// we use unaligned loads with `__m128i` pointers
internal fun digestBlocks(state: UIntArray, blocks: List<UByteArray>) {
    val mask: M128i = mmSetEpi64x(0x0C0D0E0F08090A0BuL.toLong(), 0x0405060700010203uL.toLong())
    val statePtr = (state.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }
    val dcba = mmLoaduSi128(statePtr.add(0, NativeHandleTypeLayout<M128i>()))
    val efgh = mmLoaduSi128(statePtr.add(1, NativeHandleTypeLayout<M128i>()))
    val cdab = mmShuffleEpi32(dcba, 0xB1)
    val efgh1 = mmShuffleEpi32(efgh, 0x1B)
    var abef = mmAlignrEpi8(cdab, efgh1, 8)
    var cdgh = mmBlendEpi16(efgh1, cdab, 0xF0)
    for (block in blocks) {
        val abefSave = abef
        val cdghSave = cdgh
        val dataPtr = (block.asPtr()).let { ptrSrc -> ConstPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }
        var w0 = mmShuffleEpi8(mmLoaduSi128(dataPtr.add(0, NativeHandleTypeLayout<M128i>())), mask)
        var w1 = mmShuffleEpi8(mmLoaduSi128(dataPtr.add(1, NativeHandleTypeLayout<M128i>())), mask)
        var w2 = mmShuffleEpi8(mmLoaduSi128(dataPtr.add(2, NativeHandleTypeLayout<M128i>())), mask)
        var w3 = mmShuffleEpi8(mmLoaduSi128(dataPtr.add(3, NativeHandleTypeLayout<M128i>())), mask)
        var w4: M128i
        run {
            val k = K32X4[0]
            val kv = mmSetEpi32(k[0].toInt(), k[1].toInt(), k[2].toInt(), k[3].toInt())
            val t1 = mmAddEpi32(w0, kv)
            cdgh = mmSha256rnds2Epu32(cdgh, abef, t1)
            val t2 = mmShuffleEpi32(t1, 0x0E)
            abef = mmSha256rnds2Epu32(abef, cdgh, t2)
        }
        run {
            val k1 = K32X4[1]
            val kv1 = mmSetEpi32(k1[0].toInt(), k1[1].toInt(), k1[2].toInt(), k1[3].toInt())
            val t11 = mmAddEpi32(w1, kv1)
            cdgh = mmSha256rnds2Epu32(cdgh, abef, t11)
            val t21 = mmShuffleEpi32(t11, 0x0E)
            abef = mmSha256rnds2Epu32(abef, cdgh, t21)
        }
        run {
            val k2 = K32X4[2]
            val kv2 = mmSetEpi32(k2[0].toInt(), k2[1].toInt(), k2[2].toInt(), k2[3].toInt())
            val t12 = mmAddEpi32(w2, kv2)
            cdgh = mmSha256rnds2Epu32(cdgh, abef, t12)
            val t22 = mmShuffleEpi32(t12, 0x0E)
            abef = mmSha256rnds2Epu32(abef, cdgh, t22)
        }
        run {
            val k3 = K32X4[3]
            val kv3 = mmSetEpi32(k3[0].toInt(), k3[1].toInt(), k3[2].toInt(), k3[3].toInt())
            val t13 = mmAddEpi32(w3, kv3)
            cdgh = mmSha256rnds2Epu32(cdgh, abef, t13)
            val t23 = mmShuffleEpi32(t13, 0x0E)
            abef = mmSha256rnds2Epu32(abef, cdgh, t23)
        }
        run {
            w4 = schedule(w0, w1, w2, w3)
            run {
                val k4 = K32X4[4]
                val kv4 = mmSetEpi32(k4[0].toInt(), k4[1].toInt(), k4[2].toInt(), k4[3].toInt())
                val t14 = mmAddEpi32(w4, kv4)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t14)
                val t24 = mmShuffleEpi32(t14, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t24)
            }
        }
        run {
            w0 = schedule(w1, w2, w3, w4)
            run {
                val k5 = K32X4[5]
                val kv5 = mmSetEpi32(k5[0].toInt(), k5[1].toInt(), k5[2].toInt(), k5[3].toInt())
                val t15 = mmAddEpi32(w0, kv5)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t15)
                val t25 = mmShuffleEpi32(t15, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t25)
            }
        }
        run {
            w1 = schedule(w2, w3, w4, w0)
            run {
                val k6 = K32X4[6]
                val kv6 = mmSetEpi32(k6[0].toInt(), k6[1].toInt(), k6[2].toInt(), k6[3].toInt())
                val t16 = mmAddEpi32(w1, kv6)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t16)
                val t26 = mmShuffleEpi32(t16, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t26)
            }
        }
        run {
            w2 = schedule(w3, w4, w0, w1)
            run {
                val k7 = K32X4[7]
                val kv7 = mmSetEpi32(k7[0].toInt(), k7[1].toInt(), k7[2].toInt(), k7[3].toInt())
                val t17 = mmAddEpi32(w2, kv7)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t17)
                val t27 = mmShuffleEpi32(t17, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t27)
            }
        }
        run {
            w3 = schedule(w4, w0, w1, w2)
            run {
                val k8 = K32X4[8]
                val kv8 = mmSetEpi32(k8[0].toInt(), k8[1].toInt(), k8[2].toInt(), k8[3].toInt())
                val t18 = mmAddEpi32(w3, kv8)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t18)
                val t28 = mmShuffleEpi32(t18, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t28)
            }
        }
        run {
            w4 = schedule(w0, w1, w2, w3)
            run {
                val k9 = K32X4[9]
                val kv9 = mmSetEpi32(k9[0].toInt(), k9[1].toInt(), k9[2].toInt(), k9[3].toInt())
                val t19 = mmAddEpi32(w4, kv9)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t19)
                val t29 = mmShuffleEpi32(t19, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t29)
            }
        }
        run {
            w0 = schedule(w1, w2, w3, w4)
            run {
                val k10 = K32X4[10]
                val kv10 = mmSetEpi32(k10[0].toInt(), k10[1].toInt(), k10[2].toInt(), k10[3].toInt())
                val t110 = mmAddEpi32(w0, kv10)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t110)
                val t210 = mmShuffleEpi32(t110, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t210)
            }
        }
        run {
            w1 = schedule(w2, w3, w4, w0)
            run {
                val k11 = K32X4[11]
                val kv11 = mmSetEpi32(k11[0].toInt(), k11[1].toInt(), k11[2].toInt(), k11[3].toInt())
                val t111 = mmAddEpi32(w1, kv11)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t111)
                val t211 = mmShuffleEpi32(t111, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t211)
            }
        }
        run {
            w2 = schedule(w3, w4, w0, w1)
            run {
                val k12 = K32X4[12]
                val kv12 = mmSetEpi32(k12[0].toInt(), k12[1].toInt(), k12[2].toInt(), k12[3].toInt())
                val t112 = mmAddEpi32(w2, kv12)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t112)
                val t212 = mmShuffleEpi32(t112, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t212)
            }
        }
        run {
            w3 = schedule(w4, w0, w1, w2)
            run {
                val k13 = K32X4[13]
                val kv13 = mmSetEpi32(k13[0].toInt(), k13[1].toInt(), k13[2].toInt(), k13[3].toInt())
                val t113 = mmAddEpi32(w3, kv13)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t113)
                val t213 = mmShuffleEpi32(t113, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t213)
            }
        }
        run {
            w4 = schedule(w0, w1, w2, w3)
            run {
                val k14 = K32X4[14]
                val kv14 = mmSetEpi32(k14[0].toInt(), k14[1].toInt(), k14[2].toInt(), k14[3].toInt())
                val t114 = mmAddEpi32(w4, kv14)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t114)
                val t214 = mmShuffleEpi32(t114, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t214)
            }
        }
        run {
            w0 = schedule(w1, w2, w3, w4)
            run {
                val k15 = K32X4[15]
                val kv15 = mmSetEpi32(k15[0].toInt(), k15[1].toInt(), k15[2].toInt(), k15[3].toInt())
                val t115 = mmAddEpi32(w0, kv15)
                cdgh = mmSha256rnds2Epu32(cdgh, abef, t115)
                val t215 = mmShuffleEpi32(t115, 0x0E)
                abef = mmSha256rnds2Epu32(abef, cdgh, t215)
            }
        }
        abef = mmAddEpi32(abef, abefSave)
        cdgh = mmAddEpi32(cdgh, cdghSave)
    }
    val feba = mmShuffleEpi32(abef, 0x1B)
    val dchg = mmShuffleEpi32(cdgh, 0xB1)
    val dcba1 = mmBlendEpi16(feba, dchg, 0xF0)
    val hgef = mmAlignrEpi8(dchg, feba, 8)
    val statePtrMut = (state.asMutPtr()).let { ptrSrc -> MutPtr(ptrSrc.rawAddress, ptrSrc.rawMeta) }
    mmStoreuSi128(statePtrMut.add(0, NativeHandleTypeLayout<M128i>()), dcba1)
    mmStoreuSi128(statePtrMut.add(1, NativeHandleTypeLayout<M128i>()), hgef)
}

public fun compress(state: UIntArray, blocks: List<UByteArray>) {
    // Note: Replace with https://github.com/rust-lang/rfcs/pull/2725
    // after stabilization
    if (get()) {
        run {
            digestBlocks(state, blocks)
        }
    } else {
        io.github.kotlinmania.sha2.sha256.soft.compress(state, blocks)
    }
}
