package foo.bar

import dev.lounres.kone.misc.benchmarks.declarative.*
import dev.lounres.kone.misc.benchmarks.declarative.internal.*
import kotlin.math.*


@KoneBenchmarkDeclaration
fun <Injection1, Benchmark> KoneBenchmarkDeclarationContext<Injection1, Benchmark>.myLovelyBenchmark(
    times: UInt,
): Benchmark {
    class KoneGeneratedBenchmarkDescriptionImplementation : KoneGeneratedBenchmarkDescription<Injection1> {
        var injection0: InjectedValue<UInt>? = null
        override fun afterBenchmark() {
            injection0 = null
        }
        override fun beforeBenchmark() {
            injection0 = InjectedValue(
                value = run {
                    times
                },
                disposal = null,
            )
        }
        override fun runBenchmark(injection: Injection1) {
            for (_ in 0u ..< injection0!!.value) {
                println(tanh(57.179))
                println(injection)
            }
            return Unit
        }
    }
    return this.assembleBenchmark(KoneGeneratedBenchmarkDescriptionImplementation())
}

@KoneBenchmarkExecutionDeclaration
fun <Configuration, Injection2, Result> KoneBenchmarkExecutionDeclarationContext<Configuration, Injection2, Result>.myLovelyBenchmarkExecution(
    configuration: Configuration,
    times: UInt,
): Result {
    class KoneGeneratedBenchmarkDescriptionImplementation : KoneGeneratedBenchmarkDescription<Injection2> {
        var injection0: InjectedValue<UInt>? = null
        override fun afterBenchmark() {
            injection0 = null
        }
        override fun beforeBenchmark() {
            injection0 = InjectedValue(
                value = run {
                    times
                },
                disposal = null,
            )
        }
        override fun runBenchmark(injection: Injection2) {
            for (_ in 0u ..< injection0!!.value) {
                println(tanh(57.179))
                println(injection)
            }
            return Unit
        }
    }
    return this.runBenchmark(configuration, KoneGeneratedBenchmarkDescriptionImplementation())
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