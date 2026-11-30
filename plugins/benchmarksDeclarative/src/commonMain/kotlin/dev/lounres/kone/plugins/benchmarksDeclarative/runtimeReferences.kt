/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative

import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name


const val koneMiscBenchmarksPackageFqNameString = "dev.lounres.kone.misc.benchmarks"
const val koneMiscBenchmarksDeclarativePackageFqNameString = "dev.lounres.kone.misc.benchmarks.declarative"
const val koneMiscBenchmarksDeclarativeInternalPackageFqNameString = "dev.lounres.kone.misc.benchmarks.declarative.internal"
// Public API
const val koneBenchmarkInjectionContextClassShortNameString = "KoneBenchmarkInjectionContext"
const val koneBenchmarkInjectableAnnotationShortNameString = "KoneBenchmarkInjectable"
const val injectionPropertyShortNameString = "injection"
const val setupValueFunctionShortNameString = "setupValue"
const val koneDisposableValueClassShortNameString = "KoneDisposableValue"
const val setupDisposableValueFunctionShortNameString = "setupDisposableValue"
const val koneBenchmarkDeclarationAnnotationShortNameString = "KoneBenchmarkDeclaration"
const val koneBenchmarkDeclarationContextClassShortNameString = "KoneBenchmarkDeclarationContext"
const val newBenchmarkPropertyShortNameString = "newBenchmark"
const val koneBenchmarkExecutionDeclarationAnnotationShortNameString = "KoneBenchmarkExecutionDeclaration"
const val koneBenchmarkExecutionDeclarationContextClassShortNameString = "KoneBenchmarkExecutionDeclarationContext"
const val benchmarkResultPropertyShortNameString = "benchmarkResult"
const val koneGeneratedBenchmarkDescriptionClassShortNameString = "KoneGeneratedBenchmarkDescription"
// Internal API
const val injectedValueClassShortNameString = "InjectedValue"

val koneMiscBenchmarksPackageFqName = FqName(koneMiscBenchmarksPackageFqNameString)
val koneMiscBenchmarksDeclarativePackageFqName = FqName(koneMiscBenchmarksDeclarativePackageFqNameString)
val koneMiscBenchmarksDeclarativeInternalPackageFqName = FqName(koneMiscBenchmarksDeclarativeInternalPackageFqNameString)
// Public API
val koneBenchmarkInjectionContextClassShortName = FqName(koneBenchmarkInjectionContextClassShortNameString)
val koneBenchmarkInjectableAnnotationShortName = FqName(koneBenchmarkInjectableAnnotationShortNameString)
val injectionPropertyShortName = Name.identifier(injectionPropertyShortNameString)
val setupValueFunctionShortName = Name.identifier(setupValueFunctionShortNameString)
val koneDisposableValueClassShortName = FqName(koneDisposableValueClassShortNameString)
val setupDisposableValueFunctionShortName = Name.identifier(setupDisposableValueFunctionShortNameString)
val koneBenchmarkDeclarationAnnotationShortName = FqName(koneBenchmarkDeclarationAnnotationShortNameString)
val koneBenchmarkDeclarationContextClassShortName = FqName(koneBenchmarkDeclarationContextClassShortNameString)
val newBenchmarkPropertyShortName = Name.identifier(newBenchmarkPropertyShortNameString)
val koneBenchmarkExecutionDeclarationAnnotationShortName = FqName(koneBenchmarkExecutionDeclarationAnnotationShortNameString)
val koneBenchmarkExecutionDeclarationContextClassShortName = FqName(koneBenchmarkExecutionDeclarationContextClassShortNameString)
val benchmarkResultPropertyShortName = Name.identifier(benchmarkResultPropertyShortNameString)
val koneGeneratedBenchmarkDescriptionClassShortName = FqName(koneGeneratedBenchmarkDescriptionClassShortNameString)
// Internal API
val injectedValueClassShortName = FqName(injectedValueClassShortNameString)

// Public API
val koneBenchmarkInjectionContextClassClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneBenchmarkInjectionContextClassShortName,
    isLocal = false,
)
val koneBenchmarkInjectableAnnotationClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneBenchmarkInjectableAnnotationShortName,
    isLocal = false,
)
val injectionPropertyCallableId = CallableId(
    packageName = koneMiscBenchmarksDeclarativePackageFqName,
    className = null,
    callableName = injectionPropertyShortName,
)
val setupValueFunctionCallableId = CallableId(
    packageName = koneMiscBenchmarksDeclarativePackageFqName,
    className = null,
    callableName = setupValueFunctionShortName,
)
val koneDisposableValueClassClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneDisposableValueClassShortName,
    isLocal = false,
)
val setupDisposableValueFunctionCallableId = CallableId(
    packageName = koneMiscBenchmarksDeclarativePackageFqName,
    className = null,
    callableName = setupDisposableValueFunctionShortName,
)
val koneBenchmarkDeclarationAnnotationClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneBenchmarkDeclarationAnnotationShortName,
    isLocal = false,
)
val koneBenchmarkDeclarationContextClassClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneBenchmarkDeclarationContextClassShortName,
    isLocal = false,
)
val newBenchmarkPropertyCallableId = CallableId(
    packageName = koneMiscBenchmarksDeclarativePackageFqName,
    className = null,
    callableName = newBenchmarkPropertyShortName,
)
val koneBenchmarkExecutionDeclarationAnnotationClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneBenchmarkExecutionDeclarationAnnotationShortName,
    isLocal = false,
)
val koneBenchmarkExecutionDeclarationContextClassClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneBenchmarkExecutionDeclarationContextClassShortName,
    isLocal = false,
)
val benchmarkResultPropertyCallableId = CallableId(
    packageName = koneMiscBenchmarksDeclarativePackageFqName,
    className = null,
    callableName = benchmarkResultPropertyShortName,
)
val koneGeneratedBenchmarkDescriptionClassClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativePackageFqName,
    relativeClassName = koneGeneratedBenchmarkDescriptionClassShortName,
    isLocal = false,
)
// Internal API
val injectedValueClassClassId = ClassId(
    packageFqName = koneMiscBenchmarksDeclarativeInternalPackageFqName,
    relativeClassName = injectedValueClassShortName,
    isLocal = false,
)