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

@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory1Delegate<A>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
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
        public fun <A> ERROR(): KtDiagnosticFactory1Delegate<A> = KtDiagnosticFactory1Delegate(severity = Severity.ERROR)
        public fun <A> WARNING(): KtDiagnosticFactory1Delegate<A> = KtDiagnosticFactory1Delegate(severity = Severity.WARNING)
    }
}

@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory2Delegate<A, B>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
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
        public fun <A, B> ERROR(): KtDiagnosticFactory2Delegate<A, B> = KtDiagnosticFactory2Delegate(severity = Severity.ERROR)
        public fun <A, B> WARNING(): KtDiagnosticFactory2Delegate<A, B> = KtDiagnosticFactory2Delegate(severity = Severity.WARNING)
    }
}

@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory3Delegate<A, B, C>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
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
    public companion object {
        public fun <A, B, C> ERROR(): KtDiagnosticFactory3Delegate<A, B, C> = KtDiagnosticFactory3Delegate(severity = Severity.ERROR)
        public fun <A, B, C> WARNING(): KtDiagnosticFactory3Delegate<A, B, C> = KtDiagnosticFactory3Delegate(severity = Severity.WARNING)
    }
}

@IntentionallyWithoutEqualsHashCodeOrToString(reason = API_DESIGN)
public class KtDiagnosticFactory4Delegate<A, B, C, D>(
    private val severity: Severity,
    private val defaultPositioningStrategy: AbstractSourceElementPositioningStrategy = SourceElementPositioningStrategies.DEFAULT,
    private val psiType: KClass<*> = KtElement::class,
) {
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
        public fun <A, B, C, D> ERROR(): KtDiagnosticFactory4Delegate<A, B, C, D> = KtDiagnosticFactory4Delegate(severity = Severity.ERROR)
        public fun <A, B, C, D> WARNING(): KtDiagnosticFactory4Delegate<A, B, C, D> = KtDiagnosticFactory4Delegate(severity = Severity.WARNING)
    }
}