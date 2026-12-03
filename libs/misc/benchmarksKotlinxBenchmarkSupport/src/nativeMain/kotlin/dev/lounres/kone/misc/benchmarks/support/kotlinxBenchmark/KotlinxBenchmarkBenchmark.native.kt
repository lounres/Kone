/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.misc.benchmarks.support.kotlinxBenchmark

import kotlinx.benchmark.BenchmarkDescriptorWithBlackholeParameter
import kotlinx.benchmark.BenchmarkTimeUnit
import kotlinx.benchmark.Blackhole
import kotlinx.benchmark.IterationTime
import kotlinx.benchmark.Mode
import kotlinx.benchmark.SuiteDescriptor


public actual class KotlinxBenchmarkBenchmark(public val suite: Suite<*>) {
    public class Suite<B>(
        public val name: String,
        public val factory: () -> B,
        public val parametrize: (B, Map<String, String>) -> Unit,
        public val setup: (B) -> Unit,
        public val teardown: (B) -> Unit,
        
        public val benchmarkName: String,
        public val function: B.(Blackhole) -> Any?,
        
        public val parameters: List<String>,
        public val defaultParameters: Map<String, List<String>>,
        
        public val iterations: Int = 5,
        public val warmups: Int = 5,
        
        public val iterationTime: IterationTime = IterationTime(10, BenchmarkTimeUnit.SECONDS),
        public val outputTimeUnit: BenchmarkTimeUnit = BenchmarkTimeUnit.SECONDS,
        public val mode: Mode = Mode.Throughput,
    )
}

internal fun <B> KotlinxBenchmarkBenchmark.Suite<B>.toKotlinxBenchmarkSuiteDescriptor(): SuiteDescriptor<B> =
    SuiteDescriptor(
        name = name,
        factory = factory,
        parametrize = parametrize,
        setup = setup,
        teardown = teardown,
        parameters = parameters,
        defaultParameters = defaultParameters,
        iterations = iterations,
        warmups = warmups,
        iterationTime = iterationTime,
        outputTimeUnit = outputTimeUnit,
        mode = mode,
    ).apply {
        add(
            BenchmarkDescriptorWithBlackholeParameter(
                name = benchmarkName,
                suite = this,
                blackhole = Blackhole(),
                function = function,
            )
        )
    }