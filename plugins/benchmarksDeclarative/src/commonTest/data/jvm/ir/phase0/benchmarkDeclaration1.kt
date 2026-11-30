package foo.bar

import dev.lounres.kone.misc.benchmarks.declarative.*
import kotlin.math.*


@KoneBenchmarkDeclaration
fun <Injection, Benchmark> KoneBenchmarkDeclarationContext<Injection, Benchmark>.myLovelyBenchmark(
    times: UInt,
): Benchmark {
    for (_ in 0u ..< setupValue { times }) {
        println(tanh(57.179))
        println(injection)
    }
    return newBenchmark
}

@KoneBenchmarkExecutionDeclaration
fun <Configuration, Injection, Result> KoneBenchmarkExecutionDeclarationContext<Configuration, Injection, Result>.myLovelyBenchmarkExecution(
    configuration: Configuration,
    times: UInt,
): Result {
    for (_ in 0u ..< setupValue { times }) {
        println(tanh(57.179))
        println(injection)
    }
    return benchmarkResult
}

fun box(): String {
    val benchmarkDeclarationContext = object : KoneBenchmarkDeclarationContext<Nothing?, String> {
        override fun assembleBenchmark(description: KoneGeneratedBenchmarkDescription<Nothing?>): String = "TEST 1"
    }
    if (benchmarkDeclarationContext.myLovelyBenchmark(57u) != "TEST 1") return "INCORRECT"
    
    val benchmarkExecutionDeclarationContext = object : KoneBenchmarkExecutionDeclarationContext<Nothing?, Nothing?, String> {
        override fun runBenchmark(configuration: Nothing?, description: KoneGeneratedBenchmarkDescription<Nothing?>): String = "TEST 2"
    }
    if (benchmarkExecutionDeclarationContext.myLovelyBenchmarkExecution(null, 57u) != "TEST 2") return "INCORRECT"
    
    return "OK"
}