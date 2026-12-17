/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.assertions

import kotlinx.library.watchdog.IntentionallyOpen


/**
 * The scope in which assertions are executed.
 *
 * An assertion scope defines how assertion results are consumed. The default implementation
 * throws an [AssertionError] when an assertion fails. Custom implementations can define
 * different behaviour, such as collecting failures for soft assertions or adding
 * additional context to failure messages.
 *
 * This interface uses a DSL marker annotation ([AssertionScope.Dsl]) to prevent unwanted
 * implicit receivers in assertion lambdas, ensuring type safety and preventing
 * accidental calls to functions from other scopes.
 */
@IntentionallyOpen(reason = API_DESIGN)
@AssertionScope.Dsl
public interface AssertionScope {
    /**
     * Consumes an assertion result, typically by throwing an [AssertionError] if the assertion fails.
     *
     * Implementations of this interface define how assertion failures are handled.
     * The default companion object implementation throws an [AssertionError] with the assertion message and cause.
     *
     * @param assertionResult The assertion to consume, containing the failure message and optional cause.
     */
    // TODO: Make the method 'suspend' so that 'firmly { ... }' block will just throw the current coroutine out.
    public fun consumeAssertion(assertionResult: Assertion)
    
    /**
     * Default implementation of [AssertionScope] that throws an [AssertionError] when an assertion fails.
     *
     * This companion object serves as the default assertion scope for top-level assertion functions.
     */
    public companion object : AssertionScope {
        override fun consumeAssertion(assertionResult: Assertion) {
            throw AssertionError("Assertion failed:\n${assertionResult.message}", assertionResult.cause)
        }
    }
    
    /**
     * Represents the result of an assertion check.
     *
     * @param message The failure message describing what went wrong. This message is used to construct
     *   the error message when the assertion fails.
     * @param cause The throwable that caused the assertion to fail, if any. This is included as the
     *   cause of the thrown [AssertionError].
     */
    @WillBecomeValue
    public class Assertion(public val message: String, public val cause: Throwable? = null) {
        override fun toString(): String = "Assertion(message=$message, cause=$cause)"
        override fun equals(other: Any?): Boolean = other is Assertion && this.message == other.message && cause == other.cause
        override fun hashCode(): Int = message.hashCode() * 31 + cause.hashCode()
    }
    
    /**
     * DSL marker annotation to prevent unwanted implicit receivers in assertion lambdas.
     *
     * This annotation ensures that only explicitly imported or qualified functions are available
     * within assertion blocks, preventing accidental calls to functions from other scopes.
     */
    @DslMarker
    @Target(CLASS, ANNOTATION_CLASS, TYPE, TYPEALIAS)
    public annotation class Dsl
}

/**
 * Invokes the given assertion block with this [AssertionScope] as the context receiver.
 *
 * This operator allows for a more idiomatic syntax when using assertion scopes.
 *
 * @receiver The assertion scope that will be passed as the context receiver to the block.
 * @param block The assertion block to execute with this scope as the context receiver.
 */
public inline operator fun AssertionScope.invoke(block: context(AssertionScope) () -> Unit) {
    block(this)
}