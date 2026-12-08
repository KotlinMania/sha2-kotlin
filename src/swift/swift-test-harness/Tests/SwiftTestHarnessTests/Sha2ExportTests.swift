import KotlinStdlib
import Sha2
import Testing

private func toKotlinBytes(_ string: String) -> ExportedKotlinPackages.kotlin.ByteArray {
    let utf8 = Array(string.utf8)
    let array = ExportedKotlinPackages.kotlin.ByteArray(size: Int32(utf8.count))
    for (index, byte) in utf8.enumerated() {
        array[Int32(index)] = Int8(bitPattern: byte)
    }
    return array
}

private func toHex(_ bytes: ExportedKotlinPackages.kotlin.ByteArray) -> String {
    let hexDigits = Array("0123456789abcdef".utf8)
    var out: [UInt8] = []
    out.reserveCapacity(Int(bytes.size) * 2)
    for index in 0..<bytes.size {
        let value = UInt8(bitPattern: bytes[index])
        out.append(hexDigits[Int(value >> 4)])
        out.append(hexDigits[Int(value & 0x0F)])
    }
    return String(decoding: out, as: UTF8.self)
}

@Suite("Sha2 Swift Export Tests")
struct Sha2ExportTests {
    @Test("One-shot NIST abc vectors match for all six SHA-2 hashers")
    func oneShotNistAbcVectors() {
        let abc = toKotlinBytes("abc")

        #expect(
            toHex(Sha224.Companion.shared.digest(data: abc))
                == "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7"
        )
        #expect(
            toHex(Sha256.Companion.shared.digest(data: abc))
                == "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        )
        #expect(
            toHex(Sha384.Companion.shared.digest(data: abc))
                == "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7"
        )
        #expect(
            toHex(Sha512.Companion.shared.digest(data: abc))
                == "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f"
        )
        #expect(
            toHex(Sha512b224.Companion.shared.digest(data: abc))
                == "4634270f707b6a54daae7530460842e20e37ed265ceee9a43e8924aa"
        )
        #expect(
            toHex(Sha512b256.Companion.shared.digest(data: abc))
                == "53048e2681941ef99b2e29b76b4c7dabe4c2d0c634fc6d46e0e2f13107e7af23"
        )
    }

    @Test("Streaming update, finalizeReset, and newWithPrefix work across SHA-256 and SHA-512")
    func streamingAndResetSemantics() {
        let sha256 = Sha256.Companion.shared.new()
        #expect(sha256.blockSize == 64)
        #expect(sha256.outputSize == 32)
        sha256.update(data: toKotlinBytes("a"))
        sha256.update(data: toKotlinBytes("bc"))
        let first = toHex(sha256.finalizeReset())
        #expect(first == "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")

        let emptyDigest = toHex(sha256.finalizeReset())
        #expect(emptyDigest == "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855")

        let prefixed = Sha512.Companion.shared.newWithPrefix(data: toKotlinBytes("ab"))
        #expect(prefixed.blockSize == 128)
        #expect(prefixed.outputSize == 64)
        prefixed.update(data: toKotlinBytes("c"))
        #expect(
            toHex(prefixed.finalizeReset())
                == "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f"
        )
    }

    @Test("Variable output cores preserve their algorithm IV across reset")
    func varCoreResetPreservesIv() {
        let core224 = Sha256VarCore.Companion.shared.create(outputSize: 28)
        let block = ExportedKotlinPackages.kotlin.ByteArray(size: 64)
        core224.updateBlocks(blocks: [block])
        core224.reset()

        let out = ExportedKotlinPackages.kotlin.ByteArray(size: 32)
        core224.finalizeVariableCore(buffer: toKotlinBytes("abc"), bufferPos: 3, output: out)
        let prefix = String(toHex(out).prefix(56))
        #expect(prefix == "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7")
    }
}
