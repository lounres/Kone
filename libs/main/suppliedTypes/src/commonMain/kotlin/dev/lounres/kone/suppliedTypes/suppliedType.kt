/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.suppliedTypes

import kotlinx.library.watchdog.IntentionallyExhaustive
import kotlinx.serialization.Serializable
import kotlin.reflect.KVariance


/**
 * Opt-in annotation for warning users against constructing [SuppliedType]s manually.
 * Manual creation is very error-prone.
 * Instead, there is a Kone's own `suppliedTypes` compiler plugin for automating the process.
 */
@Target(AnnotationTarget.CONSTRUCTOR)
@RequiresOptIn(
    message = "SuppliedType is not intended for manual instantiation. Use supplied types compiler plugin instead.",
    level = RequiresOptIn.Level.ERROR,
)
public annotation class DelicateSuppliedTypeConstructor

/**
 * Represents a fully defined type expression. Its instances are called "type suppliers".
 */
@IntentionallyExhaustive(reason = API_DESIGN)
@Serializable
public sealed interface SuppliedType {
    /**
     * Represents the supplied type in usual Kotlin style of a type using FQ names instead of short names.
     *
     * For example:
     * - `kotlin.collections.Map<*, out kotlin.String>` for `Map<*, String>`.
     * - `dynamic` for Kotlin/JS dynamic type.
     */
    override fun toString(): String
    
    /**
     * Checks if other object is [SuppliedType] as well and returns `true` iff they describe equal type suppliers.
     */
    override fun equals(other: Any?): Boolean
    
    /**
     * Represents a regular type expression that is a classifier (class or interface) with type arguments.
     *
     * For now, this class's instances can be made only manually.
     * It is planned to make Kotlin compiler plugin that creates them automatically.
     *
     * @param fullyQualifiedName It is a fully qualified name of the classifier.
     * @param typeArguments It is a list of type arguments that are projections of other type suppliers.
     * @param isNullable Defines if the type supplier describes nullable type.
     */
    @Serializable
    public class Regular @DelicateSuppliedTypeConstructor constructor(
        public val fullyQualifiedName: String,
        public val typeArguments: List<SuppliedProjection>,
        public val isNullable: Boolean,
    ) : SuppliedType {
        /**
         * Represents the supplied type in usual Kotlin style of a type using FQ names instead of short names.
         *
         * For example:
         * - `kotlin.collections.Map<*, out kotlin.String>` for `Map<*, String>`.
         */
        override fun toString(): String =
            "$fullyQualifiedName${
                if (typeArguments.isEmpty()) ""
                else "<${typeArguments.joinToString(separator = ", ")}>"
            }${if (isNullable) "?" else ""}"
        /**
         * Checks if other object is [SuppliedType] as well and returns `true` iff they describe equal type suppliers.
         *
         * Specifically for [SuppliedType.Regular][Regular], it checks if:
         * - the [other] instance is [SuppliedType.Regular][Regular] as well,
         * - checks that this and [other] regular supplier describe the same type, i.e.:
         *     - they have equal FQ names of base class (see [fullyQualifiedName]),
         *     - they have equal type arguments (see [typeArguments]), and
         *     - they have equal nullability (see [isNullable]).
         *
         * It satisfies all conditions of [Any.equals].
         */
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Regular) return false
            
            if (fullyQualifiedName != other.fullyQualifiedName) return false
            if (typeArguments != other.typeArguments) return false
            if (isNullable != other.isNullable) return false
            return true
        }
        override fun hashCode(): Int = (fullyQualifiedName.hashCode() * 31 + typeArguments.hashCode()) * 31 + isNullable.hashCode()
    }
    
    /**
     * Represents dynamic type expression.
     */
    @Serializable
    public data object Dynamic : SuppliedType {
        /**
         * Represents the supplied type in usual Kotlin style of a type using FQ names instead of short names.
         *
         * Always returns `dynamic`.
         */
        override fun toString(): String = "dynamic"
    }
}

/**
 * Represents a type expression projection used as an argument for functions' and classifiers' type arguments.
 */
@IntentionallyExhaustive(reason = API_DESIGN)
@Serializable
public sealed interface SuppliedProjection {
    /**
     * Represents the supplied type projection used in arguments of [SuppliedType.Regular]
     * in usual Kotlin style of a type using FQ names instead of short names.
     *
     * For example:
     * - `*` for star projection.
     * - `out kotlin.String` for `out String`.
     */
    override fun toString(): String
    
    /**
     * Represents a regular type expression projection that is a type supplier with defined variance.
     *
     * For now, this class's instances can be made only manually.
     * It is planned to make Kotlin compiler plugin that creates them automatically.
     *
     * @param variance is a variance of the type supplier.
     * @param type ia a backing type supplier.
     */
    @Serializable
    @WillBecomeValue
    public class Regular(public val variance: KVariance, public val type: SuppliedType) : SuppliedProjection {
        /**
         * Represents the supplied type projection used in arguments of [SuppliedType.Regular]
         * in usual Kotlin style of a type using FQ names instead of short names.
         *
         * For example:
         * - `out kotlin.String` for `out String`.
         */
        override fun toString(): String =
            "${
                when (variance) {
                    KVariance.INVARIANT -> ""
                    KVariance.IN -> "in "
                    KVariance.OUT -> "out "
                }
            }$type"
        
        /**
         * Checks if other object is [SuppliedProjection] as well and returns `true` iff they describe equal type suppliers.
         *
         * Specifically for [SuppliedProjection.Regular][Regular], it checks if:
         * - the [other] instance is [SuppliedProjection.Regular][Regular] as well,
         * - checks that this and [other] regular supplier describe the same type, i.e.:
         *     - they have equal variance (see [variance]),
         *     - they have equal type (see [type]).
         *
         * It satisfies all conditions of [Any.equals].
         */
        override fun equals(other: Any?): Boolean = other is Regular && variance == other.variance && type == other.type
        
        override fun hashCode(): Int = variance.hashCode() * 31 + type.hashCode()
    }
    
    /**
     * Represents star projection.
     */
    @Serializable
    public data object Star : SuppliedProjection {
        /**
         * Represents the supplied type projection used in arguments of [SuppliedType.Regular]
         * in usual Kotlin style of a type using FQ names instead of short names.
         *
         * Always returns `*`.
         */
        override fun toString(): String = "*"
    }
}