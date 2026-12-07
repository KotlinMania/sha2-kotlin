@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalStdlibApi::class)

package io.github.kotlinmania.sha2

import io.github.kotlinmania.digest.coreapi.Buffer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class Sha512LengthParityTest {
    private fun assertSnapshot(blockLen: ULong, extraBlocks: Int, tailLen: Int, expected: String) {
        for (typed in listOf(false, true)) {
            val core = Sha512VarCore(H512_512.copyOf(), blockLen)
            val blocks = Array(extraBlocks) { ByteArray(128) }
            val tail = ByteArray(tailLen) { it.toByte() }
            val out = ByteArray(64)
            if (typed) {
                core.updateBlocks(blocks.toList())
                val buffer = Buffer<Sha512VarCore>(128)
                buffer.digestBlocks(tail) { core.updateBlocks(it) }
                core.finalizeVariableCore(buffer, out)
                assertEquals(0, buffer.getPos())
            } else {
                core.updateBlocks(blocks.toList())
                core.finalizeVariableCore(tail, tail.size, out)
            }
            assertContentEquals(expected.hexToByteArray(), out)
        }
    }

    @Test
    fun emptyStateIsUnchanged() {
        assertSnapshot(0uL, 0, 0, "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e")
    }

    @Test
    fun lengthUsesTheHighWordBeforeTheBlockCounterOverflows() {
        assertSnapshot(1uL shl 54, 0, 0, "4e15588b073f68f07592e9a51190a7e00e2efaaa365fb318f27e82e5c6df94a862d54b825cefcc3bd28977fcefc7fd8cac281f334977797ea395dbff21311a72")
    }

    @Test
    fun twoPaddingBlocksPreserveTheLowLengthBoundary() {
        assertSnapshot((1uL shl 54) - 1uL, 0, 127, "2f41e87628ec73f24e9cae095e800f76b6e9812113209661793848f7ae4870f435eb60cbe0483b1df314249d99aaab42aa167c31613834b35962daa761a92e97")
    }

    @Test
    fun maximumLowCounterPreservesTheFullLength() {
        assertSnapshot(ULong.MAX_VALUE, 0, 13, "2cdaeae9dc0f19e1c04f56bc2a644e2634551e183f9e62608865632b3c1f93a14aa564487e7c185e3634aa3d5e5589e916aecd1b72afbd7e64d1cbe1be66f978")
    }

    @Test
    fun blockCounterCarryIsRetained() {
        assertSnapshot(ULong.MAX_VALUE, 1, 0, "282ed03d2f9e247e73dc25f1c4f4ec8a10fadba8ac4375b0eef32a8fb1d0a1f881d91f0929ecc06a0813dc3ac0f253db15d565b5769c76d2311a359d86b2cc17")
    }

    @Test
    fun blockCounterCarryAndBufferedBytesAreCombined() {
        assertSnapshot(ULong.MAX_VALUE, 2, 57, "ad122a9ad280a1b204a77806693406d049d186c6d89a1c66c0a35037fbd51a25668f9310895ab36115126883443d12d82c0daf12fe6ffc2f89575277c54a7338")
    }

    @Test
    fun copyPreservesTheHighCounterAndIndependentState() {
        val core = Sha512VarCore(H512_512.copyOf(), ULong.MAX_VALUE)
        core.updateBlocks(listOf(ByteArray(128)))
        val copy = core.copy()
        core.updateBlocks(listOf(ByteArray(128)))
        val out = ByteArray(64)
        copy.finalizeVariableCore(ByteArray(0), 0, out)
        assertContentEquals("282ed03d2f9e247e73dc25f1c4f4ec8a10fadba8ac4375b0eef32a8fb1d0a1f881d91f0929ecc06a0813dc3ac0f253db15d565b5769c76d2311a359d86b2cc17".hexToByteArray(), out)
    }

    @Test
    fun resetClearsBothCounterWords() {
        val core = Sha512VarCore(H512_512.copyOf(), ULong.MAX_VALUE)
        core.updateBlocks(listOf(ByteArray(128)))
        core.reset()
        val out = ByteArray(64)
        core.finalizeVariableCore(ByteArray(0), 0, out)
        assertContentEquals("cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e".hexToByteArray(), out)
    }
}
