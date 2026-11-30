/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.ir

import dev.lounres.kone.plugins.benchmarksDeclarative.benchmarkResultPropertyCallableId
import dev.lounres.kone.plugins.benchmarksDeclarative.injectedValueClassClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.injectionPropertyCallableId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneBenchmarkDeclarationAnnotationClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneBenchmarkDeclarationContextClassClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneBenchmarkExecutionDeclarationAnnotationClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneBenchmarkExecutionDeclarationContextClassClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneBenchmarkInjectableAnnotationClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneBenchmarkInjectionContextClassClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneDisposableValueClassClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.koneGeneratedBenchmarkDescriptionClassClassId
import dev.lounres.kone.plugins.benchmarksDeclarative.newBenchmarkPropertyCallableId
import dev.lounres.kone.plugins.benchmarksDeclarative.setupDisposableValueFunctionCallableId
import dev.lounres.kone.plugins.benchmarksDeclarative.setupValueFunctionCallableId
import org.jetbrains.kotlin.backend.common.extensions.DeclarationFinder
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.declarations.IrDeclarationWithName
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.symbols.IrClassSymbol
import org.jetbrains.kotlin.ir.symbols.IrClassifierSymbol
import org.jetbrains.kotlin.ir.symbols.IrConstructorSymbol
import org.jetbrains.kotlin.ir.symbols.IrPropertySymbol
import org.jetbrains.kotlin.ir.symbols.IrScriptSymbol
import org.jetbrains.kotlin.ir.symbols.IrSimpleFunctionSymbol
import org.jetbrains.kotlin.ir.symbols.IrTypeParameterSymbol
import org.jetbrains.kotlin.ir.types.IrSimpleType
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.IrTypeProjection
import org.jetbrains.kotlin.ir.types.createType
import org.jetbrains.kotlin.ir.types.defaultType
import org.jetbrains.kotlin.ir.types.impl.IrStarProjectionImpl
import org.jetbrains.kotlin.ir.types.starProjectedType
import org.jetbrains.kotlin.ir.util.classIdOrFail
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.fqNameWhenAvailable
import org.jetbrains.kotlin.ir.util.hasAnnotation
import org.jetbrains.kotlin.ir.util.isVararg
import org.jetbrains.kotlin.ir.util.primaryConstructor
import org.jetbrains.kotlin.ir.util.substitute
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name


class BenchmarksDeclarativeIrPluginException(message: String? = null, reason: Throwable? = null) : RuntimeException(message, reason)
fun benchmarksDeclarativeIrPluginException(message: String? = null, reason: Throwable? = null): Nothing = throw BenchmarksDeclarativeIrPluginException(message, reason)

fun couldNotFindClass(classId: ClassId): Nothing = error("Could not find class '${classId.asFqNameString()}'")
fun couldNotFindCorrespondingCallable(callableId: CallableId): Nothing = error("Could not find corresponding callable '${callableId.asSingleFqName()}'.")
fun couldNotFindCorrespondingConstructorInClass(classId: ClassId): Nothing = error("Could not find corresponding constructor in class '${classId.asFqNameString()}'.")
fun couldNotFindCorrespondingFunctionInClass(classId: ClassId, functionName: Name): Nothing = error("Could not find corresponding function '$functionName' in class '${classId.asFqNameString()}'.")
fun couldNotFindCorrespondingPropertyInClass(classId: ClassId, functionName: Name): Nothing = error("Could not find corresponding property '$functionName' in class '${classId.asFqNameString()}'.")

fun DeclarationFinder.referenceClassOrFail(classId: ClassId): IrClassSymbol =
    findClass(classId) ?: couldNotFindClass(classId)
inline fun DeclarationFinder.referenceFunctionThatOrFail(callableId: CallableId, predicate: (IrSimpleFunctionSymbol) -> Boolean = { true }): IrSimpleFunctionSymbol =
    findFunctions(callableId).singleOrNull(predicate) ?: couldNotFindCorrespondingCallable(callableId)
inline fun DeclarationFinder.referencePropertyThatOrFail(callableId: CallableId, predicate: (IrPropertySymbol) -> Boolean = { true }): IrPropertySymbol =
    findProperties(callableId).singleOrNull(predicate) ?: couldNotFindCorrespondingCallable(callableId)
inline fun IrClassSymbol.referenceConstructorThatOrFail(predicate: (IrConstructorSymbol) -> Boolean = { true }): IrConstructorSymbol =
    owner.declarations.asSequence().filterIsInstance<IrConstructor>().map { it.symbol }.singleOrNull(predicate) ?: couldNotFindCorrespondingConstructorInClass(owner.classIdOrFail)
inline fun IrClassSymbol.referenceFunctionThatOrFail(name: Name, predicate: (IrSimpleFunctionSymbol) -> Boolean = { true }): IrSimpleFunctionSymbol =
    owner.declarations.asSequence().filterIsInstance<IrSimpleFunction>().map { it.symbol }.singleOrNull { it.owner.name == name && predicate(it) } ?: couldNotFindCorrespondingFunctionInClass(owner.classIdOrFail, name)
inline fun IrClassSymbol.referenceFunctionThatOrFail(name: String, predicate: (IrSimpleFunctionSymbol) -> Boolean = { true }): IrSimpleFunctionSymbol =
    referenceFunctionThatOrFail(Name.identifier(name), predicate)
inline fun IrClassSymbol.referencePropertyThatOrFail(name: Name, predicate: (IrPropertySymbol) -> Boolean = { true }): IrPropertySymbol =
    owner.declarations.asSequence().filterIsInstance<IrProperty>().map { it.symbol }.singleOrNull { it.owner.name == name && predicate(it) } ?: couldNotFindCorrespondingPropertyInClass(owner.classIdOrFail, name)
inline fun IrClassSymbol.referencePropertyThatOrFail(name: String, predicate: (IrPropertySymbol) -> Boolean = { true }): IrPropertySymbol =
    referencePropertyThatOrFail(Name.identifier(name), predicate)

val IrDeclarationWithName.fqName: FqName get() = fqNameWhenAvailable ?: error("Expected declaration with available FQ name")

val IrSimpleFunction.isBenchmarkDeclaration: Boolean get() = hasAnnotation(koneBenchmarkDeclarationAnnotationClassId)
val IrSimpleFunctionSymbol.isBenchmarkDeclaration: Boolean get() = owner.hasAnnotation(koneBenchmarkDeclarationAnnotationClassId)
val IrSimpleFunction.isBenchmarkExecutionDeclaration: Boolean get() = hasAnnotation(koneBenchmarkExecutionDeclarationAnnotationClassId)
val IrSimpleFunctionSymbol.isBenchmarkExecutionDeclaration: Boolean get() = owner.hasAnnotation(koneBenchmarkExecutionDeclarationAnnotationClassId)
val IrSimpleFunction.isBenchmarkInjectable: Boolean get() = hasAnnotation(koneBenchmarkInjectableAnnotationClassId)
val IrSimpleFunctionSymbol.isBenchmarkInjectable: Boolean get() = owner.hasAnnotation(koneBenchmarkInjectableAnnotationClassId)
val IrProperty.isBenchmarkInjectable: Boolean get() = hasAnnotation(koneBenchmarkInjectableAnnotationClassId)
val IrPropertySymbol.isBenchmarkInjectable: Boolean get() = owner.hasAnnotation(koneBenchmarkInjectableAnnotationClassId)

class IrRuntimeReferences(private val pluginContext: IrPluginContext) {
    private val finder by lazy { pluginContext.finderForBuiltins() }
    
    // Kotlin
    val runIrSimpleFunctionSymbol = finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin"), callableName = Name.identifier("run"))) {
        it.owner.parameters.size == 1
    }
    val stringToByteFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toByte"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToShortFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toShort"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToIntFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toInt"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToLongFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toLong"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToUByteFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toUByte"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToUShortFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toUShort"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToUIntFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toUInt"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToULongFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toULong"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToFloatFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toFloat"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToDoubleFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toDouble"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val stringToBooleanStrictFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("toBooleanStrict"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.stringType}
        }
    }
    val charSequenceSingleFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(packageName = FqName("kotlin.text"), className = null, callableName = Name.identifier("single"))) {
            it.owner.parameters.let { it.size == 1 && it[0].kind == ExtensionReceiver && it[0].type == pluginContext.irBuiltIns.charSequenceClass.defaultType}
        }
    }
    val emptyArrayFunctionIrSimpleFunctionSymbol by lazy { finder.referenceFunctionThatOrFail(CallableId(FqName("kotlin"), Name.identifier("emptyArray"))) }
    val listIrClassSymbol = finder.referenceClassOrFail(ClassId(packageFqName = FqName("kotlin.collections"), topLevelName = Name.identifier("List")))
    val listOfIrSimpleFunction = finder.referenceFunctionThatOrFail(CallableId(FqName("kotlin.collections"), Name.identifier("listOf"))) { symbol ->
        val parameters = symbol.owner.parameters
        parameters.size == 1 && parameters[0].isVararg
    }
    val mapIrClassSymbol by lazy { finder.referenceClassOrFail(ClassId(packageFqName = FqName("kotlin.collections"), topLevelName = Name.identifier("Map"))) }
    val mapGetIrSimpleFunction by lazy { mapIrClassSymbol.referenceFunctionThatOrFail(Name.identifier("get")) }
    val mapOfIrSimpleFunction = finder.referenceFunctionThatOrFail(CallableId(FqName("kotlin.collections"), Name.identifier("mapOf"))) { symbol ->
        val parameters = symbol.owner.parameters
        parameters.size == 1 && parameters[0].isVararg
    }
    val pairIrClassSymbol = finder.referenceClassOrFail(ClassId(packageFqName = FqName("kotlin"), topLevelName = Name.identifier("Pair")))
    val pairIrConstructorSymbol = pairIrClassSymbol.constructors.single()
    val printlnFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(CallableId(FqName("kotlin.io"), Name.identifier("println"))) {
            it.owner.parameters.let { it.size == 1 && it[0].type == pluginContext.irBuiltIns.anyNType }
        }
    }
    
    // Library
    val koneBenchmarkInjectionContextClassIrClassSymbol by lazy {
        finder.referenceClassOrFail(koneBenchmarkInjectionContextClassClassId)
    }
    val injectionPropertyWithReceiverIrPropertySymbol by lazy {
        finder.referencePropertyThatOrFail(injectionPropertyCallableId) {
            val getter = it.owner.getter ?: return@referencePropertyThatOrFail false
            val typeParameters = getter.typeParameters
            val parameters = getter.parameters
            if (typeParameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters[0].kind != ExtensionReceiver) return@referencePropertyThatOrFail false
            if (
                parameters[0].type != koneBenchmarkInjectionContextClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        typeParameters[0].defaultType,
                    ),
                )
            ) return@referencePropertyThatOrFail false
            true
        }
    }
    val injectionPropertyWithContextParameterIrPropertySymbol by lazy {
        finder.referencePropertyThatOrFail(injectionPropertyCallableId) {
            val getter = it.owner.getter ?: return@referencePropertyThatOrFail false
            val typeParameters = getter.typeParameters
            val parameters = getter.parameters
            if (typeParameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters[0].kind != Context) return@referencePropertyThatOrFail false
            if (
                parameters[0].type != koneBenchmarkInjectionContextClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        typeParameters[0].defaultType,
                    ),
                )
            ) return@referencePropertyThatOrFail false
            true
        }
    }
    val injectionPropertiesIrPropertySymbols by lazy {
        listOf(
            injectionPropertyWithReceiverIrPropertySymbol,
            injectionPropertyWithContextParameterIrPropertySymbol,
        )
    }
    val injectionPropertiesGettersIrSimpleFunctionSymbols by lazy {
        injectionPropertiesIrPropertySymbols.map { it.owner.getter!!.symbol }
    }
    val setupValueFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(setupValueFunctionCallableId)
    }
    val koneDisposableValueClassIrClassSymbol by lazy {
        finder.referenceClassOrFail(koneDisposableValueClassClassId)
    }
    val koneDisposableValueValuePropertyIrPropertySymbol by lazy {
        koneDisposableValueClassIrClassSymbol.referencePropertyThatOrFail("value")
    }
    val koneDisposableValueValuePropertyGetterIrSimpleFunctionSymbol by lazy {
        koneDisposableValueValuePropertyIrPropertySymbol.owner.getter!!.symbol
    }
    val koneDisposableValueDisposeFunctionIrSimpleFunctionSymbol by lazy {
        koneDisposableValueClassIrClassSymbol.referenceFunctionThatOrFail("dispose")
    }
    val setupDisposableValueFunctionIrSimpleFunctionSymbol by lazy {
        finder.referenceFunctionThatOrFail(setupDisposableValueFunctionCallableId)
    }
    val koneBenchmarkDeclarationContextClassIrClassSymbol by lazy {
        finder.referenceClassOrFail(koneBenchmarkDeclarationContextClassClassId)
    }
    val koneBenchmarkDeclarationContextAssembleBenchmarkFunctionIrSimpleFunctionSymbol by lazy {
        koneBenchmarkDeclarationContextClassIrClassSymbol.referenceFunctionThatOrFail(Name.identifier("assembleBenchmark"))
    }
    val newBenchmarkPropertyWithReceiverIrPropertySymbol by lazy {
        finder.referencePropertyThatOrFail(newBenchmarkPropertyCallableId) {
            val getter = it.owner.getter ?: return@referencePropertyThatOrFail false
            val typeParameters = getter.typeParameters
            val parameters = getter.parameters
            if (typeParameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters[0].kind != ExtensionReceiver) return@referencePropertyThatOrFail false
            if (
                parameters[0].type != koneBenchmarkDeclarationContextClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        IrStarProjectionImpl,
                        typeParameters[0].defaultType,
                    ),
                )
            ) return@referencePropertyThatOrFail false
            true
        }
    }
    val newBenchmarkPropertyWithContextParameterIrPropertySymbol by lazy {
        finder.referencePropertyThatOrFail(newBenchmarkPropertyCallableId) {
            val getter = it.owner.getter ?: return@referencePropertyThatOrFail false
            val typeParameters = getter.typeParameters
            val parameters = getter.parameters
            if (typeParameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters[0].kind != Context) return@referencePropertyThatOrFail false
            if (
                parameters[0].type != koneBenchmarkDeclarationContextClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        IrStarProjectionImpl,
                        typeParameters[0].defaultType,
                    ),
                )
            ) return@referencePropertyThatOrFail false
            true
        }
    }
    val newBenchmarkPropertiesIrPropertySymbols by lazy {
        listOf(
            newBenchmarkPropertyWithReceiverIrPropertySymbol,
            newBenchmarkPropertyWithContextParameterIrPropertySymbol,
        )
    }
    val newBenchmarkPropertiesGettersIrSimpleFunctionSymbols by lazy {
        newBenchmarkPropertiesIrPropertySymbols.map { it.owner.getter!!.symbol }
    }
    val koneBenchmarkExecutionDeclarationContextClassIrClassSymbol by lazy {
        finder.referenceClassOrFail(koneBenchmarkExecutionDeclarationContextClassClassId)
    }
    val koneBenchmarkExecutionDeclarationContextRunBenchmarkFunctionIrSimpleFunctionSymbol by lazy {
        koneBenchmarkExecutionDeclarationContextClassIrClassSymbol.referenceFunctionThatOrFail(Name.identifier("runBenchmark"))
    }
    val benchmarkResultPropertyWithReceiverIrPropertySymbol by lazy {
        finder.referencePropertyThatOrFail(benchmarkResultPropertyCallableId) {
            val getter = it.owner.getter ?: return@referencePropertyThatOrFail false
            val typeParameters = getter.typeParameters
            val parameters = getter.parameters
            if (typeParameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters[0].kind != ExtensionReceiver) return@referencePropertyThatOrFail false
            if (
                parameters[0].type != koneBenchmarkExecutionDeclarationContextClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        IrStarProjectionImpl,
                        IrStarProjectionImpl,
                        typeParameters[0].defaultType,
                    ),
                )
            ) return@referencePropertyThatOrFail false
            true
        }
    }
    val benchmarkResultPropertyWithContextParameterIrPropertySymbol by lazy {
        finder.referencePropertyThatOrFail(benchmarkResultPropertyCallableId) {
            val getter = it.owner.getter ?: return@referencePropertyThatOrFail false
            val typeParameters = getter.typeParameters
            val parameters = getter.parameters
            if (typeParameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters.size != 1) return@referencePropertyThatOrFail false
            if (parameters[0].kind != Context) return@referencePropertyThatOrFail false
            if (
                parameters[0].type != koneBenchmarkExecutionDeclarationContextClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        IrStarProjectionImpl,
                        IrStarProjectionImpl,
                        typeParameters[0].defaultType,
                    ),
                )
            ) return@referencePropertyThatOrFail false
            true
        }
    }
    val benchmarkResultPropertiesIrPropertySymbols by lazy {
        listOf(
            benchmarkResultPropertyWithReceiverIrPropertySymbol,
            benchmarkResultPropertyWithContextParameterIrPropertySymbol,
        )
    }
    val benchmarkResultPropertiesGettersIrSimpleFunctionSymbols by lazy {
        benchmarkResultPropertiesIrPropertySymbols.map { it.owner.getter!!.symbol }
    }
    val koneGeneratedBenchmarkDescriptionClassIrClassSymbol by lazy {
        finder.referenceClassOrFail(koneGeneratedBenchmarkDescriptionClassClassId)
    }
    val koneGeneratedBenchmarkDescriptionBeforeBenchmarkFunctionIrSimpleFunctionSymbol by lazy {
        koneGeneratedBenchmarkDescriptionClassIrClassSymbol.referenceFunctionThatOrFail(Name.identifier("beforeBenchmark"))
    }
    val koneGeneratedBenchmarkDescriptionRunBenchmarkFunctionIrSimpleFunctionSymbol by lazy {
        koneGeneratedBenchmarkDescriptionClassIrClassSymbol.referenceFunctionThatOrFail(Name.identifier("runBenchmark"))
    }
    val koneGeneratedBenchmarkDescriptionAfterBenchmarkFunctionIrSimpleFunctionSymbol by lazy {
        koneGeneratedBenchmarkDescriptionClassIrClassSymbol.referenceFunctionThatOrFail(Name.identifier("afterBenchmark"))
    }
    val injectedValueClassIrClassSymbol by lazy {
        finder.referenceClassOrFail(injectedValueClassClassId)
    }
    val injectedValueConstructorIrConstructorSymbol by lazy {
        injectedValueClassIrClassSymbol.owner.primaryConstructor!!.symbol
    }
    val injectedValueValuePropertyIrPropertySymbol by lazy {
        injectedValueClassIrClassSymbol.referencePropertyThatOrFail("value")
    }
    val injectedValueValuePropertyGetterIrSimpleFunctionSymbol by lazy {
        injectedValueValuePropertyIrPropertySymbol.owner.getter!!.symbol
    }
    val injectedValueDisposalPropertyIrPropertySymbol by lazy {
        injectedValueClassIrClassSymbol.referencePropertyThatOrFail("disposal")
    }
    val injectedValueDisposalPropertyGetterIrSimpleFunctionSymbol by lazy {
        injectedValueDisposalPropertyIrPropertySymbol.owner.getter!!.symbol
    }
}

fun IrType.asSimpleTypeForClass(classifierSymbol: IrClassifierSymbol): IrSimpleType? {
    val typesToCheck = ArrayDeque<IrType>()
    val visitedClassifiers = mutableSetOf<IrClassifierSymbol>()
    typesToCheck.addLast(type)
    
    while (typesToCheck.isNotEmpty()) {
        val currentType = typesToCheck.removeFirst() as? IrSimpleType ?: continue
        when (val typeIrClassifierSymbol = currentType.classifier) {
            classifierSymbol -> return currentType
            is IrClassSymbol -> {
                if (typeIrClassifierSymbol in visitedClassifiers) continue
                visitedClassifiers.add(typeIrClassifierSymbol)
                val typeIrClass = typeIrClassifierSymbol.owner
                for (superType in typeIrClass.superTypes) {
                    typesToCheck.addLast(
                        superType.substitute(
                            buildMap {
                                val parameters = typeIrClass.typeParameters
                                val arguments = currentType.arguments
                                if (parameters.size != arguments.size) return@buildMap
                                for (i in parameters.indices) {
                                    val projection = arguments[i] as? IrTypeProjection ?: continue
                                    this[parameters[i].symbol] = projection.type
                                }
                            }
                        )
                    )
                }
            }
            is IrTypeParameterSymbol -> {
                if (typeIrClassifierSymbol in visitedClassifiers) continue
                visitedClassifiers.add(typeIrClassifierSymbol)
                typesToCheck.addAll(typeIrClassifierSymbol.owner.superTypes)
            }
            is IrScriptSymbol -> {}
        }
    }
    
    return null
}