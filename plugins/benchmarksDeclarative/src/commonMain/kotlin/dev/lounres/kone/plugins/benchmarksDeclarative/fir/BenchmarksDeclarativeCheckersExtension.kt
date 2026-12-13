/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.fir

import dev.lounres.kone.plugins.benchmarksDeclarative.*
import dev.lounres.kone.plugins.utils.KtDiagnosticFactory0Delegate
import dev.lounres.kone.plugins.utils.KtDiagnosticFactory1Delegate
import org.jetbrains.kotlin.diagnostics.*
import org.jetbrains.kotlin.diagnostics.rendering.BaseDiagnosticRendererFactory
import org.jetbrains.kotlin.fir.BuiltinTypes
import org.jetbrains.kotlin.fir.FirElement
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirCallableDeclarationChecker
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirFileChecker
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirNamedFunctionChecker
import org.jetbrains.kotlin.fir.analysis.checkers.expression.ExpressionCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.expression.FirFunctionCallChecker
import org.jetbrains.kotlin.fir.analysis.checkers.expression.FirPropertyAccessExpressionChecker
import org.jetbrains.kotlin.fir.analysis.checkers.expression.FirQualifiedAccessExpressionChecker
import org.jetbrains.kotlin.fir.analysis.diagnostics.FirDiagnosticRenderers
import org.jetbrains.kotlin.fir.analysis.extensions.FirAdditionalCheckersExtension
import org.jetbrains.kotlin.fir.declarations.*
import org.jetbrains.kotlin.fir.expressions.*
import org.jetbrains.kotlin.fir.references.symbol
import org.jetbrains.kotlin.fir.resolve.fullyExpandedType
import org.jetbrains.kotlin.fir.resolve.getContainingClassSymbol
import org.jetbrains.kotlin.fir.resolve.lookupSuperTypes
import org.jetbrains.kotlin.fir.resolve.providers.symbolProvider
import org.jetbrains.kotlin.fir.resolve.substitution.substitutorByMap
import org.jetbrains.kotlin.fir.resolve.toRegularClassSymbol
import org.jetbrains.kotlin.fir.symbols.FirBasedSymbol
import org.jetbrains.kotlin.fir.symbols.SymbolInternals
import org.jetbrains.kotlin.fir.symbols.impl.*
import org.jetbrains.kotlin.fir.types.ConeClassLikeType
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.fir.types.coneTypeOrNull
import org.jetbrains.kotlin.fir.types.isSubtypeOf
import org.jetbrains.kotlin.fir.types.type
import org.jetbrains.kotlin.fir.visitors.FirVisitorVoid
import org.jetbrains.kotlin.name.ClassId
import kotlin.collections.forEach


class BenchmarksDeclarativeCheckersExtension(session: FirSession) : FirAdditionalCheckersExtension(session) {
    /**
     * Companion object for [BenchmarksDeclarativeCheckersExtension] class providing class-associated functionality.
     */
    companion object {
        context(context: CheckerContext)
        private val FirNamedFunction.isBenchmarkDeclaration: Boolean
            get() = hasAnnotation(koneBenchmarkDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirNamedFunctionSymbol.isBenchmarkDeclaration: Boolean
            get() = hasAnnotation(koneBenchmarkDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirNamedFunction.isBenchmarkExecutionDeclaration: Boolean
            get() = hasAnnotation(koneBenchmarkExecutionDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirNamedFunctionSymbol.isBenchmarkExecutionDeclaration: Boolean
            get() = hasAnnotation(koneBenchmarkExecutionDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirCallableDeclaration.isBenchmarkInjectable: Boolean
            get() = (this is FirNamedFunction || this is FirProperty) && hasAnnotation(koneBenchmarkInjectableAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirCallableSymbol<*>.isBenchmarkInjectable: Boolean
            get() = (this is FirNamedFunctionSymbol || this is FirPropertySymbol) && hasAnnotation(koneBenchmarkInjectableAnnotationClassId, context.session)
        private val CheckerContext.setupFunctions: List<FirNamedFunctionSymbol>
            get() = listOf(
                session.symbolProvider.getTopLevelFunctionSymbols(
                    setupValueFunctionCallableId.packageName,
                    setupValueFunctionCallableId.callableName,
                ).single(),
                session.symbolProvider.getTopLevelFunctionSymbols(
                    setupDisposableValueFunctionCallableId.packageName,
                    setupDisposableValueFunctionCallableId.callableName,
                ).single(),
            )
        context(context: CheckerContext)
        private val setupFunctions: List<FirNamedFunctionSymbol> @JvmName("getSetupFunctionsContextual") get() = context.setupFunctions
        context(context: CheckerContext)
        private fun ConeKotlinType.asClassLikeTypeForClass(classId: ClassId): ConeClassLikeType? {
            val benchmarkDeclarationContextExpanded = this.fullyExpandedType()
            
            // Case 1: the type *is* KoneBenchmarkDeclarationContext<A, B>
            if (
                benchmarkDeclarationContextExpanded is ConeClassLikeType
                && benchmarkDeclarationContextExpanded.lookupTag.classId == classId
            ) {
                return benchmarkDeclarationContextExpanded
            }
            
            // Case 2: it's a class/interface that inherits from it
            val classSymbol = benchmarkDeclarationContextExpanded.toRegularClassSymbol() ?: return null
            
            // Map the class's own type parameters to the use-site arguments
            val substitutor = substitutorByMap(
                classSymbol.typeParameterSymbols
                    .zip(benchmarkDeclarationContextExpanded.typeArguments.map { it.type ?: context.session.builtinTypes.nullableAnyType.coneType })
                    .toMap(),
                context.session
            )
            
            @OptIn(SymbolInternals::class)
            val superType = lookupSuperTypes(
                classSymbol.fir,
                lookupInterfaces = true,
                deep = true,
                useSiteSession = context.session,
                substituteTypes = true
            )
                .firstOrNull { it.fullyExpandedType().lookupTag.classId == classId }
                .let { it ?: return null }
                .fullyExpandedType()
            
            return substitutor.substituteOrSelf(superType) as? ConeClassLikeType
        }
        
        private class BenchmarkDeclarationParametersDescription(
            val theBenchmarkFunction: FirNamedFunctionSymbol,
            private val context: CheckerContext,
        ) {
            class Parameter(
                val theParameter: FirBasedSymbol<*>,
                val type: ConeKotlinType,
            )
            
            val parameters: List<Parameter> by lazy {
                @OptIn(SymbolInternals::class)
                buildList {
                    theBenchmarkFunction.dispatchReceiverType?.let {
                        add(Parameter(theBenchmarkFunction.getContainingClassSymbol()!!, it))
                    }
                    theBenchmarkFunction.contextParameterSymbols.forEach {
                        val contextType = it.fir.returnTypeRef.coneTypeOrNull
                        if (contextType != null) add(Parameter(it, contextType))
                    }
                    val receiverParameterSymbol = theBenchmarkFunction.receiverParameterSymbol
                    receiverParameterSymbol?.fir?.typeRef?.coneTypeOrNull?.let {
                        add(Parameter(receiverParameterSymbol, it))
                    }
                    theBenchmarkFunction.valueParameterSymbols.forEach {
                        val contextType = it.fir.returnTypeRef.coneTypeOrNull
                        if (contextType != null) add(Parameter(it, contextType))
                    }
                }
            }
            
            class ContextParameter(
                val theParameter: FirBasedSymbol<*>,
                val contextType: ConeClassLikeType,
                private val builtinTypes: BuiltinTypes,
            ) {
                val injectionType: ConeKotlinType by lazy { contextType.typeArguments[0].type ?: builtinTypes.nullableAnyType.coneType }
                val benchmarkType: ConeKotlinType by lazy { contextType.typeArguments[1].type ?: builtinTypes.nullableAnyType.coneType }
            }
            
            val contextParameters: List<ContextParameter> by lazy {
                parameters.mapNotNull {
                    ContextParameter(
                        theParameter = it.theParameter,
                        contextType = context(context) { it.type.asClassLikeTypeForClass(koneBenchmarkDeclarationContextClassClassId) } ?: return@mapNotNull null,
                        builtinTypes = context.session.builtinTypes
                    )
                }
            }
            
            val contextType: ConeClassLikeType by lazy { contextParameters.single().contextType }
            val injectionType: ConeKotlinType by lazy { contextParameters.single().injectionType }
            val benchmarkType: ConeKotlinType by lazy { contextParameters.single().benchmarkType }
        }
        context(context: CheckerContext)
        private val FirNamedFunctionSymbol.benchmarkDeclarationParametersDescription: BenchmarkDeclarationParametersDescription
            get() = BenchmarkDeclarationParametersDescription(this, context)
        context(context: CheckerContext)
        private val FirNamedFunction.benchmarkDeclarationParametersDescription: BenchmarkDeclarationParametersDescription
            get() = symbol.benchmarkDeclarationParametersDescription
        
        private class BenchmarkExecutionDeclarationParametersDescription(
            val theBenchmarkFunction: FirNamedFunctionSymbol,
            private val context: CheckerContext,
        ) {
            class Parameter(
                val theParameter: FirBasedSymbol<*>,
                val type: ConeKotlinType,
            )
            
            val parameters: List<Parameter> by lazy {
                @OptIn(SymbolInternals::class)
                buildList {
                    theBenchmarkFunction.dispatchReceiverType?.let {
                        add(Parameter(theBenchmarkFunction.getContainingClassSymbol()!!, it))
                    }
                    theBenchmarkFunction.contextParameterSymbols.forEach {
                        val contextType = it.fir.returnTypeRef.coneTypeOrNull
                        if (contextType != null) add(Parameter(it, contextType))
                    }
                    val receiverParameterSymbol = theBenchmarkFunction.receiverParameterSymbol
                    receiverParameterSymbol?.fir?.typeRef?.coneTypeOrNull?.let {
                        add(Parameter(receiverParameterSymbol, it))
                    }
                    theBenchmarkFunction.valueParameterSymbols.forEach {
                        val contextType = it.fir.returnTypeRef.coneTypeOrNull
                        if (contextType != null) add(Parameter(it, contextType))
                    }
                }
            }
            
            class ContextParameter(
                val theParameter: FirBasedSymbol<*>,
                val contextType: ConeClassLikeType,
                private val builtinTypes: BuiltinTypes,
            ) {
                val configurationType: ConeKotlinType by lazy { contextType.typeArguments[0].type ?: builtinTypes.nullableAnyType.coneType }
                val injectionType: ConeKotlinType by lazy { contextType.typeArguments[1].type ?: builtinTypes.nullableAnyType.coneType }
                val resultType: ConeKotlinType by lazy { contextType.typeArguments[2].type ?: builtinTypes.nullableAnyType.coneType }
            }
            
            val contextParameters: List<ContextParameter> by lazy {
                parameters.mapNotNull {
                    ContextParameter(
                        theParameter = it.theParameter,
                        contextType = context(context) { it.type.asClassLikeTypeForClass(koneBenchmarkExecutionDeclarationContextClassClassId) } ?: return@mapNotNull null,
                        builtinTypes = context.session.builtinTypes
                    )
                }
            }
            
            val contextType: ConeClassLikeType by lazy { contextParameters.single().contextType }
            val configurationType: ConeKotlinType by lazy { contextParameters.single().configurationType }
            val injectionType: ConeKotlinType by lazy { contextParameters.single().injectionType }
            val resultType: ConeKotlinType by lazy { contextParameters.single().resultType }
            
            val configurationParameters: List<FirBasedSymbol<*>> by lazy {
                parameters.mapNotNull {
                    if (!it.type.isSubtypeOf(configurationType, context.session)) return@mapNotNull null
                    it.theParameter
                }
            }
        }
        context(context: CheckerContext)
        private val FirNamedFunctionSymbol.benchmarkExecutionDeclarationParametersDescription: BenchmarkExecutionDeclarationParametersDescription
            get() = BenchmarkExecutionDeclarationParametersDescription(this, context)
        context(context: CheckerContext)
        private val FirNamedFunction.benchmarkExecutionDeclarationParametersDescription: BenchmarkExecutionDeclarationParametersDescription
            get() = symbol.benchmarkExecutionDeclarationParametersDescription
        
        private class BenchmarkInjectableParametersDescription(
            val theInjectableCallable: FirCallableSymbol<*>,
            private val context: CheckerContext,
        ) {
            class Parameter(
                val theParameter: FirBasedSymbol<*>,
                val type: ConeKotlinType,
            )
            
            val parameters: List<Parameter> by lazy {
                @OptIn(SymbolInternals::class)
                buildList {
                    theInjectableCallable.dispatchReceiverType?.let {
                        add(Parameter(theInjectableCallable.getContainingClassSymbol()!!, it))
                    }
                    theInjectableCallable.contextParameterSymbols.forEach {
                        val contextType = it.fir.returnTypeRef.coneTypeOrNull
                        if (contextType != null) add(Parameter(it, contextType))
                    }
                    val receiverParameterSymbol = theInjectableCallable.receiverParameterSymbol
                    receiverParameterSymbol?.fir?.typeRef?.coneTypeOrNull?.let {
                        add(Parameter(receiverParameterSymbol, it))
                    }
                    if (theInjectableCallable is FirNamedFunctionSymbol) theInjectableCallable.valueParameterSymbols.forEach {
                        val contextType = it.fir.returnTypeRef.coneTypeOrNull
                        if (contextType != null) add(Parameter(it, contextType))
                    }
                }
            }
            
            class ContextParameter(
                val theParameter: FirBasedSymbol<*>,
                val contextType: ConeClassLikeType,
                private val builtinTypes: BuiltinTypes,
            ) {
                val injectionType: ConeKotlinType by lazy { contextType.typeArguments[0].type ?: builtinTypes.nullableAnyType.coneType }
            }
            
            val contextParameters: List<ContextParameter> by lazy {
                parameters.mapNotNull {
                    ContextParameter(
                        theParameter = it.theParameter,
                        contextType = context(context) { it.type.asClassLikeTypeForClass(koneBenchmarkInjectionContextClassClassId) } ?: return@mapNotNull null,
                        builtinTypes = context.session.builtinTypes
                    )
                }
            }
            
            val contextType: ConeClassLikeType by lazy { contextParameters.single().contextType }
            val injectionType: ConeKotlinType by lazy { contextParameters.single().injectionType }
        }
        context(context: CheckerContext)
        private val FirCallableSymbol<*>.benchmarkInjectableParametersDescription: BenchmarkInjectableParametersDescription
            get() = BenchmarkInjectableParametersDescription(this, context)
        context(context: CheckerContext)
        private val FirCallableDeclaration.benchmarkInjectableParametersDescription: BenchmarkInjectableParametersDescription
            get() = symbol.benchmarkInjectableParametersDescription
    }
    
    override val declarationCheckers: DeclarationCheckers get() = BenchmarksDeclarationCheckers
    override val expressionCheckers: ExpressionCheckers get() = BenchmarksExpressionCheckers
    
    object BenchmarksDeclarationCheckers : DeclarationCheckers() {
        override val namedFunctionCheckers: Set<FirNamedFunctionChecker> = setOf(
            BenchmarkDeclarationParametersChecker,
            BenchmarkExecutionDeclarationParametersChecker,
        )
        override val callableDeclarationCheckers: Set<FirCallableDeclarationChecker> = setOf(
            BenchmarkInjectableParametersChecker,
        )
        override val fileCheckers: Set<FirFileChecker> = setOf(
        )
    }
    
    object BenchmarksExpressionCheckers : ExpressionCheckers() {
        override val qualifiedAccessExpressionCheckers: Set<FirQualifiedAccessExpressionChecker> = setOf(
            SetupabilityInsideSetupChecker,
//            BenchmarkInjectableContextArgumentChecker,
        )
        override val functionCallCheckers: Set<FirFunctionCallChecker> = setOf(
            SetupFunctionCallArgumentIsLambdaChecker,
            BenchmarkSetupCallPlacementChecker,
            BenchmarkInjectableCallPlacementChecker,
        )
        override val propertyAccessExpressionCheckers: Set<FirPropertyAccessExpressionChecker> = setOf(
        
        )
    }
    
    object BenchmarkDeclarationParametersChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(declaration: FirNamedFunction) {
            if (!declaration.isBenchmarkDeclaration) return
            
            val parametersDescription = declaration.benchmarkDeclarationParametersDescription
            
            if (parametersDescription.contextParameters.size > 1) {
                parametersDescription.contextParameters.forEach { (parameter = theParameter) ->
                    reporter.reportOn(
                        source = parameter.source,
                        factory = Errors.BENCHMARK_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER,
//                        a = it.symbol,
                        context = context,
                    )
                }
                return
            }
            
            if (parametersDescription.contextParameters.size == 0) {
                reporter.reportOn(
                    source = declaration.source,
                    factory = Errors.BENCHMARK_DECLARATION_WITHOUT_CONTEXT_PARAMETER,
//                    a = declaration.symbol,
                    context = context,
                )
                return
            }
        }
    }
    
    object BenchmarkExecutionDeclarationParametersChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(declaration: FirNamedFunction) {
            if (!declaration.isBenchmarkExecutionDeclaration) return
            
            val parametersDescription = declaration.benchmarkExecutionDeclarationParametersDescription
            
            if (parametersDescription.contextParameters.size > 1) {
                parametersDescription.contextParameters.forEach { (parameter = theParameter) ->
                    reporter.reportOn(
                        source = parameter.source,
                        factory = Errors.BENCHMARK_EXECUTION_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER,
//                        a = it.symbol,
                        context = context,
                    )
                }
                return
            }
            
            if (parametersDescription.contextParameters.size == 0) {
                reporter.reportOn(
                    source = declaration.source,
                    factory = Errors.BENCHMARK_EXECUTION_DECLARATION_WITHOUT_CONTEXT_PARAMETER,
//                    a = declaration.symbol,
                    context = context,
                )
                return
            }
            
            if (parametersDescription.configurationParameters.size > 1) {
                parametersDescription.configurationParameters.forEach { parameter ->
                    reporter.reportOn(
                        source = parameter.source,
                        factory = Errors.BENCHMARK_EXECUTION_DECLARATION_NOT_ONLY_CONFIGURATION_PARAMETER,
//                        a = it.symbol,
                        context = context,
                    )
                }
                return
            }
            
            if (parametersDescription.configurationParameters.size == 0) {
                reporter.reportOn(
                    source = declaration.source,
                    factory = Errors.BENCHMARK_EXECUTION_DECLARATION_WITHOUT_CONFIGURATION_PARAMETER,
//                    a = declaration.symbol,
                    context = context,
                )
                return
            }
        }
    }
    
    object BenchmarkInjectableParametersChecker : FirCallableDeclarationChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(declaration: FirCallableDeclaration) {
            if (!declaration.isBenchmarkInjectable) return
            
            val parametersDescription = declaration.benchmarkInjectableParametersDescription
            
            if (parametersDescription.contextParameters.size > 1) {
                parametersDescription.contextParameters.forEach { (parameter = theParameter) ->
                    reporter.reportOn(
                        source = parameter.source,
                        factory = Errors.BENCHMARK_INJECTABLE_NOT_ONLY_CONTEXT_PARAMETER,
//                        a = it.symbol,
                        context = context,
                    )
                }
                return
            }
            
            if (parametersDescription.contextParameters.size == 0) {
                reporter.reportOn(
                    source = declaration.source,
                    factory = Errors.BENCHMARK_INJECTABLE_WITHOUT_CONTEXT_PARAMETER,
//                    a = declaration.symbol,
                    context = context,
                )
                return
            }
        }
    }
    
//    object BenchmarkDeclarationReturnTypeChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
//        context(context: CheckerContext, reporter: DiagnosticReporter)
//        override fun check(declaration: FirNamedFunction) {
//            if (!declaration.isBenchmarkDeclaration) return
//
//            val benchmarkConfigurationConeClassLikeType = context.session.symbolProvider
//                .getClassLikeSymbolByClassId(koneBenchmarkDeclarationContextClassClassId)!!
//                .constructStarProjectedType()
//
//            val receiverParameter = declaration.receiverParameter
//            val valueParameters = declaration.valueParameters
//            val contextParameters = declaration.contextParameters
//
//            val benchmarkDeclarationContextsCandidates = buildList {
//                valueParameters.map { it.returnTypeRef.coneType }.filterTo(this) {
//                    it.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session)
//                }
//                val receiverParameterConeKotlinType = receiverParameter?.typeRef?.coneType
//                if (
//                    receiverParameterConeKotlinType?.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session) ?: false
//                ) add(receiverParameterConeKotlinType)
//                contextParameters.map { it.returnTypeRef.coneType }.filterTo(this) {
//                    it.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session)
//                }
//            }
//
//            val benchmarkDeclarationContext = benchmarkDeclarationContextsCandidates.singleOrNull() ?: return
//
//            val expectedBenchmarkType = benchmarkDeclarationContext.asClassLikeTypeForClass(koneBenchmarkDeclarationContextClassClassId)
//
//            if (declaration.returnTypeRef.coneTypeOrNull != expectedBenchmarkType)
//                reporter.reportOn(
//                    source = declaration.source,
//                    factory = Errors.BENCHMARK_INCORRECT_RETURN_TYPE,
//                    a = declaration.symbol,
//                    context = context,
//                )
//        }
//    }
    
    object BenchmarkSetupCallPlacementChecker : FirFunctionCallChecker(MppCheckerKind.Common) {
        private enum class Context {
            BenchmarkDeclaration,
            BenchmarkExecutionDeclaration,
            BenchmarkInjectable,
            SetupCall,
            ;
        }
        
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(expression: FirFunctionCall) {
            val setupFunctions = setupFunctions
            if (expression.calleeReference.symbol !in setupFunctions) return
            val contexts = context.containingElements.dropLast(1).map {
                when {
                    it is FirNamedFunction && it.isBenchmarkDeclaration -> Context.BenchmarkDeclaration
                    it is FirNamedFunction && it.isBenchmarkExecutionDeclaration -> Context.BenchmarkExecutionDeclaration
                    it is FirCallableDeclaration && it.isBenchmarkInjectable -> Context.BenchmarkInjectable
                    it is FirFunctionCall && it.calleeReference.symbol in setupFunctions -> Context.SetupCall
                    else -> null
                }
            }
            if (contexts.all { it != BenchmarkDeclaration && it != BenchmarkExecutionDeclaration }) {
                reporter.reportOn(
                    source = expression.source,
                    factory = Errors.BENCHMARK_SETUP_OUTSIDE_BENCHMARK_DECLARATION_OR_BENCHMARK_EXECUTION_DECLARATION,
                    context = context,
                )
                return
            }
            if (contexts.last { it != null } == BenchmarkInjectable) {
                reporter.reportOn(
                    source = expression.source,
                    factory = Errors.BENCHMARK_SETUP_INSIDE_BENCHMARK_INJECTABLE,
                    context = context,
                )
                return
            }
        }
    }
    
    object BenchmarkInjectableCallPlacementChecker : FirFunctionCallChecker(MppCheckerKind.Common) {
        private enum class Context {
            BenchmarkDeclaration,
            BenchmarkExecutionDeclaration,
            BenchmarkInjectable,
            SetupCall,
            ;
        }
        
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(expression: FirFunctionCall) {
            val setupFunctions = setupFunctions
            val calleeSymbol = expression.calleeReference.symbol
            if (calleeSymbol !is FirCallableSymbol || !calleeSymbol.isBenchmarkInjectable) return
            val contexts = context.containingElements.dropLast(1).map {
                when {
                    it is FirNamedFunction && it.isBenchmarkDeclaration -> Context.BenchmarkDeclaration
                    it is FirNamedFunction && it.isBenchmarkExecutionDeclaration -> Context.BenchmarkExecutionDeclaration
                    it is FirCallableDeclaration && it.isBenchmarkInjectable -> Context.BenchmarkInjectable
                    it is FirFunctionCall && it.calleeReference.symbol in setupFunctions -> Context.SetupCall
                    else -> null
                }
            }
            if (contexts.all { it != BenchmarkDeclaration && it != BenchmarkExecutionDeclaration && it != BenchmarkInjectable }) {
                reporter.reportOn(
                    source = expression.source,
                    factory = Errors.BENCHMARK_INJECTABLE_CALL_OUTSIDE_BENCHMARK_DECLARATION_OR_BENCHMARK_EXECUTION_DECLARATION_OR_BENCHMARK_INJECTABLE,
                    context = context,
                )
                return
            }
            if (contexts.last { it != null } == SetupCall) {
                reporter.reportOn(
                    source = expression.source,
                    factory = Errors.BENCHMARK_INJECTABLE_INSIDE_BENCHMARK_SETUP,
                    context = context,
                )
                return
            }
            // TODO: There is an attempt to check correspondence of the containing benchmark entity's context argument and this expression's context argument.
//            val contextIndex = contexts.indexOfLast { it != null }
//            val benchmarkEntity = context.containingElements[contextIndex]
//            when {
//                benchmarkEntity is FirNamedFunction && benchmarkEntity.isBenchmarkDeclaration -> {
//
//                }
//            }
        }
    }
    
//    object BenchmarkInjectableContextArgumentChecker : FirQualifiedAccessExpressionChecker(MppCheckerKind.Common) {
//        context(context: CheckerContext)
//        private fun FirPropertyAccessExpression.isCorrectInjectableContextAccess(): Boolean {
//            val calleeSymbol = this.calleeReference.symbol ?: return false
//            val containingDeclarationSymbol = when (calleeSymbol) {
//                is FirReceiverParameterSymbol -> calleeSymbol.containingDeclarationSymbol
//                is FirValueParameterSymbol -> calleeSymbol.containingDeclarationSymbol
//                else -> return false
//            }
//            return when {
//                containingDeclarationSymbol is FirNamedFunctionSymbol ->
//                    when {
//                        containingDeclarationSymbol.isBenchmarkDeclaration ->
//                            containingDeclarationSymbol.benchmarkDeclarationParametersDescription.contextParameters.singleOrNull()?.theParameter == calleeSymbol
//                        containingDeclarationSymbol.isBenchmarkExecutionDeclaration ->
//                            containingDeclarationSymbol.benchmarkExecutionDeclarationParametersDescription.contextParameters.singleOrNull()?.theParameter == calleeSymbol
//                        containingDeclarationSymbol.isBenchmarkInjectable ->
//                            containingDeclarationSymbol.benchmarkInjectableParametersDescription.contextParameters.singleOrNull()?.theParameter == calleeSymbol
//                        else -> false
//                    }
//                containingDeclarationSymbol is FirPropertySymbol ->
//                    when {
//                        containingDeclarationSymbol.isBenchmarkInjectable ->
//                            containingDeclarationSymbol.benchmarkInjectableParametersDescription.contextParameters.singleOrNull()?.theParameter == calleeSymbol
//                        else -> false
//                    }
//                else -> false
//            }
//        }
//
//        context(context: CheckerContext, reporter: DiagnosticReporter)
//        override fun check(expression: FirQualifiedAccessExpression) {
//            val calleeSymbol = expression.calleeReference.symbol
//            if (calleeSymbol !is FirCallableSymbol<*> || !calleeSymbol.isBenchmarkInjectable) return
//            when {
//                calleeSymbol is FirNamedFunctionSymbol -> {
//                    expression as FirFunctionCall
//
//                    val contextParameters = calleeSymbol.contextParameterSymbols
//                    val receiverParameter = calleeSymbol.receiverParameterSymbol
//                    val valueParameters = calleeSymbol.valueParameterSymbols
//
//                    val theContext = calleeSymbol.benchmarkInjectableParametersDescription.contextParameters.singleOrNull()?.theParameter ?: return
//
//                    when {
//                        theContext in contextParameters -> {
//                            val contextArgument = expression.contextArguments[contextParameters.indexOf(theContext)]
//                            if (
//                                contextArgument !is FirPropertyAccessExpression
//                                || !contextArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = contextArgument.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                        theContext == receiverParameter -> {
//                            val extensionReceiverArgument = expression.extensionReceiver
//                            if (
//                                extensionReceiverArgument !is FirPropertyAccessExpression
//                                || !extensionReceiverArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = extensionReceiverArgument?.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                        theContext in valueParameters -> {
//                            val contextArgument = expression.arguments[valueParameters.indexOf(theContext)]
//                            if (
//                                contextArgument !is FirPropertyAccessExpression
//                                || !contextArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = contextArgument.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                        else -> {
//                            val dispatchReceiverArgument = expression.dispatchReceiver
//                            if (
//                                dispatchReceiverArgument !is FirPropertyAccessExpression
//                                || !dispatchReceiverArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = expression.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                    }
//                }
//                calleeSymbol is FirPropertySymbol -> {
//                    expression as FirPropertyAccessExpression
//
//                    val contextParameters = calleeSymbol.contextParameterSymbols
//                    val receiverParameter = calleeSymbol.receiverParameterSymbol
//
//                    val theContext = calleeSymbol.benchmarkInjectableParametersDescription.contextParameters.singleOrNull()?.theParameter ?: return
//
//                    when {
//                        theContext in contextParameters -> {
//                            val contextArgument = expression.contextArguments[contextParameters.indexOf(theContext)]
//                            if (
//                                contextArgument !is FirPropertyAccessExpression
//                                || !contextArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = contextArgument.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                        theContext == receiverParameter -> {
//                            val extensionReceiverArgument = expression.extensionReceiver
//                            if (
//                                extensionReceiverArgument !is FirPropertyAccessExpression
//                                || !extensionReceiverArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = extensionReceiverArgument?.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                        else -> {
//                            val dispatchReceiverArgument = expression.dispatchReceiver
//                            if (
//                                dispatchReceiverArgument !is FirPropertyAccessExpression
//                                || !dispatchReceiverArgument.isCorrectInjectableContextAccess()
//                            ) reporter.reportOn(
//                                source = expression.source,
//                                factory = Errors.BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
//                                context = context,
//                            )
//                        }
//                    }
//                }
//                else -> return
//            }
//        }
//    }
    
    object SetupFunctionCallArgumentIsLambdaChecker : FirFunctionCallChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(expression: FirFunctionCall) {
            val setupFunctions = setupFunctions
            
            if (expression.calleeReference.symbol !in setupFunctions) return
            if (expression.arguments.singleOrNull() is FirAnonymousFunctionExpression) return
            
            reporter.reportOn(
                source = expression.source,
                factory = Errors.SETUP_FUNCTION_CALL_WITH_NON_LAMBDA_ARGUMENT,
                a = expression,
                context = context,
            )
        }
    }
    
    object SetupabilityInsideSetupChecker : FirQualifiedAccessExpressionChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(expression: FirQualifiedAccessExpression) {
            val setupFunctions = setupFunctions
            val calleeSymbol = expression.calleeReference.symbol ?: return
            if (calleeSymbol in setupFunctions) return
            val benchmarkDeclarationIndex = context.containingElements.indexOfLast { it is FirNamedFunction && (it.isBenchmarkDeclaration || it.isBenchmarkExecutionDeclaration) }
            if (benchmarkDeclarationIndex == -1) return
            val benchmarkDeclaration = context.containingElements[benchmarkDeclarationIndex] as FirNamedFunction
            val benchmarkDeclarationBody = benchmarkDeclaration.body ?: return
            if (context.containingElements.getOrNull(benchmarkDeclarationIndex + 1) !== benchmarkDeclarationBody) return
            val setupCallIndex = context.containingElements.drop(benchmarkDeclarationIndex + 2).indexOfLast { it is FirFunctionCall && it.calleeReference.symbol in setupFunctions } + benchmarkDeclarationIndex + 2
            if (setupCallIndex == benchmarkDeclarationIndex + 1) return
            benchmarkDeclarationBody.acceptChildren(
                FirVisitor(
                    context = context,
                    reporter = reporter,
                    setupFunctions = setupFunctions,
                    expressionToCheck = expression,
                    calleeSymbol = calleeSymbol,
                    setupCallIndex = setupCallIndex,
                    containingElements = context.containingElements,
                    currentDepth = benchmarkDeclarationIndex + 2,
                )
            )
        }
        
        private class FirVisitor(
            private val context: CheckerContext,
            private val reporter: DiagnosticReporter,
            private val setupFunctions: List<FirNamedFunctionSymbol>,
            private val expressionToCheck: FirQualifiedAccessExpression,
            private val calleeSymbol: FirBasedSymbol<*>,
            private val setupCallIndex: Int,
            private val containingElements: List<FirElement>,
            private var currentDepth: Int,
        ) : FirVisitorVoid() {
            private var isFinished = false

            override fun visitElement(element: FirElement) {
                if (isFinished) return
                if (currentDepth == setupCallIndex && element === containingElements[currentDepth]) {
                    isFinished = true
                    return
                }
                currentDepth++
                element.acceptChildren(this)
                currentDepth--
            }
            
            override fun visitDeclaration(declaration: FirDeclaration) {
                if (isFinished) return
                if (declaration.symbol === calleeSymbol) {
                    reporter.reportOn(
                        source = expressionToCheck.source,
                        factory = Errors.NON_SETUPABLE_ACCESS_INSIDE_SETUP_BLOCK,
                        a = declaration.symbol,
                        context = context,
                    )
                    isFinished = true
                    return
                }
                currentDepth++
                declaration.acceptChildren(this)
                currentDepth--
            }
            override fun visitReplSnippet(replSnippet: FirReplSnippet) {
                visitDeclaration(replSnippet)
            }
            override fun visitDanglingModifierList(danglingModifierList: FirDanglingModifierList) {
                visitDeclaration(danglingModifierList)
            }
            override fun visitMemberDeclaration(memberDeclaration: FirMemberDeclaration) {
                visitDeclaration(memberDeclaration)
            }
            override fun visitCallableDeclaration(callableDeclaration: FirCallableDeclaration) {
                if (isFinished) return
                if (callableDeclaration.symbol === calleeSymbol) {
                    reporter.reportOn(
                        source = expressionToCheck.source,
                        factory = Errors.NON_SETUPABLE_ACCESS_INSIDE_SETUP_BLOCK,
                        a = callableDeclaration.symbol,
                        context = context,
                    )
                    isFinished = true
                    return
                }
                if (callableDeclaration === containingElements.getOrNull(currentDepth)) {
                    currentDepth++
                    callableDeclaration.acceptChildren(this)
                    currentDepth--
                }
            }
            override fun visitVariable(variable: FirVariable) {
                if (isFinished) return
                if (variable.symbol === calleeSymbol) {
                    if (
                        !variable.isLocal
                        || !variable.isVal
                        || variable.getter !== null
                        || variable.initializer.let { it !is FirFunctionCall || it.calleeReference.symbol !in setupFunctions }
                    )
                        reporter.reportOn(
                            source = expressionToCheck.source,
                            factory = Errors.NON_SETUPABLE_ACCESS_INSIDE_SETUP_BLOCK,
                            a = variable.symbol,
                            context = context,
                        )
                    isFinished = true
                    return
                }
                if (variable === containingElements.getOrNull(currentDepth)) {
                    currentDepth++
                    variable.acceptChildren(this)
                    currentDepth--
                }
            }
            override fun visitValueParameter(valueParameter: FirValueParameter) {
                visitVariable(valueParameter)
            }
            override fun visitField(field: FirField) {
                visitVariable(field)
            }
            override fun visitBackingField(backingField: FirBackingField) {
                visitVariable(backingField)
            }
            override fun visitProperty(property: FirProperty) {
                visitVariable(property)
            }
            override fun visitErrorProperty(errorProperty: FirErrorProperty) {
                visitProperty(errorProperty)
            }
            override fun visitEnumEntry(enumEntry: FirEnumEntry) {
                visitVariable(enumEntry)
            }
            override fun visitFunction(function: FirFunction) {
                visitCallableDeclaration(function)
            }
            override fun visitAnonymousFunction(anonymousFunction: FirAnonymousFunction) {
                visitFunction(anonymousFunction)
            }
            override fun visitConstructor(constructor: FirConstructor) {
                visitFunction(constructor)
            }
            override fun visitErrorPrimaryConstructor(errorPrimaryConstructor: FirErrorPrimaryConstructor) {
                visitConstructor(errorPrimaryConstructor)
            }
            override fun visitNamedFunction(namedFunction: FirNamedFunction) {
                visitFunction(namedFunction)
            }
            override fun visitPropertyAccessor(propertyAccessor: FirPropertyAccessor) {
                visitFunction(propertyAccessor)
            }
            override fun visitErrorFunction(errorFunction: FirErrorFunction) {
                visitFunction(errorFunction)
            }
            override fun visitClassLikeDeclaration(classLikeDeclaration: FirClassLikeDeclaration) {
                visitMemberDeclaration(classLikeDeclaration)
            }
            override fun visitClass(klass: FirClass) {
                visitClassLikeDeclaration(klass)
            }
            override fun visitRegularClass(regularClass: FirRegularClass) {
                visitClass(regularClass)
            }
            override fun visitAnonymousObject(anonymousObject: FirAnonymousObject) {
                visitClass(anonymousObject)
            }
            override fun visitTypeAlias(typeAlias: FirTypeAlias) {
                visitClassLikeDeclaration(typeAlias)
            }
            override fun visitAnonymousInitializer(anonymousInitializer: FirAnonymousInitializer) {
                visitDeclaration(anonymousInitializer)
            }
            override fun visitCodeFragment(codeFragment: FirCodeFragment) {
                visitDeclaration(codeFragment)
            }
            override fun visitReceiverParameter(receiverParameter: FirReceiverParameter) {
                visitDeclaration(receiverParameter)
            }
            override fun visitScriptReceiverParameter(scriptReceiverParameter: FirScriptReceiverParameter) {
                visitReceiverParameter(scriptReceiverParameter)
            }
            override fun visitFile(file: FirFile) {
                visitDeclaration(file)
            }
            override fun visitScript(script: FirScript) {
                visitDeclaration(script)
            }
            override fun visitTypeParameter(typeParameter: FirTypeParameter) {
                visitDeclaration(typeParameter)
            }
        }
    }
    
    object Errors : KtDiagnosticsContainer() {
        val BENCHMARK_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_DECLARATION_WITHOUT_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_NAME,
        )
        val BENCHMARK_EXECUTION_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_EXECUTION_DECLARATION_WITHOUT_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_NAME,
        )
        val BENCHMARK_EXECUTION_DECLARATION_NOT_ONLY_CONFIGURATION_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_EXECUTION_DECLARATION_WITHOUT_CONFIGURATION_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_NAME,
        )
        val BENCHMARK_INJECTABLE_NOT_ONLY_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_INJECTABLE_WITHOUT_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_NAME,
        )
//        val BENCHMARK_INCORRECT_RETURN_TYPE by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_RETURN_TYPE,
//        )
        val BENCHMARK_SETUP_OUTSIDE_BENCHMARK_DECLARATION_OR_BENCHMARK_EXECUTION_DECLARATION by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_SETUP_INSIDE_BENCHMARK_INJECTABLE by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_INJECTABLE_CALL_OUTSIDE_BENCHMARK_DECLARATION_OR_BENCHMARK_EXECUTION_DECLARATION_OR_BENCHMARK_INJECTABLE by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_INJECTABLE_INSIDE_BENCHMARK_SETUP by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val SETUP_FUNCTION_CALL_WITH_NON_LAMBDA_ARGUMENT by KtDiagnosticFactory1Delegate<FirFunctionCall>(
            severity = ERROR,
        )
        val NON_SETUPABLE_ACCESS_INSIDE_SETUP_BLOCK by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
            severity = ERROR,
        )
//        val BLACKHOLE_CALL_INSIDE_INJECTION by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//        )
//        val BENCHMARK_RESULT_IS_NOT_RETURNED_BY_BENCHMARK by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//        )
//        val BENCHMARK_RETURNS_NOT_BENCHMARK_RESULT_PROPERTY by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//        )
//        val INJECT_CALL_INSIDE_INJECTION by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = WARNING,
//        )
//        val INJECT_BLACKHOLE_OR_BENCHMARK_RESULT_OUTSIDE_BENCHMARKS by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//        )
        // TODO:
        //  wrong benchmark modifiers: suspend, inline, ??? <- ERROR
        //  blackhole parameter <- WARNING?
        //  non-root package <- ERROR
        //  expect-actual benchmarks are not yet supported <- ERROR (for now)
        // TODO: Support:
        //  - local benchmarks
        //  - expect-actual benchmarks
        
        override fun getRendererFactory(): BaseDiagnosticRendererFactory = DefaultMessages
        
        object DefaultMessages : BaseDiagnosticRendererFactory() {
            override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("KONE_BENCHMARKS_DECLARATIVE") { map ->
                map.put(
                    BENCHMARK_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER,
                    "Benchmark declaration ('@KoneBenchmarkDeclaration'-annotated function) must have exactly one benchmark declaration context parameter (parameter that inherits 'KoneBenchmarkDeclarationContext'), but found several of them.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_DECLARATION_WITHOUT_CONTEXT_PARAMETER,
                    "Benchmark declaration ('@KoneBenchmarkDeclaration'-annotated function) must have exactly one benchmark declaration context parameter (parameter that inherits 'KoneBenchmarkDeclarationContext'), but found none.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_EXECUTION_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER,
                    "Benchmark execution declaration ('@KoneBenchmarkExecutionDeclaration'-annotated function) must have exactly one benchmark execution declaration context parameter (parameter that inherits 'KoneBenchmarkExecutionDeclarationContext'), but found several of them.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_EXECUTION_DECLARATION_WITHOUT_CONTEXT_PARAMETER,
                    "Benchmark execution declaration ('@KoneBenchmarkExecutionDeclaration'-annotated function) must have exactly one benchmark execution declaration context parameter (parameter that inherits 'KoneBenchmarkExecutionDeclarationContext'), but found none.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_EXECUTION_DECLARATION_NOT_ONLY_CONFIGURATION_PARAMETER,
                    "Benchmark execution declaration ('@KoneBenchmarkExecutionDeclaration'-annotated function) must have exactly one benchmark execution declaration configuration parameter, but found several of them.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_EXECUTION_DECLARATION_WITHOUT_CONFIGURATION_PARAMETER,
                    "Benchmark execution declaration ('@KoneBenchmarkExecutionDeclaration'-annotated function) must have exactly one benchmark execution declaration configuration parameter, but found none.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_INJECTABLE_NOT_ONLY_CONTEXT_PARAMETER,
                    "Benchmark injectable ('@KoneBenchmarkInjectable'-annotated function) must have exactly one benchmark injectable context parameter (parameter that inherits 'KoneBenchmarkInjectionContext'), but found several of them.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
                map.put(
                    BENCHMARK_INJECTABLE_WITHOUT_CONTEXT_PARAMETER,
                    "Benchmark injectable ('@KoneBenchmarkInjectable'-annotated function) must have exactly one benchmark injectable context parameter (parameter that inherits 'KoneBenchmarkInjectionContext'), but found none.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
                )
//                map.put(
//                    BENCHMARK_INCORRECT_RETURN_TYPE,
//                    "Benchmark ('@Benchmark'-annotated function) must have 'BenchmarkResult' as its return type.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
//                )
                map.put(
                    BENCHMARK_SETUP_OUTSIDE_BENCHMARK_DECLARATION_OR_BENCHMARK_EXECUTION_DECLARATION,
                    "Benchmark setup call ('setupValue' or 'setupDisposableValue' call) must be used inside benchmark declaration ('@KoneBenchmarkDeclaration'-annotated function) or benchmark execution declaration ('@KoneBenchmarkExecutionDeclaration'-annotated function)."
                )
                map.put(
                    BENCHMARK_SETUP_INSIDE_BENCHMARK_INJECTABLE,
                    "Benchmark setup call ('setupValue' or 'setupDisposableValue' call) must not be used inside benchmark injectable ('@KoneBenchmarkInjectable'-annotated function)."
                )
                map.put(
                    BENCHMARK_INJECTABLE_CALL_OUTSIDE_BENCHMARK_DECLARATION_OR_BENCHMARK_EXECUTION_DECLARATION_OR_BENCHMARK_INJECTABLE,
                    "Benchmark injectable call ('@KoneBenchmarkInjectable'-annotated function call) must be used inside benchmark declaration ('@KoneBenchmarkDeclaration'-annotated function), or benchmark execution declaration ('@KoneBenchmarkExecutionDeclaration'-annotated function), or benchmark injectable call ('@KoneBenchmarkInjectable'-annotated function call)."
                )
                map.put(
                    BENCHMARK_INJECTABLE_INSIDE_BENCHMARK_SETUP,
                    "Benchmark injectable call ('@KoneBenchmarkInjectable'-annotated function call) must not be used inside benchmark setup call ('setupValue' or 'setupDisposableValue' call)."
                )
                map.put(
                    BENCHMARK_INJECTABLE_CONTEXT_ARGUMENT_IS_NOT_PROPAGATED_CORRECTLY,
                    "Benchmark injectable function/property ('@KoneBenchmarkInjectable'-annotated function/property) has incorrect injection context argument. It must use one of benchmark declaration, benchmark execution declaration, or other benchmark injectable function/property as-is."
                )
                map.put(
                    SETUP_FUNCTION_CALL_WITH_NON_LAMBDA_ARGUMENT,
                    "'${setupValueFunctionCallableId.callableName.identifier}' and '${setupDisposableValueFunctionCallableId.callableName.identifier}' functions must be called only with one lambda argument.",
                    FirDiagnosticRenderers.CALLEE_NAME,
                )
                map.put(
                    NON_SETUPABLE_ACCESS_INSIDE_SETUP_BLOCK,
                    "Non-setupable entities (functions, properties, variables, classes, etc.) must not be accessed inside setup block. {0} is not setupable.",
                    FirDiagnosticRenderers.SYMBOL,
                )
//                map.put(
//                    BLACKHOLE_CALL_INSIDE_INJECTION,
//                    "{0} must not be called inside injection block.",
//                    FirDiagnosticRenderers.SYMBOL,
//                )
//                map.put(
//                    BENCHMARK_RESULT_IS_NOT_RETURNED_BY_BENCHMARK,
//                    "{0} must be immediately returned by benchmark ('@Benchmark'-annotated function).",
//                    FirDiagnosticRenderers.SYMBOL,
//                )
//                map.put(
//                    BENCHMARK_RETURNS_NOT_BENCHMARK_RESULT_PROPERTY,
//                    "Benchmark ('@Benchmark'-annotated function) must return only {0}",
//                    FirDiagnosticRenderers.SYMBOL,
//                )
//                map.put(
//                    INJECT_CALL_INSIDE_INJECTION,
//                    "{0} call is useless inside injection block.",
//                    FirDiagnosticRenderers.SYMBOL,
//                )
//                map.put(
//                    INJECT_BLACKHOLE_OR_BENCHMARK_RESULT_OUTSIDE_BENCHMARKS,
//                    "{0} must not be called outside benchmarks.",
//                    FirDiagnosticRenderers.SYMBOL,
//                )
            }
        }
    }
}