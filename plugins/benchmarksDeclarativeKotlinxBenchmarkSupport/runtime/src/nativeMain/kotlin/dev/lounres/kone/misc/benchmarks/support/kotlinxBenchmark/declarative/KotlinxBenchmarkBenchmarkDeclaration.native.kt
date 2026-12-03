/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.declarative

import dev.lounres.kone.misc.benchmarks.declarative.KoneBenchmarkDeclarationContext
import dev.lounres.kone.misc.benchmarks.declarative.KoneGeneratedBenchmarkDescription
import dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark.KotlinxBenchmarkBenchmark
import kotlinx.benchmark.IterationTime


private data object KotlinxBenchmarkBenchmarkDeclarationContext : KoneBenchmarkDeclarationContext<KotlinxBenchmarkInjection, KotlinxBenchmarkBenchmark> {
    override fun assembleBenchmark(description: KoneGeneratedBenchmarkDescription<KotlinxBenchmarkInjection>): KotlinxBenchmarkBenchmark =
        KotlinxBenchmarkBenchmark(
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
        )
}

public actual val KoneBenchmarkDeclarationContext.Companion.kotlinxBenchmark: KoneBenchmarkDeclarationContext<KotlinxBenchmarkInjection, KotlinxBenchmarkBenchmark>
    get() = KotlinxBenchmarkBenchmarkDeclarationContext