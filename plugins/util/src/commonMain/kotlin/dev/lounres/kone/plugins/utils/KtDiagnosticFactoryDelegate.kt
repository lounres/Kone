/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.utils

import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString
import org.jetbrains.kotlin.diagnostics.AbstractSourceElementPositioningStrategy
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactory0
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactory1
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactory2
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactory3
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactory4
import org.jetbrains.kotlin.diagnostics.KtDiagnosticsContainer
import org.jetbrains.kotlin.diagnostics.Severity
import org.jetbrains.kotlin.diagnostics.SourceElementPositioningStrategies
import org.jetbrains.kotlin.psi.KtElement
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KClass
import kotlin.reflect.KProperty


/**
 * Simple delegate provider that constructs [KtDiagnosticFactory0]
 * capturing the name of a variable and [KtDiagnosticsContainer] receiver
 * to pass the name and [KtDiagnosticsContainer.getRendererFactory] of the receiver
 * to the [KtDiagnosticFactory0] constructor.
 *
 * Standard usage is like the following:
 * ```
 * object Diagnostics : KtDiagnosticsContainer() {
 *     // The diagnostics:
 *
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC by KtDiagnosticFactory0Delegate(
 *         severity = ERROR,
 *     )
 *     // Or similarly with the same effect:
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER by KtDiagnosticFactory0Delegate.ERROR()
 *
 *     // Other diagnostics...
 *
 *     override fun getRendererFactory(): BaseDiagnosticRendererFactory = DefaultMessages
 *
 *     object DefaultMessages : BaseDiagnosticRendererFactory() {
 *         override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("KONE_BENCHMARKS_DECLARATIVE") { map ->
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC,
 *                 "My lovely diagnostic messaage...",
 *             )
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER,
 *                 "My simpler lovely diagnostic messaage...",
 *             )
 *         }
 *     }
 * }
 * ```
 */
@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory0Delegate(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
    /**
     * Generates delegate for providing [KtDiagnosticFactory0] instance.
     * See [KtDiagnosticFactory0Delegate] for more details.
     */
    public operator fun provideDelegate(thisRef: KtDiagnosticsContainer, property: KProperty<*>): ReadOnlyProperty<Any?, KtDiagnosticFactory0> {
        val factory = KtDiagnosticFactory0(
            name = property.name,
            severity = severity,
            defaultPositioningStrategy = defaultPositioningStrategy,
            psiType = psiType,
            rendererFactory = thisRef.getRendererFactory()
        )
        return ReadOnlyProperty { _, _ -> factory }
    }
    
    /**
     * Companion object for [KtDiagnosticFactory0Delegate] class providing class-associated functionality.
     */
    @Suppress("FunctionName")
    public companion object {
        /**
         * Creates [KtDiagnosticFactory0Delegate] with [Severity.ERROR] as its severity.
         * See [KtDiagnosticFactory0Delegate] for more details.
         */
        public fun ERROR(): KtDiagnosticFactory0Delegate = KtDiagnosticFactory0Delegate(severity = Severity.ERROR)
        /**
         * Creates [KtDiagnosticFactory0Delegate] with [Severity.WARNING] as its severity.
         * See [KtDiagnosticFactory0Delegate] for more details.
         */
        public fun WARNING(): KtDiagnosticFactory0Delegate = KtDiagnosticFactory0Delegate(severity = Severity.WARNING)
    }
}

/**
 * Simple delegate provider that constructs [KtDiagnosticFactory1]
 * capturing the name of a variable and [KtDiagnosticsContainer] receiver
 * to pass the name and [KtDiagnosticsContainer.getRendererFactory] of the receiver
 * to the [KtDiagnosticFactory1] constructor.
 *
 * In contrast to [KtDiagnosticFactory0Delegate], the diagnostics created by the delegate
 * have one argument whose type is specified by the type parameter [A] of the delegate.
 * The argument can be accessed in a rendering message as `{0}`.
 *
 * Standard usage is like the following:
 * ```
 * object Diagnostics : KtDiagnosticsContainer() {
 *     // The diagnostics:
 *
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC by KtDiagnosticFactory1Delegate<...>(
 *         severity = ERROR,
 *     )
 *     // Or similarly with the same effect:
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER by KtDiagnosticFactory1Delegate.ERROR<...>()
 *
 *     // Other diagnostics...
 *
 *     override fun getRendererFactory(): BaseDiagnosticRendererFactory = DefaultMessages
 *
 *     object DefaultMessages : BaseDiagnosticRendererFactory() {
 *         override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("KONE_BENCHMARKS_DECLARATIVE") { map ->
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC,
 *                 "My lovely diagnostic message about {0}...",
 *             )
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER,
 *                 "My simpler lovely diagnostic message about {0}...",
 *             )
 *         }
 *     }
 * }
 * ```
 */
@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory1Delegate<A>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
    /**
     * Generates delegate for providing [KtDiagnosticFactory1] instance.
     * See [KtDiagnosticFactory1Delegate] for more details.
     */
    public operator fun provideDelegate(thisRef: KtDiagnosticsContainer, property: KProperty<*>): ReadOnlyProperty<Any?, KtDiagnosticFactory1<A>> {
        val factory = KtDiagnosticFactory1<A>(
            name = property.name,
            severity = severity,
            defaultPositioningStrategy = defaultPositioningStrategy,
            psiType = psiType,
            rendererFactory = thisRef.getRendererFactory()
        )
        return ReadOnlyProperty { _, _ -> factory }
    }
    
    /**
     * Companion object for [KtDiagnosticFactory1Delegate] class providing class-associated functionality.
     */
    @Suppress("FunctionName")
    public companion object {
        /**
         * Creates [KtDiagnosticFactory1Delegate] with [Severity.ERROR] as its severity.
         * See [KtDiagnosticFactory1Delegate] for more details.
         */
        public fun <A> ERROR(): KtDiagnosticFactory1Delegate<A> = KtDiagnosticFactory1Delegate(severity = Severity.ERROR)
        /**
         * Creates [KtDiagnosticFactory1Delegate] with [Severity.WARNING] as its severity.
         * See [KtDiagnosticFactory1Delegate] for more details.
         */
        public fun <A> WARNING(): KtDiagnosticFactory1Delegate<A> = KtDiagnosticFactory1Delegate(severity = Severity.WARNING)
    }
}

/**
 * Simple delegate provider that constructs [KtDiagnosticFactory2]
 * capturing the name of a variable and [KtDiagnosticsContainer] receiver
 * to pass the name and [KtDiagnosticsContainer.getRendererFactory] of the receiver
 * to the [KtDiagnosticFactory2] constructor.
 *
 * In contrast to [KtDiagnosticFactory0Delegate], the diagnostics created by the delegate
 * have two arguments whose types are specified by the type parameters [A] and [B] of the delegate.
 * The arguments can be accessed in a rendering message as `{0}` and `{1}` respectively.
 *
 * Standard usage is like the following:
 * ```
 * object Diagnostics : KtDiagnosticsContainer() {
 *     // The diagnostics:
 *
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC by KtDiagnosticFactory2Delegate<...>(
 *         severity = ERROR,
 *     )
 *     // Or similarly with the same effect:
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER by KtDiagnosticFactory2Delegate.ERROR<...>()
 *
 *     // Other diagnostics...
 *
 *     override fun getRendererFactory(): BaseDiagnosticRendererFactory = DefaultMessages
 *
 *     object DefaultMessages : BaseDiagnosticRendererFactory() {
 *         override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("KONE_BENCHMARKS_DECLARATIVE") { map ->
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC,
 *                 "My lovely diagnostic message about {0} and {1}...",
 *             )
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER,
 *                 "My simpler lovely diagnostic message about {0} and {1}...",
 *             )
 *         }
 *     }
 * }
 * ```
 */
@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory2Delegate<A, B>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
    /**
     * Generates delegate for providing [KtDiagnosticFactory2] instance.
     * See [KtDiagnosticFactory2Delegate] for more details.
     */
    public operator fun provideDelegate(thisRef: KtDiagnosticsContainer, property: KProperty<*>): ReadOnlyProperty<Any?, KtDiagnosticFactory2<A, B>> {
        val factory = KtDiagnosticFactory2<A, B>(
            name = property.name,
            severity = severity,
            defaultPositioningStrategy = defaultPositioningStrategy,
            psiType = psiType,
            rendererFactory = thisRef.getRendererFactory()
        )
        return ReadOnlyProperty { _, _ -> factory }
    }
    
    /**
     * Companion object for [KtDiagnosticFactory2Delegate] class providing class-associated functionality.
     */
    @Suppress("FunctionName")
    public companion object {
        /**
         * Creates [KtDiagnosticFactory2Delegate] with [Severity.ERROR] as its severity.
         * See [KtDiagnosticFactory2Delegate] for more details.
         */
        public fun <A, B> ERROR(): KtDiagnosticFactory2Delegate<A, B> = KtDiagnosticFactory2Delegate(severity = Severity.ERROR)
        /**
         * Creates [KtDiagnosticFactory2Delegate] with [Severity.WARNING] as its severity.
         * See [KtDiagnosticFactory2Delegate] for more details.
         */
        public fun <A, B> WARNING(): KtDiagnosticFactory2Delegate<A, B> = KtDiagnosticFactory2Delegate(severity = Severity.WARNING)
    }
}

/**
 * Simple delegate provider that constructs [KtDiagnosticFactory3]
 * capturing the name of a variable and [KtDiagnosticsContainer] receiver
 * to pass the name and [KtDiagnosticsContainer.getRendererFactory] of the receiver
 * to the [KtDiagnosticFactory3] constructor.
 *
 * In contrast to [KtDiagnosticFactory0Delegate], the diagnostics created by the delegate
 * have three arguments whose types are specified by the type parameters [A], [B], and [C] of the delegate.
 * The arguments can be accessed in a rendering message as `{0}`, `{1}`, and `{2}` respectively.
 *
 * Standard usage is like the following:
 * ```
 * object Diagnostics : KtDiagnosticsContainer() {
 *     // The diagnostics:
 *
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC by KtDiagnosticFactory3Delegate<...>(
 *         severity = ERROR,
 *     )
 *     // Or similarly with the same effect:
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER by KtDiagnosticFactory3Delegate.ERROR<...>()
 *
 *     // Other diagnostics...
 *
 *     override fun getRendererFactory(): BaseDiagnosticRendererFactory = DefaultMessages
 *
 *     object DefaultMessages : BaseDiagnosticRendererFactory() {
 *         override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("KONE_BENCHMARKS_DECLARATIVE") { map ->
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC,
 *                 "My lovely diagnostic message about {0}, {1}, and {2}...",
 *             )
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER,
 *                 "My simpler lovely diagnostic message about {0}, {1}, and {2}...",
 *             )
 *         }
 *     }
 * }
 * ```
 */
@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory3Delegate<A, B, C>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
    /**
     * Generates delegate for providing [KtDiagnosticFactory3] instance.
     * See [KtDiagnosticFactory3Delegate] for more details.
     */
    public operator fun provideDelegate(thisRef: KtDiagnosticsContainer, property: KProperty<*>): ReadOnlyProperty<Any?, KtDiagnosticFactory3<A, B, C>> {
        val factory = KtDiagnosticFactory3<A, B, C>(
            name = property.name,
            severity = severity,
            defaultPositioningStrategy = defaultPositioningStrategy,
            psiType = psiType,
            rendererFactory = thisRef.getRendererFactory()
        )
        return ReadOnlyProperty { _, _ -> factory }
    }
    
    /**
     * Companion object for [KtDiagnosticFactory3Delegate] class providing class-associated functionality.
     */
    @Suppress("FunctionName")
    public companion object {
        /**
         * Creates [KtDiagnosticFactory3Delegate] with [Severity.ERROR] as its severity.
         * See [KtDiagnosticFactory3Delegate] for more details.
         */
        public fun <A, B, C> ERROR(): KtDiagnosticFactory3Delegate<A, B, C> = KtDiagnosticFactory3Delegate(severity = Severity.ERROR)
        /**
         * Creates [KtDiagnosticFactory3Delegate] with [Severity.WARNING] as its severity.
         * See [KtDiagnosticFactory3Delegate] for more details.
         */
        public fun <A, B, C> WARNING(): KtDiagnosticFactory3Delegate<A, B, C> = KtDiagnosticFactory3Delegate(severity = Severity.WARNING)
    }
}

/**
 * Simple delegate provider that constructs [KtDiagnosticFactory4]
 * capturing the name of a variable and [KtDiagnosticsContainer] receiver
 * to pass the name and [KtDiagnosticsContainer.getRendererFactory] of the receiver
 * to the [KtDiagnosticFactory4] constructor.
 *
 * In contrast to [KtDiagnosticFactory0Delegate], the diagnostics created by the delegate
 * have four arguments whose types are specified by the type parameters [A], [B], [C], and [D] of the delegate.
 * The arguments can be accessed in a rendering message as `{0}`, `{1}`, `{2}`, and `{3}` respectively.
 *
 * Standard usage is like the following:
 * ```
 * object Diagnostics : KtDiagnosticsContainer() {
 *     // The diagnostics:
 *
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC by KtDiagnosticFactory4Delegate<...>(
 *         severity = ERROR,
 *     )
 *     // Or similarly with the same effect:
 *     // The name of the property will be used as a name of the diagnostic.
 *     val MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER by KtDiagnosticFactory4Delegate.ERROR<...>()
 *
 *     // Other diagnostics...
 *
 *     override fun getRendererFactory(): BaseDiagnosticRendererFactory = DefaultMessages
 *
 *     object DefaultMessages : BaseDiagnosticRendererFactory() {
 *         override val MAP: KtDiagnosticFactoryToRendererMap by KtDiagnosticFactoryToRendererMap("KONE_BENCHMARKS_DECLARATIVE") { map ->
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC,
 *                 "My lovely diagnostic message about {0}, {1}, {2}, and {3}...",
 *             )
 *             map.put(
 *                 MY_LOVELY_DIAGNOSTIC_BUT_SIMPLER,
 *                 "My simpler lovely diagnostic message about {0}, {1}, {2}, and {3}...",
 *             )
 *         }
 *     }
 * }
 * ```
 */
@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory4Delegate<A, B, C, D>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
    /**
     * Generates delegate for providing [KtDiagnosticFactory4] instance.
     * See [KtDiagnosticFactory4Delegate] for more details.
     */
    public operator fun provideDelegate(thisRef: KtDiagnosticsContainer, property: KProperty<*>): ReadOnlyProperty<Any?, KtDiagnosticFactory4<A, B, C, D>> {
        val factory = KtDiagnosticFactory4<A, B, C, D>(
            name = property.name,
            severity = severity,
            defaultPositioningStrategy = defaultPositioningStrategy,
            psiType = psiType,
            rendererFactory = thisRef.getRendererFactory()
        )
        return ReadOnlyProperty { _, _ -> factory }
    }
    
    /**
     * Companion object for [KtDiagnosticFactory4Delegate] class providing class-associated functionality.
     */
    @Suppress("FunctionName")
    public companion object {
        /**
         * Creates [KtDiagnosticFactory4Delegate] with [Severity.ERROR] as its severity.
         * See [KtDiagnosticFactory4Delegate] for more details.
         */
        public fun <A, B, C, D> ERROR(): KtDiagnosticFactory4Delegate<A, B, C, D> = KtDiagnosticFactory4Delegate(severity = Severity.ERROR)
        /**
         * Creates [KtDiagnosticFactory4Delegate] with [Severity.WARNING] as its severity.
         * See [KtDiagnosticFactory4Delegate] for more details.
         */
        public fun <A, B, C, D> WARNING(): KtDiagnosticFactory4Delegate<A, B, C, D> = KtDiagnosticFactory4Delegate(severity = Severity.WARNING)
    }
}
