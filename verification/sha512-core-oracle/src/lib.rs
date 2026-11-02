// Run cargo test --manifest-path verification/sha512-core-oracle/Cargo.toml --offline -- --nocapture
// Both core_api.rs and the SHA-2 dependency are unchanged upstream source.
#[path = "../../../tmp/sha2/src/consts.rs"]
mod consts;
mod sha256 { pub use ::sha2::compress256; }
mod sha512 { pub use ::sha2::compress512; }
mod review {
    include!("../../../tmp/sha2/src/core_api.rs");

    #[cfg(test)]
    mod tests {
        use super::*;

        fn snapshot(block_len: u128, extra_blocks: usize, tail_len: usize) -> String {
            let mut core = Sha512VarCore { state: consts::H512_512, block_len };
            let blocks = vec![Block::<Sha512VarCore>::default(); extra_blocks];
            core.update_blocks(&blocks);
            let mut buffer = Buffer::<Sha512VarCore>::default();
            let tail: Vec<u8> = (0..tail_len).map(|x| x as u8).collect();
            buffer.digest_blocks(&tail, |_| panic!("tail should not fill a block"));
            let mut out = Output::<Sha512VarCore>::default();
            core.finalize_variable_core(&mut buffer, &mut out);
            out.iter().map(|b| format!("{b:02x}")).collect()
        }

        #[test]
        fn padded_length_boundaries() {
            for (name, expected, blocks, extra, tail) in [
                ("empty", "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e", 0, 0, 0),
                ("high_bit", "4e15588b073f68f07592e9a51190a7e00e2efaaa365fb318f27e82e5c6df94a862d54b825cefcc3bd28977fcefc7fd8cac281f334977797ea395dbff21311a72", 1u128 << 54, 0, 0),
                ("below_high_bit", "2f41e87628ec73f24e9cae095e800f76b6e9812113209661793848f7ae4870f435eb60cbe0483b1df314249d99aaab42aa167c31613834b35962daa761a92e97", (1u128 << 54) - 1, 0, 127),
                ("max_low", "2cdaeae9dc0f19e1c04f56bc2a644e2634551e183f9e62608865632b3c1f93a14aa564487e7c185e3634aa3d5e5589e916aecd1b72afbd7e64d1cbe1be66f978", u64::MAX as u128, 0, 13),
                ("counter_carry", "282ed03d2f9e247e73dc25f1c4f4ec8a10fadba8ac4375b0eef32a8fb1d0a1f881d91f0929ecc06a0813dc3ac0f253db15d565b5769c76d2311a359d86b2cc17", u64::MAX as u128, 1, 0),
                ("carry_with_tail", "ad122a9ad280a1b204a77806693406d049d186c6d89a1c66c0a35037fbd51a25668f9310895ab36115126883443d12d82c0daf12fe6ffc2f89575277c54a7338", u64::MAX as u128, 2, 57),
            ] {
                assert_eq!(snapshot(blocks, extra, tail), expected, "{name}");
            }
        }

        #[test]
        fn clone_preserves_high_counter_and_independent_state() {
            let mut core = Sha512VarCore { state: consts::H512_512, block_len: u64::MAX as u128 };
            let block = Block::<Sha512VarCore>::default();
            core.update_blocks(core::slice::from_ref(&block));
            let mut copy = core.clone();
            core.update_blocks(core::slice::from_ref(&block));
            assert_eq!(copy.block_len, 1u128 << 64);
            assert_eq!(core.block_len, (1u128 << 64) + 1);
            let mut out = Output::<Sha512VarCore>::default();
            copy.finalize_variable_core(&mut Buffer::<Sha512VarCore>::default(), &mut out);
            let hex: String = out.iter().map(|b| format!("{b:02x}")).collect();
            assert_eq!(hex, "282ed03d2f9e247e73dc25f1c4f4ec8a10fadba8ac4375b0eef32a8fb1d0a1f881d91f0929ecc06a0813dc3ac0f253db15d565b5769c76d2311a359d86b2cc17");
        }

        #[test]
        fn factory_output_size_contracts() {
            for size in (0usize..=129).chain(core::iter::once(usize::MAX)) {
                let result256: Result<Sha256VarCore, InvalidOutputSize> = Sha256VarCore::new(size);
                let result512: Result<Sha512VarCore, InvalidOutputSize> = Sha512VarCore::new(size);
                assert_eq!(result256.is_ok(), [28, 32].contains(&size));
                assert_eq!(result512.is_ok(), [28, 32, 48, 64].contains(&size));
            }
        }

        #[test]
        fn factory_known_answers_for_abc() {
            for size in [28, 32] {
                let mut core = Sha256VarCore::new(size).unwrap();
                let mut buffer = Buffer::<Sha256VarCore>::default();
                buffer.digest_blocks(b"abc", |_| panic!("unexpected full block"));
                let mut out = Output::<Sha256VarCore>::default();
                core.finalize_variable_core(&mut buffer, &mut out);
                let hex: String = out[..size].iter().map(|b| format!("{b:02x}")).collect();
                let expected = match size {
                    28 => "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7",
                    32 => "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                    _ => unreachable!(),
                };
                assert_eq!(hex, expected);
            }
            for size in [28, 32, 48, 64] {
                let mut core = Sha512VarCore::new(size).unwrap();
                let mut buffer = Buffer::<Sha512VarCore>::default();
                buffer.digest_blocks(b"abc", |_| panic!("unexpected full block"));
                let mut out = Output::<Sha512VarCore>::default();
                core.finalize_variable_core(&mut buffer, &mut out);
                let hex: String = out[..size].iter().map(|b| format!("{b:02x}")).collect();
                let expected = match size {
                    28 => "4634270f707b6a54daae7530460842e20e37ed265ceee9a43e8924aa",
                    32 => "53048e2681941ef99b2e29b76b4c7dabe4c2d0c634fc6d46e0e2f13107e7af23",
                    48 => "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7",
                    64 => "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f",
                    _ => unreachable!(),
                };
                assert_eq!(hex, expected);
            }
        }
    }
}
