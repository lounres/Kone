/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.deque.implementations


/**
 * Creates [KoneArrayFixedCapacityCircularDeque] of provided [capacity].
 */
public fun <Element> KoneArrayFixedCapacityCircularDeque(capacity: UInt): KoneArrayFixedCapacityCircularDeque<Element> =
    KoneArrayFixedCapacityCircularDeque(
        size = 0u,
        capacity = capacity,
    )