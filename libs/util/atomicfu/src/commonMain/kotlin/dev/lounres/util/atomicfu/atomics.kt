/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.util.atomicfu

import kotlinx.atomicfu.locks.ReentrantLock
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlinx.atomicfu.locks.withLock as originalWithLock


/**
 * Wrapper around original `withLock` method.
 * Runs the [block] under lock on [this] [ReentrantLock].
 *
 * It is made just to provide contracts.
 */
@Suppress("WRONG_INVOCATION_KIND")
public inline fun <Result> ReentrantLock.withLock(block: () -> Result): Result {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
        returnsResultOf(block)
    }
    return originalWithLock { block() }
}