// port-lint: source core_api.rs
package io.github.kotlinmania.sha2.coreapi

import io.github.kotlinmania.digest.InvalidOutputSize
import io.github.kotlinmania.digest.Output
import io.github.kotlinmania.digest.blockbuffer.Eager
import io.github.kotlinmania.digest.coreapi.AlgorithmName
import io.github.kotlinmania.digest.coreapi.Block
import io.github.kotlinmania.digest.coreapi.BlockSizeUser
import io.github.kotlinmania.digest.coreapi.Buffer
import io.github.kotlinmania.digest.coreapi.BufferKindUser
import io.github.kotlinmania.digest.coreapi.OutputSizeUser
import io.github.kotlinmania.digest.coreapi.TruncSide
import io.github.kotlinmania.digest.coreapi.UpdateCore
import io.github.kotlinmania.digest.coreapi.VariableOutputCore
import io.github.kotlinmania.digest.digest.HashMarker
import io.github.kotlinmania.digest.typenum.U128
import io.github.kotlinmania.digest.typenum.U32
import io.github.kotlinmania.digest.typenum.U64
import io.github.kotlinmania.digest.typenum.Unsigned
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.fmt.Formatter
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.copyFromSlice
import io.github.kotlinmania.sha2.consts.H256_224
import io.github.kotlinmania.sha2.consts.H256_256
import io.github.kotlinmania.sha2.consts.H512_224
import io.github.kotlinmania.sha2.consts.H512_256
import io.github.kotlinmania.sha2.consts.H512_384
import io.github.kotlinmania.sha2.consts.H512_512
import io.github.kotlinmania.sha2.consts.State256
import io.github.kotlinmania.sha2.consts.State512
import io.github.kotlinmania.sha2.sha256.compress256
import io.github.kotlinmania.sha2.sha512.compress512

/**
 * Core block-level SHA-256 hasher with variable output size.
 *
 * Supports initialization only for 28 and 32 byte output sizes,
 * i.e. 224 and 256 bits respectively.
 */
public open class Sha256VarCore(
    public var state: State256,
    public var blockLen: ULong,
) : HashMarker,
    BlockSizeUser,
    BufferKindUser,
    UpdateCore,
    OutputSizeUser,
    VariableOutputCore,
    AlgorithmName {
    public open fun clone(): Sha256VarCore = Sha256VarCore(state, blockLen)

    public open fun updateBlocks(blocks: List<Block<Sha256VarCore>>) {
        this.blockLen += blocks.size.toULong()
        compress256(this.state, blocks)
    }

    public open fun finalizeVariableCore(buffer: Buffer<Sha256VarCore>, out: Output<Sha256VarCore>) {
        val bs = Sha256VarCore.BlockSize.U64
        val bitLen = 8uL * (buffer.getPos().toULong() + bs * this.blockLen)
        buffer.len64PaddingBe(bitLen, { b -> compress256(this.state, b) })
        for ((chunk, v) in (out.chunksExactMut(4).zip(this.state.iter()))) {
            chunk.copyFromSlice(v.toBeBytes())
        }
    }

    public open fun fmt(f: Formatter): Result<Unit, Error> =
        run {
            f.writeStr("Sha256VarCore { ... }")
            Result.Ok<Unit, Error>(Unit)
        }

    public companion object {
        public val TRUNC_SIDE: TruncSide = TruncSide.Left

        public fun new(outputSize: Int): Result<Sha256VarCore, InvalidOutputSize> {
            val state =
                when (outputSize) {
                    28 -> H256_224
                    32 -> H256_256
                    else -> {
                        return Result.Err<Sha256VarCore, InvalidOutputSize>(InvalidOutputSize)
                    }
                }
            val blockLen = 0
            return Result.Ok<Sha256VarCore, InvalidOutputSize>(Sha256VarCore(state = state, blockLen = blockLen.toULong()))
        }

        public fun writeAlgName(f: Formatter): Result<Unit, Error> =
            run {
                f.writeStr("Sha256")
                Result.Ok<Unit, Error>(Unit)
            }
    }
}

/**
 * Core block-level SHA-512 hasher with variable output size.
 *
 * Supports initialization only for 28, 32, 48, and 64 byte output sizes,
 * i.e. 224, 256, 384, and 512 bits respectively.
 */
public open class Sha512VarCore(
    public var state: State512,
    public var blockLen: U128,
) : HashMarker,
    BlockSizeUser,
    BufferKindUser,
    UpdateCore,
    OutputSizeUser,
    VariableOutputCore,
    AlgorithmName {
    public open fun clone(): Sha512VarCore = Sha512VarCore(state, blockLen)

    public open fun updateBlocks(blocks: List<Block<Sha512VarCore>>) {
        this.blockLen += U128.fromInt(blocks.size)
        compress512(this.state, blocks)
    }

    public open fun finalizeVariableCore(buffer: Buffer<Sha512VarCore>, out: Output<Sha512VarCore>) {
        val bs = U128.fromLong(Sha512VarCore.BlockSize.U64.toLong())
        val bitLen = U128(0x0uL, 0x8uL) * (U128.fromLong(buffer.getPos().toLong()) + bs * this.blockLen)
        buffer.len128PaddingBe(bitLen, { b -> compress512(this.state, b) })
        for ((chunk, v) in (out.chunksExactMut(8).zip(this.state.iter()))) {
            chunk.copyFromSlice(v.toBeBytes())
        }
    }

    public open fun fmt(f: Formatter): Result<Unit, Error> =
        run {
            f.writeStr("Sha512VarCore { ... }")
            Result.Ok<Unit, Error>(Unit)
        }

    public companion object {
        public val TRUNC_SIDE: TruncSide = TruncSide.Left

        public fun new(outputSize: Int): Result<Sha512VarCore, InvalidOutputSize> {
            val state =
                when (outputSize) {
                    28 -> H512_224
                    32 -> H512_256
                    48 -> H512_384
                    64 -> H512_512
                    else -> {
                        return Result.Err<Sha512VarCore, InvalidOutputSize>(InvalidOutputSize)
                    }
                }
            val blockLen = 0
            return Result.Ok<Sha512VarCore, InvalidOutputSize>(Sha512VarCore(state = state, blockLen = blockLen))
        }

        public fun writeAlgName(f: Formatter): Result<Unit, Error> =
            run {
                f.writeStr("Sha512")
                Result.Ok<Unit, Error>(Unit)
            }
    }
}
