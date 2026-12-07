@file:OptIn(ExperimentalStdlibApi::class)

package io.github.kotlinmania.sha2

import io.github.kotlinmania.digest.InvalidOutputSize
import io.github.kotlinmania.digest.coreapi.Buffer
import io.github.kotlinmania.digest.coreapi.VariableOutputCore
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class CoreFactoryParityTest {
    @Test
    fun sha256InvalidSizeIsReturnedWithoutThrowing() {
        assertNull(runCatching { Sha256VarCore.new(0) }.exceptionOrNull())
    }

    @Test
    fun sha512InvalidSizeIsReturnedWithoutThrowing() {
        assertNull(runCatching { Sha512VarCore.new(0) }.exceptionOrNull())
    }

    @Test
    fun sha256FactoryReturnsTypedInvalidOutputSizeFailures() {
        for (size in (0..129).toList() + listOf(-1, Int.MAX_VALUE)) {
            val result: Result<Sha256VarCore> = Sha256VarCore.new(size)
            assertEquals(size == 28 || size == 32, result.isSuccess)
            if (result.isFailure) assertIs<InvalidOutputSize>(result.exceptionOrNull())
        }
    }

    @Test
    fun sha512FactoryReturnsTypedInvalidOutputSizeFailures() {
        for (size in (0..129).toList() + listOf(-1, Int.MAX_VALUE)) {
            val result: Result<Sha512VarCore> = Sha512VarCore.new(size)
            assertEquals(size in listOf(28, 32, 48, 64), result.isSuccess)
            if (result.isFailure) assertIs<InvalidOutputSize>(result.exceptionOrNull())
        }
    }

    private fun assertAbc(core: VariableOutputCore, size: Int, expected: String) {
        val buffer = Buffer<VariableOutputCore>(core.blockSize)
        buffer.digestBlocks("abc".encodeToByteArray()) { core.updateBlocks(it) }
        val out = ByteArray(core.outputSize)
        core.finalizeVariableCore(buffer, out)
        assertContentEquals(expected.hexToByteArray(), out.copyOf(size))
    }

    @Test
    fun factoriesMatchAllSixAbcKnownAnswers() {
        assertAbc(Sha256VarCore.new(28).getOrThrow(), 28, "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7")
        assertAbc(Sha256VarCore.new(32).getOrThrow(), 32, "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")
        assertAbc(Sha512VarCore.new(28).getOrThrow(), 28, "4634270f707b6a54daae7530460842e20e37ed265ceee9a43e8924aa")
        assertAbc(Sha512VarCore.new(32).getOrThrow(), 32, "53048e2681941ef99b2e29b76b4c7dabe4c2d0c634fc6d46e0e2f13107e7af23")
        assertAbc(Sha512VarCore.new(48).getOrThrow(), 48, "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7")
        assertAbc(Sha512VarCore.new(64).getOrThrow(), 64, "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f")
    }

    @Test
    fun instanceFactoryAdaptersShareTheSameResultContract() {
        val core256: VariableOutputCore = Sha256VarCore.new(32).getOrThrow()
        val core512: VariableOutputCore = Sha512VarCore.new(64).getOrThrow()
        assertIs<InvalidOutputSize>(core256.new(0).exceptionOrNull())
        assertIs<InvalidOutputSize>(core512.new(0).exceptionOrNull())
        assertAbc(core256.new(28).getOrThrow(), 28, "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7")
        assertAbc(core512.new(48).getOrThrow(), 48, "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7")
    }

    @Test
    fun existingCreateHelpersPreserveTheirThrowingContract() {
        val error256 = assertFailsWith<IllegalArgumentException> { Sha256VarCore.create(0) }
        val error512 = assertFailsWith<IllegalArgumentException> { Sha512VarCore.create(0) }
        assertEquals("Invalid output size: 0", error256.message)
        assertEquals("Invalid output size: 0", error512.message)
    }

    @Test
    fun resetRestoresAlgorithmSpecificIvForAllSixOutputSizes() {
        val sha256Cases =
            listOf(
                28 to "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7",
                32 to "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            )
        for ((size, expected) in sha256Cases) {
            val core = Sha256VarCore.new(size).getOrThrow()
            core.updateBlocks(listOf(ByteArray(64) { 0x5A }))
            core.reset()
            assertAbc(core, size, expected)
            core.reset()
            assertAbc(core, size, expected)
        }

        val sha512Cases =
            listOf(
                28 to "4634270f707b6a54daae7530460842e20e37ed265ceee9a43e8924aa",
                32 to "53048e2681941ef99b2e29b76b4c7dabe4c2d0c634fc6d46e0e2f13107e7af23",
                48 to "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7",
                64 to "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f",
            )
        for ((size, expected) in sha512Cases) {
            val core = Sha512VarCore.new(size).getOrThrow()
            core.updateBlocks(listOf(ByteArray(128) { 0xA5.toByte() }))
            core.reset()
            assertAbc(core, size, expected)
            core.reset()
            assertAbc(core, size, expected)
        }
    }

    @Test
    fun copyPreservesOriginalInitialStateAcrossReset() {
        val core224 = Sha256VarCore.new(28).getOrThrow()
        core224.updateBlocks(listOf(ByteArray(64) { 0x11 }))
        val copied224 = core224.copy()
        copied224.reset()
        assertAbc(copied224, 28, "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7")

        val core384 = Sha512VarCore.new(48).getOrThrow()
        core384.updateBlocks(listOf(ByteArray(128) { 0x22 }))
        val copied384 = core384.copy()
        copied384.reset()
        assertAbc(copied384, 48, "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7")
    }
}
