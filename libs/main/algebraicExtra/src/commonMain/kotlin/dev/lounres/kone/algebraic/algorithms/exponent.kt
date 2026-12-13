/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic.algorithms

import dev.lounres.kone.contexts.KoneContext
import dev.lounres.kone.contextsKeys.GenerateKoneContextKey
import dev.lounres.kone.registry.SuppliedTypeRegistryKey
import dev.lounres.kone.suppliedTypes.Suppliable
import dev.lounres.kone.suppliedTypes.SuppliedType
import dev.lounres.kone.suppliedTypes.Supply
import dev.lounres.kone.suppliedTypes.of


@Suppliable
public class ExponentKey<@Supply Number> : SuppliedTypeRegistryKey<Number>() {
    override fun toString(): String = "dev.lounres.kone.algebraic.algorithms.ExponentKey<${SuppliedType.of<Number>()}>"
}

@GenerateKoneContextKey
public fun interface ExponentComputer<Number> : KoneContext {
    public fun Number.exponent(): Number
    
    /**
     * Companion object for [ExponentComputer] interface providing interface-associated functionality.
     */
    public companion object;
}

context(exponentComputer: ExponentComputer<Number>)
public fun <Number> Number.exponent(): Number =
    with(exponentComputer) { this@exponent.exponent() }