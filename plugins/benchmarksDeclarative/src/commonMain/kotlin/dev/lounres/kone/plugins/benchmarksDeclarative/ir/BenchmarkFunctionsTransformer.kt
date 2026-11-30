/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.ir

import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.descriptors.DescriptorVisibilities
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.UNDEFINED_OFFSET
import org.jetbrains.kotlin.ir.builders.*
import org.jetbrains.kotlin.ir.builders.declarations.*
import org.jetbrains.kotlin.ir.declarations.*
import org.jetbrains.kotlin.ir.expressions.*
import org.jetbrains.kotlin.ir.expressions.impl.IrInstanceInitializerCallImpl
import org.jetbrains.kotlin.ir.symbols.IrSimpleFunctionSymbol
import org.jetbrains.kotlin.ir.types.*
import org.jetbrains.kotlin.ir.util.constructors
import org.jetbrains.kotlin.ir.util.createThisReceiverParameter
import org.jetbrains.kotlin.ir.util.isSubtypeOf
import org.jetbrains.kotlin.ir.util.patchDeclarationParents
import org.jetbrains.kotlin.ir.util.primaryConstructor
import org.jetbrains.kotlin.ir.visitors.IrTransformer
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.SpecialNames
import org.jetbrains.kotlin.utils.addToStdlib.UnsafeCastFunction
import org.jetbrains.kotlin.utils.addToStdlib.safeAs


class BenchmarkFunctionsTransformer(
    private val pluginContext: IrPluginContext,
    private val irRuntimeReferences: IrRuntimeReferences,
) : IrTransformer<BenchmarkFunctionsTransformer.BenchmarkScope?>() {
    private object Key : GeneratedDeclarationKey() {
        override fun toString(): String = "BenchmarkGenerationTransformer.Key"
    }
    private val pluginDeclarationOrigin = IrDeclarationOrigin.GeneratedByPlugin(Key)
    
    private val irFactory = pluginContext.irFactory
    private val irBuilder: IrBuilder = object : IrBuilder(pluginContext, UNDEFINED_OFFSET, UNDEFINED_OFFSET) {}
    
    sealed interface BenchmarkScope
    
    object BenchmarkInjectableScope : BenchmarkScope
    
    class BenchmarkDeclarationScope(
        pluginContext: IrPluginContext,
        irRuntimeReferences: IrRuntimeReferences,
        irFactory: IrFactory,
        pluginDeclarationOrigin: IrDeclarationOrigin,
        val benchmarkFunction: IrSimpleFunction,
        val benchmarkContextValueParameter: IrValueParameter,
        val injectionType: IrType,
    ) : BenchmarkScope {
        val benchmarkDescriptionClass = irFactory.buildClass {
            origin = pluginDeclarationOrigin
            name = Name.identifier("KoneGeneratedBenchmarkDescriptionImplementation")
            kind = CLASS
            modality = FINAL
            visibility = DescriptorVisibilities.LOCAL
        }.apply {
            val benchmarkDescriptionClass = this
            parent = benchmarkFunction
            superTypes = listOf(
                irRuntimeReferences.koneGeneratedBenchmarkDescriptionClassIrClassSymbol.createType(
                    hasQuestionMark = false,
                    arguments = listOf(
                        injectionType,
                    ),
                ),
            )
            createThisReceiverParameter()
            addConstructor {
                name = SpecialNames.INIT
                origin = pluginDeclarationOrigin
                visibility = DescriptorVisibilities.PUBLIC
                isPrimary = true
            }.apply {
                body = DeclarationIrBuilder(
                    generatorContext = pluginContext,
                    symbol = symbol,
                ).run {
                    irBlockBody {
                        +irDelegatingConstructorCall(pluginContext.irBuiltIns.anyClass.owner.constructors.single())
                        +IrInstanceInitializerCallImpl(
                            startOffset = UNDEFINED_OFFSET,
                            endOffset = UNDEFINED_OFFSET,
                            classSymbol = benchmarkDescriptionClass.symbol,
                            type = pluginContext.irBuiltIns.uintType,
                        )
                    }
                }
            }
        }
        val beforeBenchmarkFunction = benchmarkDescriptionClass.addFunction {
            origin = pluginDeclarationOrigin
            name = Name.identifier("beforeBenchmark")
            visibility = DescriptorVisibilities.PUBLIC
            returnType = pluginContext.irBuiltIns.unitType
        }.apply {
            addValueParameter {
                origin = pluginDeclarationOrigin
                name = SpecialNames.THIS
                visibility = DescriptorVisibilities.PUBLIC
                kind = DispatchReceiver
                type = benchmarkDescriptionClass.symbol.defaultType
            }.apply {
                kind = DispatchReceiver
            }
            overriddenSymbols = listOf(
                irRuntimeReferences.koneGeneratedBenchmarkDescriptionBeforeBenchmarkFunctionIrSimpleFunctionSymbol,
            )
        }
        val beforeBenchmarkFunctionDispatchReceiver = beforeBenchmarkFunction.parameters[0]
        val beforeBenchmarkFunctionIrBlockBodyBuilder = IrBlockBodyBuilder(
            context = pluginContext,
            scope = Scope(beforeBenchmarkFunction.symbol),
            startOffset = UNDEFINED_OFFSET,
            endOffset = UNDEFINED_OFFSET,
        )
        private val afterBenchmarkFunction = benchmarkDescriptionClass.addFunction {
            origin = pluginDeclarationOrigin
            name = Name.identifier("afterBenchmark")
            visibility = DescriptorVisibilities.PUBLIC
            returnType = pluginContext.irBuiltIns.unitType
        }.apply {
            addValueParameter {
                origin = pluginDeclarationOrigin
                name = SpecialNames.THIS
                visibility = DescriptorVisibilities.PUBLIC
                kind = DispatchReceiver
                type = benchmarkDescriptionClass.symbol.defaultType
            }.apply {
                kind = DispatchReceiver
            }
            overriddenSymbols = listOf(
                irRuntimeReferences.koneGeneratedBenchmarkDescriptionAfterBenchmarkFunctionIrSimpleFunctionSymbol,
            )
        }
        val afterBenchmarkFunctionDispatchReceiver = afterBenchmarkFunction.parameters[0]
        val afterBenchmarkFunctionIrBlockBodyBuilder = IrBlockBodyBuilder(
            context = pluginContext,
            scope = Scope(afterBenchmarkFunction.symbol),
            startOffset = UNDEFINED_OFFSET,
            endOffset = UNDEFINED_OFFSET,
        )
        val runBenchmarkFunction = benchmarkDescriptionClass.addFunction {
            origin = pluginDeclarationOrigin
            name = Name.identifier("runBenchmark")
            visibility = DescriptorVisibilities.PUBLIC
            returnType = pluginContext.irBuiltIns.unitType
        }.apply {
            addValueParameter {
                origin = pluginDeclarationOrigin
                name = SpecialNames.THIS
                visibility = DescriptorVisibilities.PUBLIC
                kind = DispatchReceiver
                type = benchmarkDescriptionClass.symbol.defaultType
            }.apply {
                kind = DispatchReceiver
            }
            addValueParameter {
                origin = pluginDeclarationOrigin
                name = Name.identifier("injection")
                visibility = DescriptorVisibilities.PUBLIC
                kind = Regular
                type = injectionType
            }
            overriddenSymbols = listOf(
                irRuntimeReferences.koneGeneratedBenchmarkDescriptionRunBenchmarkFunctionIrSimpleFunctionSymbol,
            )
        }
        val runBenchmarkFunctionDispatchReceiver = runBenchmarkFunction.parameters[0]
        val runBenchmarkFunctionInjectionParameter = runBenchmarkFunction.parameters[1]
        
        var injectionsCounter = 0u
        var isInsideSetupBlock = false
        
        fun assembleBenchmarkDescriptionClass(processedBody: IrBody): IrClass {
            runBenchmarkFunction.body = processedBody.apply { patchDeclarationParents(runBenchmarkFunction) }
            beforeBenchmarkFunction.body = beforeBenchmarkFunctionIrBlockBodyBuilder.doBuild()
            afterBenchmarkFunction.body = afterBenchmarkFunctionIrBlockBodyBuilder.doBuild().also { it.statements.reverse() }
            return benchmarkDescriptionClass
        }
    }
    
    override fun visitSimpleFunction(declaration: IrSimpleFunction, data: BenchmarkScope?): IrStatement =
        when {
            declaration.isBenchmarkDeclaration -> {
                val currentBody = declaration.body
                declaration.body = null
                super.visitSimpleFunction(declaration, data)
                if (currentBody !== null) {
                    class BenchmarkDeclarationContextParameter(
                        val theParameter: IrValueParameter,
                        val injectionType: IrType,
                        val benchmarkType: IrType,
                    )
                    val benchmarkDeclarationContextParameter = declaration.parameters.firstNotNullOf {
                        val contextType = it.type.asSimpleTypeForClass(irRuntimeReferences.koneBenchmarkDeclarationContextClassIrClassSymbol)
                        
                        if (contextType !== null) BenchmarkDeclarationContextParameter(
                            theParameter = it,
                            injectionType = contextType.arguments[0].typeOrNull ?: pluginContext.irBuiltIns.anyNType,
                            benchmarkType = contextType.arguments[1].typeOrNull ?: pluginContext.irBuiltIns.anyNType,
                        )
                        else null
                    }
                    val newBenchmarkDeclarationScope = BenchmarkDeclarationScope(
                        pluginContext = pluginContext,
                        irRuntimeReferences = irRuntimeReferences,
                        irFactory = irFactory,
                        pluginDeclarationOrigin = pluginDeclarationOrigin,
                        benchmarkFunction = declaration,
                        benchmarkContextValueParameter = benchmarkDeclarationContextParameter.theParameter,
                        injectionType = benchmarkDeclarationContextParameter.injectionType,
                    )
                    super.visitBody(currentBody, newBenchmarkDeclarationScope)
                    val benchmarkDescriptionClass = newBenchmarkDeclarationScope.assembleBenchmarkDescriptionClass(currentBody)
                    declaration.body = DeclarationIrBuilder(
                        generatorContext = pluginContext,
                        symbol = declaration.symbol,
                    ).irBlockBody {
                        +benchmarkDescriptionClass
                        +irReturn(
                            irCall(irRuntimeReferences.koneBenchmarkDeclarationContextAssembleBenchmarkFunctionIrSimpleFunctionSymbol).apply {
                                type = benchmarkDeclarationContextParameter.benchmarkType
                                arguments[0] = irGet(benchmarkDeclarationContextParameter.theParameter)
                                arguments[1] = irCall(benchmarkDescriptionClass.primaryConstructor!!.symbol)
                            }
                        )
                    }
                }
                declaration
            }
            declaration.isBenchmarkExecutionDeclaration -> {
                val currentBody = declaration.body
                declaration.body = null
                super.visitSimpleFunction(declaration, data)
                if (currentBody !== null) {
                    class BenchmarkExecutionDeclarationContextParameter(
                        val theParameter: IrValueParameter,
                        val configurationType: IrType,
                        val injectionType: IrType,
                        val resultType: IrType,
                    )
                    val benchmarkExecutionDeclarationContextParameter = declaration.parameters.firstNotNullOf {
                        val contextType = it.type.asSimpleTypeForClass(irRuntimeReferences.koneBenchmarkExecutionDeclarationContextClassIrClassSymbol)
                        
                        if (contextType !== null) BenchmarkExecutionDeclarationContextParameter(
                            theParameter = it,
                            configurationType = contextType.arguments[0].typeOrNull ?: pluginContext.irBuiltIns.anyNType,
                            injectionType = contextType.arguments[1].typeOrNull ?: pluginContext.irBuiltIns.anyNType,
                            resultType = contextType.arguments[2].typeOrNull ?: pluginContext.irBuiltIns.anyNType,
                        )
                        else null
                    }
                    val benchmarkExecutionDeclarationConfigurationParameter = declaration.parameters.first {
                        it.type.isSubtypeOf(
                            benchmarkExecutionDeclarationContextParameter.configurationType,
                            IrTypeSystemContextImpl(pluginContext.irBuiltIns),
                        )
                    }
                    val newBenchmarkExecutionDeclarationScope = BenchmarkDeclarationScope(
                        pluginContext = pluginContext,
                        irRuntimeReferences = irRuntimeReferences,
                        irFactory = irFactory,
                        pluginDeclarationOrigin = pluginDeclarationOrigin,
                        benchmarkFunction = declaration,
                        benchmarkContextValueParameter = benchmarkExecutionDeclarationContextParameter.theParameter,
                        injectionType = benchmarkExecutionDeclarationContextParameter.injectionType,
                    )
                    super.visitBody(currentBody, newBenchmarkExecutionDeclarationScope)
                    val benchmarkDescriptionClass = newBenchmarkExecutionDeclarationScope.assembleBenchmarkDescriptionClass(currentBody)
                    declaration.body = DeclarationIrBuilder(
                        generatorContext = pluginContext,
                        symbol = declaration.symbol,
                    ).irBlockBody {
                        +benchmarkDescriptionClass
                        +irReturn(
                            irCall(irRuntimeReferences.koneBenchmarkExecutionDeclarationContextRunBenchmarkFunctionIrSimpleFunctionSymbol).apply {
                                type = benchmarkExecutionDeclarationContextParameter.resultType
                                arguments[0] = irGet(benchmarkExecutionDeclarationContextParameter.theParameter)
                                arguments[1] = irGet(benchmarkExecutionDeclarationConfigurationParameter)
                                arguments[2] = irCall(benchmarkDescriptionClass.primaryConstructor!!.symbol)
                            }
                        )
                    }
                }
                declaration
            }
            declaration.isBenchmarkInjectable || declaration.correspondingPropertySymbol.let { it?.owner?.getter === declaration && it.isBenchmarkInjectable } -> {
                val currentBody = declaration.body
                declaration.body = null
                super.visitSimpleFunction(declaration, data)
                if (currentBody !== null) {
                    super.visitBody(currentBody, BenchmarkInjectableScope)
                    declaration.body = currentBody
                }
                declaration
            }
            else -> super.visitSimpleFunction(declaration, data)
        }
    
    @OptIn(UnsafeCastFunction::class)
    override fun visitMemberAccess(expression: IrMemberAccessExpression<*>, data: BenchmarkScope?): IrElement {
        val calleeSymbol = expression.symbol
        val isInsideSetupBlock = data.safeAs<BenchmarkDeclarationScope>()?.isInsideSetupBlock ?: false
        return when {
            calleeSymbol is IrSimpleFunctionSymbol && (calleeSymbol.isBenchmarkInjectable || calleeSymbol.owner.correspondingPropertySymbol.let { calleeSymbol.owner === it?.owner?.getter && it.isBenchmarkInjectable }) -> {
                when (data) {
                    is BenchmarkDeclarationScope -> {
                        if (isInsideSetupBlock) benchmarksDeclarativeIrPluginException("Unexpected injectable call inside benchmark setup call.")
                        val benchmarkInjectionContextParameterIndex = calleeSymbol.owner.parameters.indexOfFirst { parameter ->
                            parameter.type.asSimpleTypeForClass(irRuntimeReferences.koneBenchmarkInjectionContextClassIrClassSymbol) !== null
                        }
                        val benchmarkInjectionContextArgument = expression.arguments[benchmarkInjectionContextParameterIndex]
                        if (benchmarkInjectionContextArgument !is IrValueAccessExpression || benchmarkInjectionContextArgument.symbol != data.benchmarkContextValueParameter.symbol)
                            benchmarksDeclarativeIrPluginException("Unexpected value (not the context parameter of a benchmark declaration) as a benchmark injection context argument.")
                        expression.arguments[benchmarkInjectionContextParameterIndex] = irBuilder.irGet(data.runBenchmarkFunctionInjectionParameter)
                    }
                    is BenchmarkInjectableScope -> {}
                    null -> benchmarksDeclarativeIrPluginException("Unexpected injectable call outside benchmark declaration or benchmark execution declaration.")
                }
                expression
            }
            calleeSymbol in irRuntimeReferences.newBenchmarkPropertiesIrPropertySymbols ->
                benchmarksDeclarativeIrPluginException("Expected to already replace 'return newBenchmark', but visited 'newBenchmark'")
            calleeSymbol == irRuntimeReferences.setupValueFunctionIrSimpleFunctionSymbol -> {
                when (data) {
                    is BenchmarkDeclarationScope -> {
                        val lambda = expression.arguments.singleOrNull() as? IrFunctionExpression ?: benchmarksDeclarativeIrPluginException("Unexpected arguments of 'inject' function call")
                        data.isInsideSetupBlock = true
                        val fixedLambda = lambda.transform(
                            transformer = this,
                            data = data,
                        ) as IrFunctionExpression
                        data.isInsideSetupBlock = isInsideSetupBlock
                        val injectedValueOfTheType = irRuntimeReferences.injectedValueClassIrClassSymbol.createType(
                            hasQuestionMark = false,
                            arguments = listOf(expression.type),
                        )
                        val injectedValueNullableOfTheType = irRuntimeReferences.injectedValueClassIrClassSymbol.createType(
                            hasQuestionMark = true,
                            arguments = listOf(expression.type),
                        )
                        val injectedField = data.benchmarkDescriptionClass.addField {
                            origin = pluginDeclarationOrigin
                            name = Name.identifier("\$injection${data.injectionsCounter++}")
                            type = injectedValueNullableOfTheType
                            visibility = DescriptorVisibilities.PRIVATE_TO_THIS
                        }.apply {
                            initializer = irBuilder.run {
                                irExprBody(
                                    value = irNull(
                                        irType = injectedValueNullableOfTheType,
                                    )
                                )
                            }
                        }
                        data.beforeBenchmarkFunctionIrBlockBodyBuilder.run {
                            +irSetField(
                                receiver = irGet(data.beforeBenchmarkFunctionDispatchReceiver),
                                field = injectedField,
                                value = irCall(irRuntimeReferences.injectedValueConstructorIrConstructorSymbol).apply {
                                    type = injectedValueOfTheType
                                    typeArguments[0] = expression.type
                                    arguments[0] = irCall(irRuntimeReferences.runIrSimpleFunctionSymbol).apply {
                                        type = expression.type
                                        typeArguments[0] = expression.type
                                        arguments[0] = fixedLambda
                                    }
                                    arguments[1] = irNull()
                                },
                            )
                        }
                        data.afterBenchmarkFunctionIrBlockBodyBuilder.run {
                            +irSetField(
                                receiver = irGet(data.afterBenchmarkFunctionDispatchReceiver),
                                field = injectedField,
                                value = irNull(
                                    irType = injectedValueNullableOfTheType,
                                ),
                            )
                        }
                        irBuilder.run {
                            irCall(irRuntimeReferences.injectedValueValuePropertyGetterIrSimpleFunctionSymbol).apply {
                                type = expression.type
                                arguments[0] = irAs(
                                    argument = irGetField(
                                        receiver = irGet(data.runBenchmarkFunctionDispatchReceiver),
                                        field = injectedField,
                                    ),
                                    type = injectedValueOfTheType,
                                )
                            }
                        }
                    }
                    is BenchmarkInjectableScope -> benchmarksDeclarativeIrPluginException("Unexpected 'setupValue' call inside injectable declaration.")
                    null -> benchmarksDeclarativeIrPluginException("Unexpected 'setupValue' call outside benchmark declaration or benchmark execution declaration.")
                }
            }
            calleeSymbol == irRuntimeReferences.setupDisposableValueFunctionIrSimpleFunctionSymbol -> {
                when (data) {
                    is BenchmarkDeclarationScope -> {
                        val lambda = expression.arguments.singleOrNull() as? IrFunctionExpression ?: benchmarksDeclarativeIrPluginException("Unexpected arguments of 'injectDisposable' function call")
                        data.isInsideSetupBlock = true
                        val fixedLambda = lambda.transform(
                            transformer = this,
                            data = data,
                        ) as IrFunctionExpression
                        data.isInsideSetupBlock = isInsideSetupBlock
                        val injectedValueOfTheType = irRuntimeReferences.injectedValueClassIrClassSymbol.createType(
                            hasQuestionMark = false,
                            arguments = listOf(expression.type),
                        )
                        val injectedValueNullableOfTheType = irRuntimeReferences.injectedValueClassIrClassSymbol.createType(
                            hasQuestionMark = true,
                            arguments = listOf(expression.type),
                        )
                        val injectedField = data.benchmarkDescriptionClass.addField {
                            origin = pluginDeclarationOrigin
                            name = Name.identifier("\$injection${data.injectionsCounter++}")
                            type = injectedValueNullableOfTheType
                            visibility = DescriptorVisibilities.PRIVATE_TO_THIS
                        }.apply {
                            initializer = irBuilder.run {
                                irExprBody(
                                    value = irNull(
                                        irType = injectedValueNullableOfTheType,
                                    )
                                )
                            }
                        }
                        data.beforeBenchmarkFunctionIrBlockBodyBuilder.run {
                            val injection = irTemporary(
                                value = irCall(irRuntimeReferences.runIrSimpleFunctionSymbol).apply {
                                    type = fixedLambda.function.returnType
                                    typeArguments[0] = fixedLambda.function.returnType
                                    arguments[0] = fixedLambda
                                },
                                origin = pluginDeclarationOrigin,
                            )
                            +irSetField(
                                receiver = irGet(data.beforeBenchmarkFunctionDispatchReceiver),
                                field = injectedField,
                                value = irCall(
                                    callee = irRuntimeReferences.injectedValueConstructorIrConstructorSymbol,
                                ).apply {
                                    type = injectedValueOfTheType
                                    typeArguments[0] = expression.type
                                    arguments[0] = irCall(irRuntimeReferences.koneDisposableValueValuePropertyGetterIrSimpleFunctionSymbol).apply {
                                        type = expression.type
                                        arguments[0] = irGet(injection)
                                    }
                                    arguments[1] = irGet(injection)
                                },
                            )
                        }
                        data.afterBenchmarkFunctionIrBlockBodyBuilder.run {
                            +irSetField(
                                receiver = irGet(data.afterBenchmarkFunctionDispatchReceiver),
                                field = injectedField,
                                value = irNull(
                                    irType = injectedValueNullableOfTheType,
                                ),
                            )
                            +irCall(irRuntimeReferences.koneDisposableValueDisposeFunctionIrSimpleFunctionSymbol).apply {
                                arguments[0] = irAs(
                                    argument = irCall(irRuntimeReferences.injectedValueDisposalPropertyGetterIrSimpleFunctionSymbol).apply {
                                        type = irRuntimeReferences.koneDisposableValueClassIrClassSymbol.createType(
                                            hasQuestionMark = true,
                                            arguments = listOf(expression.type),
                                        )
                                        arguments[0] = irAs(
                                            argument = irGetField(
                                                receiver = irGet(data.afterBenchmarkFunctionDispatchReceiver),
                                                field = injectedField,
                                            ),
                                            type = injectedValueOfTheType,
                                        )
                                    },
                                    type = irRuntimeReferences.koneDisposableValueClassIrClassSymbol.createType(
                                        hasQuestionMark = false,
                                        arguments = listOf(expression.type),
                                    )
                                )
                            }
                        }
                        irBuilder.run {
                            irCall(irRuntimeReferences.injectedValueValuePropertyGetterIrSimpleFunctionSymbol).apply {
                                type = expression.type
                                arguments[0] = irAs(
                                    argument = irGetField(
                                        receiver = irGet(data.runBenchmarkFunctionDispatchReceiver),
                                        field = injectedField,
                                    ),
                                    type = injectedValueOfTheType,
                                )
                            }
                        }
                    }
                    is BenchmarkInjectableScope -> benchmarksDeclarativeIrPluginException("Unexpected 'setupDisposableValue' call inside injectable declaration.")
                    null -> benchmarksDeclarativeIrPluginException("Unexpected 'setupDisposableValue' call outside benchmark declaration or benchmark execution declaration.")
                }
            }
            else -> super.visitMemberAccess(expression, data)
        }
    }
    
    override fun visitDeclaration(declaration: IrDeclarationBase, data: BenchmarkScope?): IrStatement {
        if (data is BenchmarkDeclarationScope && declaration.parent === data.benchmarkFunction)
            if (data.isInsideSetupBlock) declaration.parent = data.beforeBenchmarkFunction
            else declaration.parent = data.runBenchmarkFunction
        return super.visitDeclaration(declaration, data)
    }
    
    override fun visitReturn(expression: IrReturn, data: BenchmarkScope?): IrExpression {
        val value = expression.value
        if (value is IrMemberAccessExpression<*> && value.symbol in irRuntimeReferences.newBenchmarkPropertiesGettersIrSimpleFunctionSymbols) {
            expression.value = irBuilder.irUnit()
        }
        if (value is IrMemberAccessExpression<*> && value.symbol in irRuntimeReferences.benchmarkResultPropertiesGettersIrSimpleFunctionSymbols) {
            expression.value = irBuilder.irUnit()
        }
        if (expression.returnTargetSymbol == (data as? BenchmarkDeclarationScope)?.benchmarkFunction?.symbol)
            expression.returnTargetSymbol =
                if (data.isInsideSetupBlock) data.beforeBenchmarkFunction.symbol
                else data.runBenchmarkFunction.symbol
        return super.visitReturn(expression, data)
    }
}