/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.registry

import dev.lounres.kone.relations.Equality
import dev.lounres.kone.relations.Hashing


/**
 * [Equality] implementation that compares [RegistryKey]s the way they are compared in [Registry].
 */
private object RegistryKeyEquality : Equality<RegistryKey<*>> {
    override fun RegistryKey<*>.equalsTo(other: RegistryKey<*>): Boolean {
        if (this === other) return true
        val thisContext = this.context
        val otherContext = other.context
        if (thisContext !== otherContext) return false
        return thisContext.checkEqualityOf(this, other)
    }
}

/**
 * Returns [Equality] implementation that compares [RegistryKey]s the way they are compared in [Registry].
 */
public fun Equality.Companion.defaultForRegistryKey(): Equality<RegistryKey<*>> = RegistryKeyEquality

/**
 * [Hashing] implementation that computes hashes of [RegistryKey]s the way it is done in [Registry].
 */
private object RegistryKeyHashing : Hashing<RegistryKey<*>> {
    override fun RegistryKey<*>.hash(): Int = this.context.hashCodeOf(this)
}

/**
 * Returns [Hashing] implementation that computes hashes of [RegistryKey]s the way it is done in [Registry].
 */
public fun Hashing.Companion.defaultForRegistryKey(): Hashing<RegistryKey<*>> = RegistryKeyHashing