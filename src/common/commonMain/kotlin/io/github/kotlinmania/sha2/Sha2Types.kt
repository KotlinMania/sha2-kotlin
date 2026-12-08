package io.github.kotlinmania.sha2

import io.github.kotlinmania.digest.coreapi.CoreWrapper
import io.github.kotlinmania.digest.coreapi.CtVariableCoreWrapper
import io.github.kotlinmania.sha2.coreapi.Sha256VarCore
import io.github.kotlinmania.sha2.coreapi.Sha512VarCore

/**
 * SHA-224 hasher.
 */
public typealias Sha224 = CoreWrapper<CtVariableCoreWrapper<Sha256VarCore, OidSha224>>

/**
 * SHA-256 hasher.
 */
public typealias Sha256 = CoreWrapper<CtVariableCoreWrapper<Sha256VarCore, OidSha256>>

/**
 * SHA-512/224 hasher.
 */
public typealias Sha512224 = CoreWrapper<CtVariableCoreWrapper<Sha512VarCore, OidSha512224>>

/**
 * SHA-512/256 hasher.
 */
public typealias Sha512256 = CoreWrapper<CtVariableCoreWrapper<Sha512VarCore, OidSha512256>>

/**
 * SHA-384 hasher.
 */
public typealias Sha384 = CoreWrapper<CtVariableCoreWrapper<Sha512VarCore, OidSha384>>

/**
 * SHA-512 hasher.
 */
public typealias Sha512 = CoreWrapper<CtVariableCoreWrapper<Sha512VarCore, OidSha512>>
