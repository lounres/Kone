/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.assertions

import kotlin.jvm.JvmName


/**
 * Exception that is a container for [AssertionScope.Assertion].
 * Used in [firmly] by assertions to stop execution of "firm" block
 * and propagate assertion to parent [AssertionScope].
 */
@PublishedApi
internal class FirmAssertionError(val assertionResult: AssertionScope.Assertion) : Throwable()

/**
 * Executes the given assertion [block] in a "firm" mode,
 * stoping the [block] execution after encountering the first assertion failure and reporting only this failure.
 *
 * In firm mode, each individual assertion failure within the block immediately throws an exception.
 * And the block is stopped at the same moment.
 * This is useful when you want to check to stop at some critical condition without need to continue the assertion block.
 *
 * The failure assertion propagated to parent [AssertionScope] as-is.
 *
 * @receiver The assertion scope that will receive the propagated failure report.
 * @param block The assertion block to execute in firm mode.
 *   Only the first assertion failure within this block is collected and reported.
 */
public inline fun AssertionScope.firmly(block: context(AssertionScope) () -> Unit) {
    val softAssertionScope = object : AssertionScope {
        override fun consumeAssertion(assertionResult: AssertionScope.Assertion) {
            throw FirmAssertionError(assertionResult)
        }
    }
    try {
        block(softAssertionScope)
    } catch (e: FirmAssertionError) {
        this.consumeAssertion(
            AssertionScope.Assertion(
                message = e.assertionResult.message,
                cause = e.assertionResult.cause?.apply { addSuppressed(e) } ?: e,
            )
        )
    }
}

/**
 * Executes the given assertion [block] in a "firm" mode,
 * stoping the [block] execution after encountering the first assertion failure and reporting only this failure.
 *
 * In firm mode, each individual assertion failure within the block immediately throws an exception.
 * And the block is stopped at the same moment.
 * This is useful when you want to check to stop at some critical condition without need to continue the assertion block.
 *
 * The failure assertion propagated to parent [AssertionScope] as-is.
 *
 * @receiver The assertion scope that will receive the propagated failure report.
 * @param block The assertion block to execute in firm mode.
 *   Only the first assertion failure within this block is collected and reported.
 * @see AssertionScope.firmly
 */
@JvmName("softlyContextual")
context(assertionScope: AssertionScope)
public inline fun firmly(block: context(AssertionScope) () -> Unit) {
    assertionScope.firmly(block)
}