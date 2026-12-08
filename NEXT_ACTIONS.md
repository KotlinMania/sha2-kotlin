# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 14/15 (93.3%)
- **Function parity:** 46/70 matched (target 72) — 65.7%
- **Class/type parity:** 7/10 matched (target 17) — 70.0%
- **Combined symbol parity:** 53/80 matched (target 89) — 66.2%
- **Average inline-code cosine:** 0.23 (function body across 14 matched files)
- **Average documentation cosine:** 0.57 (doc text across 14 matched files)
- **Cheat-zeroed Files:** 0
- **Critical Issues:** 13 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 1 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. sha512.x86

- **Target:** `sha512.X86`
- **Similarity:** 0.02
- **Dependents:** 0
- **Priority Score:** 151609.8
- **Functions:** 1/13 matched (target 1)
- **Missing functions:** `sha512_compress_x86_64_avx2`, `sha512_compress_x86_64_avx`, `load_data_avx`, `load_data_avx2`, `rounds_0_63_avx`, `rounds_0_63_avx2`, `rounds_64_79`, `process_second_block`, `sha_round`, `accumulate_state`, `cast_ms`, `cast_rs`
- **Types:** 0/3 matched (target 1)
- **Missing types:** `State`, `MsgSchedule`, `RoundStates`

### 2. sha256.aarch64

- **Target:** `sha256.Aarch64`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 50609.5
- **Functions:** 1/6 matched (target 1)
- **Missing functions:** `sha256_compress`, `vsha256hq_u32`, `vsha256h2q_u32`, `vsha256su0q_u32`, `vsha256su1q_u32`
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 3. sha512.aarch64

- **Target:** `sha512.Aarch64`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 50609.5
- **Functions:** 1/6 matched (target 1)
- **Missing functions:** `sha512_compress`, `vsha512hq_u64`, `vsha512h2q_u64`, `vsha512su0q_u64`, `vsha512su1q_u64`
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 4. sha256.x86

- **Target:** `sha256.X86`
- **Similarity:** 0.09
- **Dependents:** 0
- **Priority Score:** 20309.1
- **Functions:** 1/3 matched (target 1)
- **Missing functions:** `schedule`, `digest_blocks`
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 5. core_api

- **Target:** `sha2.CoreApi`
- **Similarity:** 0.16
- **Dependents:** 0
- **Priority Score:** 1508.4
- **Functions:** 10/10 matched (target 26)
- **Missing functions:** _none_
- **Types:** 5/5 matched
- **Missing types:** _none_

### 6. sha256.soft

- **Target:** `sha256.Soft`
- **Similarity:** 0.46
- **Dependents:** 0
- **Priority Score:** 1405.4
- **Functions:** 14/14 matched (target 19)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 7. sha512.soft

- **Target:** `sha512.Soft`
- **Similarity:** 0.32
- **Dependents:** 0
- **Priority Score:** 806.8
- **Functions:** 8/8 matched (target 13)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 8. sha512.soft_compact

- **Target:** `sha512.SoftCompact`
- **Similarity:** 0.36
- **Dependents:** 0
- **Priority Score:** 306.4
- **Functions:** 3/3 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 9. sha256.soft_compact

- **Target:** `sha256.SoftCompact`
- **Similarity:** 0.37
- **Dependents:** 0
- **Priority Score:** 306.3
- **Functions:** 3/3 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 10. consts

- **Target:** `sha2.Consts`
- **Similarity:** 1.00
- **Dependents:** 0
- **Priority Score:** 200.0
- **Functions:** 0/0 matched
- **Missing functions:** _none_
- **Types:** 2/2 matched
- **Missing types:** _none_

### 11. sha512.loongarch64_asm

- **Target:** `sha512.Loongarch64Asm`
- **Similarity:** 0.00
- **Dependents:** 0
- **Priority Score:** 110.0
- **Functions:** 1/1 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 12. sha256.loongarch64_asm

- **Target:** `sha256.Loongarch64Asm`
- **Similarity:** 0.00
- **Dependents:** 0
- **Priority Score:** 110.0
- **Functions:** 1/1 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 13. sha256

- **Target:** `sha256.Sha256`
- **Similarity:** 0.14
- **Dependents:** 0
- **Priority Score:** 108.6
- **Functions:** 1/1 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

### 14. sha512

- **Target:** `sha512.Sha512`
- **Similarity:** 0.14
- **Dependents:** 0
- **Priority Score:** 108.6
- **Functions:** 1/1 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

