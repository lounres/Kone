/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.declarative

import dev.lounres.kone.misc.benchmarks.KoneBenchmarkExecutor
import dev.lounres.kone.misc.benchmarks.declarative.KoneBenchmarkExecutionDeclarationContext
import dev.lounres.kone.misc.benchmarks.declarative.KoneGeneratedBenchmarkDescription
import dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.KotlinxBenchmarkBenchmark
import dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.KotlinxBenchmarkConfiguration
import dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.KotlinxBenchmarkResult
import dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.kotlinxBenchmark
import kotlinx.benchmark.BenchmarkTimeUnit.SECONDS
import kotlinx.benchmark.IterationTime
import kotlinx.benchmark.Mode.AverageTime


private data object KotlinxBenchmarkBenchmarkExecutionDeclarationContext : KoneBenchmarkExecutionDeclarationContext<KotlinxBenchmarkConfiguration, KotlinxBenchmarkInjection, KotlinxBenchmarkResult> {
    override fun runBenchmark(configuration: KotlinxBenchmarkConfiguration, description: KoneGeneratedBenchmarkDescription<KotlinxBenchmarkInjection>) {
        KoneBenchmarkExecutor.kotlinxBenchmark.execute(
            configuration = configuration,
            benchmark = KotlinxBenchmarkBenchmark(
                KotlinxBenchmarkBenchmark.Suite(
                    name = "BenchmarkSuite",
                    factory = { description },
                    parametrize = { _, _ -> },
                    setup = { it.beforeBenchmark() },
                    teardown = { it.afterBenchmark() },
                    benchmarkName = "benchmark",
                    function = { runBenchmark(it) },
                    parameters = emptyList(),
                    defaultParameters = emptyMap(),
                    iterations = 0,
                    warmups = 0,
                    iterationTime = IterationTime(0, SECONDS),
                    outputTimeUnit = SECONDS,
                    mode = AverageTime
                )
            ),
        )
    }
}

public actual val KoneBenchmarkExecutionDeclarationContext.Companion.kotlinxBenchmark: KoneBenchmarkExecutionDeclarationContext<KotlinxBenchmarkConfiguration, KotlinxBenchmarkInjection, KotlinxBenchmarkResult>
    get() = KotlinxBenchmarkBenchmarkExecutionDeclarationContext