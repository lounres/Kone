/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.buildSrc


public val koneCompilerOptions: List<String> = listOf(
//    "-Xklib-duplicated-unique-name-strategy=allow-all-with-warning",
//    "-Xcontract-syntax-v2",
    "-Xexpect-actual-classes",
    "-Xconsistent-data-class-copy-visibility",
    "-Xcontext-sensitive-resolution",
    "-Xreturn-value-checker=full",
//    "-Xlocal-type-aliases", // Pre-release
    "-Xname-based-destructuring=complete",
    "-Xcollection-literals",
//    "-Xcompanion-blocks-and-extensions", // Pre-release
//    "-Xfull-value-classes",
    
    // TODO: Waiting for JDK 28
//    "-Xvalhalla-value-classes",
//    "-Xjvm-enable-preview",
    
    // Kone compiler plugins order
    "-Xcompiler-plugin-order=dev.lounres.kone.plugins.suppliedTypes>dev.lounres.kone.plugins.contextsKeys",
)

public val koneOptIns: List<String> = listOf(
    "kotlin.experimental.ExperimentalTypeInference",
    "kotlin.contracts.ExperimentalContracts",
    "kotlin.ExperimentalStdlibApi",
    "kotlin.ExperimentalSubclassOptIn",
    "kotlin.ExperimentalUnsignedTypes",
    "kotlin.ExperimentalValueClassesApi",
    "kotlin.uuid.ExperimentalUuidApi",
    "kotlin.concurrent.atomics.ExperimentalAtomicApi",
    "kotlinx.serialization.ExperimentalSerializationApi",
    "kotlinx.benchmark.internal.KotlinxBenchmarkRuntimeInternalApi",
    "org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI",
    "dev.lounres.kone.annotations.UnstableKoneAPI",
    "dev.lounres.kone.annotations.ExperimentalKoneAPI",
)