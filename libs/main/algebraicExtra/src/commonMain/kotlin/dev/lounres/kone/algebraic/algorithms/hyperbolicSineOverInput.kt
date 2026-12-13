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
public class HyperbolicSineOverInputKey<@Supply Number> : SuppliedTypeRegistryKey<Number>() {
    override fun toString(): String = "dev.lounres.kone.algebraic.algorithms.HyperbolicSineOverInputKey<${SuppliedType.of<Number>()}>"
}

@GenerateKoneContextKey
public fun interface HyperbolicSineOverInputComputer<Number> : KoneContext {
    public fun Number.sinhOverThis(): Number
    
    /**
     * Companion object for [HyperbolicSineOverInputComputer] interface providing interface-associated functionality.
     */
    public companion object;
}

context(hyperbolicSineOverInputComputer: HyperbolicSineOverInputComputer<Number>)
public fun <Number> Number.sinhOverThis(): Number =
    with(hyperbolicSineOverInputComputer) { this@sinhOverThis.sinhOverThis() }