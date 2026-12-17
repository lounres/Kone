/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.registry

import dev.lounres.kone.registry.internal.EmptyIterator
import dev.lounres.kone.registry.internal.RegistryKeyMapWrapper
import kotlinx.library.watchdog.IntentionallyOpen
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract


/**
 * Represents a registration of an implied key with its mapping function.
 * 
 * @param key The [RegistryKey] that can be implied.
 * @param mapping A function that computes the value for the implied key from the source value.
 * @param I The type of the source value from which implied values are derived.
 * @param T The type of the value that the implied key will produce.
 */
@WillBecomeValue
public class ImplicationRegistration<in I, T>(
    public val key: RegistryKey<T>,
    public val mapping: (I) -> T,
) {
    override fun toString(): String = "ImplicationRegistration(key=$key, mapping=$mapping)"
    override fun equals(other: Any?): Boolean = other is ImplicationRegistration<*, *> && other.key == key && other.mapping == mapping
    override fun hashCode(): Int = key.hashCode() * 31 + mapping.hashCode()
}

/**
 * Exception class for cases when [ImpliedKeysRegistry.get] implementation cannot find the registryKey.
 */
public class NoRegisteredImplicationForSuchRegistryKeyException : IllegalArgumentException {
    /**
     * [NoRegisteredImplicationForSuchRegistryKeyException] constructor without arguments.
     */
    public constructor() : super()
    /**
     * [NoRegisteredImplicationForSuchRegistryKeyException] constructor with [message] parameter.
     *
     * @param message The message of the exception.
     */
    public constructor(message: String?) : super(message)
    /**
     * [NoRegisteredImplicationForSuchRegistryKeyException] constructor with [cause] parameter.
     *
     * @param cause The cause of the exception.
     */
    public constructor(cause: Throwable?) : super(cause)
    /**
     * [NoRegisteredImplicationForSuchRegistryKeyException] constructor with [message] and [cause] parameters.
     *
     * @param message The message of the exception.
     * @param cause The cause of the exception.
     */
    public constructor(message: String?, cause: Throwable?) : super(message, cause)
}

/**
 * A registry that stores keys that can be implied from other keys, along with their mapping functions.
 * 
 * This allows defining relationships between keys where the presence of one key implies
 * the presence of other keys, with values computed from the source value.
 * 
 * @param I The type of the source value from which implied keys can be derived.
 */
@IntentionallyOpen(reason = API_DESIGN)
public interface ImpliedKeysRegistry<in I> : Iterable<ImplicationRegistration<I, *>> {
    /**
     * Checks if this registry contains the specified key.
     * 
     * @param registryKey The [RegistryKey] to check for presence.
     * @return `true` if the [registryKey] is registered as an implied key, `false` otherwise.
     */
    public operator fun contains(registryKey: RegistryKey<*>): Boolean
    
    /**
     * Gets the mapping function for the specified key.
     * 
     * @param registryKey The [RegistryKey] to get the mapping function for.
     * @return A function that computes the value for the implied key from the source value of type [I].
     * @throws NoRegisteredImplicationForSuchRegistryKeyException if the [registryKey] is not present in this registry.
     */
    public operator fun <T> get(registryKey: RegistryKey<out T>): (I) -> T
    
    /**
     * An empty implied keys registry that contains no implied keys.
     */
    public object Empty : ImpliedKeysRegistry<Any?> {
        override fun contains(registryKey: RegistryKey<*>): Boolean = false
        override fun <T> get(registryKey: RegistryKey<out T>): (Any?) -> T {
            throw NoRegisteredImplicationForSuchRegistryKeyException("Key $registryKey is not registered in the empty registry.")
        }
        override fun iterator(): Iterator<ImplicationRegistration<Any?, *>> = EmptyIterator
    }
}

/**
 * Creates a new [ImpliedKeysRegistry] using the builder pattern.
 * 
 * @param I The type of the source value from which implied keys can be derived.
 * @param builder A lambda that configures the [ImpliedKeysRegistryBuilder].
 * @return A new [ImpliedKeysRegistry] configured according to the [builder].
 */
public inline fun <I> ImpliedKeysRegistry(builder: ImpliedKeysRegistryBuilder<I>.() -> Unit): ImpliedKeysRegistry<I> {
    contract {
        callsInPlace(builder, InvocationKind.EXACTLY_ONCE)
    }
    return ImpliedKeysRegistryBuilder<I>().apply(builder)
}

/**
 * Builder for creating [ImpliedKeysRegistry] instances.
 * 
 * This builder allows adding implied keys with their mapping functions through a fluent API.
 * 
 * @param I The type of the source value from which implied keys can be derived.
 */
@Suppress("UNCHECKED_CAST")
public class ImpliedKeysRegistryBuilder<I> @PublishedApi internal constructor() : ImpliedKeysRegistry<I> {
    /**
     * The [MutableMap] instance that backs the implementation.
     * Stores `registryKey -> implication` pairs in `RegistryKeyMapWrapper(registryKey) -> implication` way.
     */
    private var content: MutableMap<RegistryKeyMapWrapper<*>, (I) -> Any?> = mutableMapOf()
    
    override operator fun contains(registryKey: RegistryKey<*>): Boolean {
        val content = content /*?: error(NO_CONTENT_MESSAGE)*/
        return RegistryKeyMapWrapper(registryKey) in content
    }
    override operator fun <T> get(registryKey: RegistryKey<out T>): (I) -> T {
        val content = content /*?: error(NO_CONTENT_MESSAGE)*/
        return content[RegistryKeyMapWrapper(registryKey)] as (I) -> T
    }
    
    override fun iterator(): Iterator<ImplicationRegistration<I, *>> {
        val content = content /*?: error(NO_CONTENT_MESSAGE)*/
        return content.entries.map { (val key, val mapping = value) -> ImplicationRegistration(key.key as RegistryKey<Any?>, mapping) }.iterator()
    }
    
    /**
     * Adds an implied key with a custom mapping function.
     * 
     * @receiver The [RegistryKey] to register as an implied key.
     * @param T The type of the value that the implied key will produce.
     * @param value A function that computes the value for this implied key from the source value of type [I].
     */
    public infix fun <T> RegistryKey<in T>.implies(value: (I) -> T) {
        val content = content /*?: error(NO_CONTENT_MESSAGE)*/
        content[RegistryKeyMapWrapper(this)] = value
    }
    
    /**
     * Adds an implied key that maps directly to the source value.
     * 
     * This is a convenience method for the common case where the implied key should have
     * the same value as the source value (cast to the appropriate type). It is equivalent to:
     * ```kotlin
     * this implies { it }
     * ```
     * 
     * @receiver The [RegistryKey] of type [I] to register as an implied key with identity mapping.
     */
    public fun RegistryKey<in I>.impliesSame() {
        val content = content /*?: error(NO_CONTENT_MESSAGE)*/
        content[RegistryKeyMapWrapper(this)] = { it }
    }

    override fun toString(): String = content.entries.joinToString(prefix = "{", postfix = "}", separator = ", ") { (key, value) -> "${key.key}=$value" }
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = content.hashCode()

    /**
     * Companion object for [ImpliedKeysRegistryBuilder] interfaces providing interface-associated functions.
     */
    public companion object {
        /**
         * Default error message for operations on finalized [ImpliedKeysRegistryBuilder].
         *
         * Currently, [ImpliedKeysRegistryBuilder] is not finalizable, so the key is useless.
         */
        private const val NO_CONTENT_MESSAGE = "The implied keys registry builder is already finalized. Apply the operation to the built result."
    }
}