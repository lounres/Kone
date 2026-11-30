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
import org.jetbrains.kotlin.fir.FirElement
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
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
import org.jetbrains.kotlin.fir.resolve.defaultType
import org.jetbrains.kotlin.fir.resolve.providers.symbolProvider
import org.jetbrains.kotlin.fir.symbols.FirBasedSymbol
import org.jetbrains.kotlin.fir.symbols.impl.*
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.fir.types.constructStarProjectedType
import org.jetbrains.kotlin.fir.types.isSubtypeOf
import org.jetbrains.kotlin.fir.visitors.FirVisitorVoid
import org.jetbrains.kotlin.utils.addToStdlib.UnsafeCastFunction
import org.jetbrains.kotlin.utils.addToStdlib.safeAs


class BenchmarksDeclarativeCheckersExtension(session: FirSession) : FirAdditionalCheckersExtension(session) {
    companion object {
        context(context: CheckerContext)
        private val FirNamedFunction.isBenchmarkDeclaration: Boolean
            get() = /*!symbol.isLocal && !(symbol.getContainingClassSymbol()?.isLocal ?: false) &&*/ hasAnnotation(koneBenchmarkDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirNamedFunctionSymbol.isBenchmarkDeclaration: Boolean
            get() = /*!isLocal && !(getContainingClassSymbol()?.isLocal ?: false) &&*/ hasAnnotation(koneBenchmarkDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirNamedFunction.isBenchmarkExecutionDeclaration: Boolean
            get() = /*!symbol.isLocal && !(symbol.getContainingClassSymbol()?.isLocal ?: false) &&*/ hasAnnotation(koneBenchmarkExecutionDeclarationAnnotationClassId, context.session)
        context(context: CheckerContext)
        private val FirNamedFunctionSymbol.isBenchmarkExecutionDeclaration: Boolean
            get() = /*!isLocal && !(getContainingClassSymbol()?.isLocal ?: false) &&*/ hasAnnotation(koneBenchmarkExecutionDeclarationAnnotationClassId, context.session)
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
    }
    
    override val declarationCheckers: DeclarationCheckers get() = BenchmarksDeclarationCheckers
    override val expressionCheckers: ExpressionCheckers get() = BenchmarksExpressionCheckers
    
    object BenchmarksDeclarationCheckers : DeclarationCheckers() {
        override val namedFunctionCheckers: Set<FirNamedFunctionChecker> = setOf(
//            BenchmarkDeclarationMarkedNonGlobalFunctionChecker,
            BenchmarkDeclarationParametersChecker,
        )
        
        override val fileCheckers: Set<FirFileChecker> = setOf(
        )
    }
    
    object BenchmarksExpressionCheckers : ExpressionCheckers() {
        override val qualifiedAccessExpressionCheckers: Set<FirQualifiedAccessExpressionChecker> = setOf(
            SetupabilityInsideSetupChecker,
        )
        override val functionCallCheckers: Set<FirFunctionCallChecker> = setOf(
            SetupFunctionCallArgumentIsLambdaChecker,
        )
        override val propertyAccessExpressionCheckers: Set<FirPropertyAccessExpressionChecker> = setOf(
            BenchmarkDeclarationContextParameterAccessChecker,
        )
    }
    
    object BenchmarkDeclarationMarkedNonGlobalFunctionChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(declaration: FirNamedFunction) {
            if (!declaration.hasAnnotation(koneBenchmarkDeclarationAnnotationClassId, context.session)) return
//            if (declaration.symbol.isLocal /*|| declaration.symbol.getContainingClassSymbol()?.isLocal ?: false*/)
//                reporter.reportOn(
//                    source = declaration.source,
//                    factory = Errors.BENCHMARK_DECLARATION_CANNOT_BE_LOCAL_OR_MEMBER_LOCAL_CLASS,
//                    context = context,
//                )
        }
    }
    
    object BenchmarkDeclarationParametersChecker : FirNamedFunctionChecker(MppCheckerKind.Common) {
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(declaration: FirNamedFunction) {
            if (!declaration.isBenchmarkDeclaration) return
            
            val benchmarkConfigurationConeClassLikeType = context.session.symbolProvider
                .getClassLikeSymbolByClassId(koneBenchmarkDeclarationContextClassClassId)!!
                .constructStarProjectedType()
            
            val dispatchReceiver = declaration.dispatchReceiverType
            val contextParameters = declaration.contextParameters
            val receiverParameter = declaration.receiverParameter
            val valueParameters = declaration.valueParameters
            
            val benchmarkDeclarationContexts = buildList {
                contextParameters.filterTo(this) {
                    it.returnTypeRef.coneType.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session)
                }
                if (
                    receiverParameter?.typeRef?.coneType?.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session) ?: false
                ) add(receiverParameter)
                valueParameters.filterTo(this) {
                    it.returnTypeRef.coneType.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session)
                }
            }
            
            val numberOfBenchmarkDeclarationContexts = benchmarkDeclarationContexts.size +
                    if (dispatchReceiver?.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session) ?: false) 1 else 0
            
            if (numberOfBenchmarkDeclarationContexts > 1) {
                benchmarkDeclarationContexts.forEach {
                    reporter.reportOn(
                        source = it.source,
                        factory = Errors.BENCHMARK_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER,
//                        a = it.symbol,
                        context = context,
                    )
                }
                return
            }
            
            if (numberOfBenchmarkDeclarationContexts == 0) {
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
//            val expectedBenchmarkType = scope {
//                val benchmarkDeclarationContextExpanded = benchmarkDeclarationContext.fullyExpandedType()
//
//                // Case 1: the type *is* KoneBenchmarkDeclarationContext<A, B>
//                if (
//                    benchmarkDeclarationContextExpanded is ConeClassLikeType
//                    && benchmarkDeclarationContextExpanded.lookupTag.classId == koneBenchmarkDeclarationContextClassClassId
//                ) {
//                    return@scope benchmarkDeclarationContextExpanded.typeArguments.getOrNull(1)?.type
//                }
//
//                // Case 2: it's a class/interface that inherits from it
//                val classSymbol = benchmarkDeclarationContextExpanded.toRegularClassSymbol()!!
//
//                // Map the class's own type parameters to the use-site arguments
//                val substitutor = substitutorByMap(
//                    classSymbol.typeParameterSymbols
//                        .zip(benchmarkDeclarationContextExpanded.typeArguments.map { it.type ?: context.session.builtinTypes.nullableAnyType.coneType })
//                        .toMap(),
//                    context.session
//                )
//
//                @OptIn(SymbolInternals::class)
//                val superType = lookupSuperTypes(
//                    classSymbol.fir,
//                    lookupInterfaces = true,
//                    deep = true,
//                    useSiteSession = context.session,
//                    substituteTypes = true
//                )
//                    .first { it.fullyExpandedType().lookupTag.classId == koneBenchmarkDeclarationContextClassClassId }
//                    .fullyExpandedType()
//
//                val substituted = substitutor.substituteOrSelf(superType) as ConeClassLikeType
//
//                substituted.typeArguments[1].type ?: context.session.builtinTypes.nullableAnyType.coneType
//            }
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
    
    object BenchmarkDeclarationContextParameterAccessChecker : FirPropertyAccessExpressionChecker(MppCheckerKind.Common) {
        @OptIn(UnsafeCastFunction::class)
        context(context: CheckerContext, reporter: DiagnosticReporter)
        override fun check(expression: FirPropertyAccessExpression) {
            val calleeSymbol = expression.calleeReference.symbol ?: return
            val containingDeclarationSymbol: FirBasedSymbol<FirDeclaration>
            val calleeType: ConeKotlinType
            when (calleeSymbol) {
                is FirReceiverParameterSymbol -> {
                    containingDeclarationSymbol = calleeSymbol.containingDeclarationSymbol
                    calleeType = calleeSymbol.resolvedType
                }
                is FirValueParameterSymbol -> {
                    containingDeclarationSymbol = calleeSymbol.containingDeclarationSymbol
                    calleeType = calleeSymbol.resolvedReturnType
                }
                else -> return
            }
            val benchmarkConfigurationConeClassLikeType = context.session.symbolProvider
                .getClassLikeSymbolByClassId(koneBenchmarkDeclarationContextClassClassId)!!
                .defaultType()
            if (calleeType.isSubtypeOf(benchmarkConfigurationConeClassLikeType, context.session)) return
            if (containingDeclarationSymbol !is FirNamedFunctionSymbol) return
            if (!(containingDeclarationSymbol.isBenchmarkDeclaration || containingDeclarationSymbol.isBenchmarkExecutionDeclaration || containingDeclarationSymbol.isBenchmarkInjectable)) return
            if (context.containingElements.size < 3) return
            if (context.containingElements.asReversed()[1] !is FirArgumentList) return
            if (context.containingElements.asReversed()[2].safeAs<FirQualifiedAccessExpression>()?.calleeReference?.symbol.safeAs<FirCallableSymbol<*>>()?.isBenchmarkInjectable != false) return
            reporter.reportOn(
                source = expression.source,
                factory = Errors.BENCHMARK_DECLARATION_CONTEXT_PARAMETER_ACCESS,
                context = context,
            )
        }
    }
    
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
        val BENCHMARK_DECLARATION_CANNOT_BE_LOCAL_OR_MEMBER_LOCAL_CLASS by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_DECLARATION_NOT_ONLY_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val BENCHMARK_DECLARATION_WITHOUT_CONTEXT_PARAMETER by KtDiagnosticFactory0Delegate(
            severity = ERROR,
            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_NAME,
        )
//        val BENCHMARK_INCORRECT_RETURN_TYPE by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//            defaultPositioningStrategy = SourceElementPositioningStrategies.DECLARATION_RETURN_TYPE,
//        )
        val BENCHMARK_DECLARATION_CONTEXT_PARAMETER_ACCESS by KtDiagnosticFactory0Delegate(
            severity = ERROR,
        )
        val SETUP_FUNCTION_CALL_WITH_NON_LAMBDA_ARGUMENT by KtDiagnosticFactory1Delegate<FirFunctionCall>(
            severity = ERROR,
        )
        val NON_SETUPABLE_ACCESS_INSIDE_SETUP_BLOCK by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
            severity = ERROR,
        )
//        val BENCHMARK_CALL_INSIDE_BENCHMARK by KtDiagnosticFactory1Delegate<FirBasedSymbol<*>>(
//            severity = ERROR,
//        )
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
                    BENCHMARK_DECLARATION_CANNOT_BE_LOCAL_OR_MEMBER_LOCAL_CLASS,
                    "Benchmark declaration ('@KoneBenchmarkDeclaration'-annotated function) cannot be local or member of local class.",
                )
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
//                map.put(
//                    BENCHMARK_INCORRECT_RETURN_TYPE,
//                    "Benchmark ('@Benchmark'-annotated function) must have 'BenchmarkResult' as its return type.",
//                    FirDiagnosticRenderers.DECLARATION_NAME,
//                )
                map.put(
                    BENCHMARK_DECLARATION_CONTEXT_PARAMETER_ACCESS,
                    "Context parameter (parameter of type 'KoneBenchmarkDeclarationContext') of benchmark declaration ('@KoneBenchmarkDeclaration'-annotated function) must not be accessed inside the benchmark by not a injectable property or function ('@KoneBenchmarkInjectable'-annotated property or function).",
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
//                    BENCHMARK_CALL_INSIDE_BENCHMARK,
//                    "{0} must not be called inside benchmark ('@Benchmark'-annotated function) because it is benchmark itself.",
//                    FirDiagnosticRenderers.SYMBOL,
//                )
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