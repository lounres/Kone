/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

@file:Suppress("unused")

package dev.lounres.kone.suppliedTypes


/**
 * Represents an exception that is thrown in general cases related to supplied types compiler plugin.
 */
private class SuppliedTypesPluginException(message: String? = null, reason: Throwable? = null) : IllegalStateException(message, reason)

/**
 * Throws [SuppliedTypesPluginException].
 * Used in supplied types runtime declarations.
 */
@PublishedApi
internal fun suppliedTypesPluginExceptionForRuntimeDeclarations(): Nothing = throw SuppliedTypesPluginException(suppliedTypesPluginExceptionForRuntimeDeclarationsMessage)

/**
 * Throws [SuppliedTypesPluginException] with provided [message] and [reason].
 * Used in supplied types compiler-generated code.
 */
@Deprecated(message = internalsDeprecationAnnotationMessage, level = HIDDEN)
public fun suppliedTypesPluginExceptionForPluginMachinery(message: String? = null, reason: Throwable? = null): Nothing = throw SuppliedTypesPluginException(message, reason)

/**
 * Marker annotation for compiler-generated entities:
 * generated clones of suppliable function and generated parameters of the clones.
 */
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.VALUE_PARAMETER,
)
@Retention(AnnotationRetention.BINARY)
internal annotation class SupplianceProvided

/**
 * Singleton for stub parameters of generated clones of suppliable functions.
 *
 * When suppliable function has no type parameters to supply,
 * its clone must have a stub parameter to avoid signature clashes.
 * So compiler generates a stub parameters of this type and uses the singleton as an argument of the parameters.
 */
@Deprecated(message = internalsDeprecationAnnotationMessage, level = HIDDEN)
public object NoSuppliedTypeParameterInClassStub

/**
 * Represents an exception that is thrown when there is a problem with initialization of suppliable class's supplied types storage property.
 */
@Deprecated(message = internalsDeprecationAnnotationMessage, level = HIDDEN)
public class SuppliedTypesStorageInitializationException(message: String? = null, reason: Throwable? = null) : IllegalStateException(message, reason)

/**
 * Default message for `SuppliedTypesStorageInitializationException`
 * for cases when suppliable class's supplied types storage property is accessed before initialized.
 */
@Deprecated(message = internalsDeprecationAnnotationMessage, level = HIDDEN)
public const val suppliedTypesStorageDelegateInitializationExceptionForGetter: String = "Supplied types storage is not yet initialized."

/**
 * Default message for `SuppliedTypesStorageInitializationException`
 * for cases when suppliable class's supplied types storage property is initialized again.
 */
@Deprecated(message = internalsDeprecationAnnotationMessage, level = HIDDEN)
public const val suppliedTypesStorageDelegateInitializationExceptionForSetter: String = "Supplied types storage is already initialized."