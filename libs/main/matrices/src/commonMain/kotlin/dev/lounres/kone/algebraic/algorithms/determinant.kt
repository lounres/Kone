/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic.algorithms

import dev.lounres.kone.contexts.KoneContext
import dev.lounres.kone.contextsKeys.GenerateKoneContextKey
import dev.lounres.kone.multidimensionalCollections.MDList2
import dev.lounres.kone.registry.SuppliedTypeRegistryKey
import dev.lounres.kone.suppliedTypes.Suppliable
import dev.lounres.kone.suppliedTypes.SuppliedType
import dev.lounres.kone.suppliedTypes.Supply
import dev.lounres.kone.suppliedTypes.of


@Suppliable
public class DeterminantKey<@Supply Number> : SuppliedTypeRegistryKey<Number>() {
    override fun toString(): String = "dev.lounres.kone.algebraic.algorithms.DeterminantKey<${SuppliedType.of<Number>()}>"
}

@GenerateKoneContextKey
public fun interface DeterminantComputer<out Number, Matrix : MDList2<Number>> : KoneContext {
    public fun Matrix.determinant(): Number
    
    /**
     * Companion object for [DeterminantComputer] interface providing interface-associated functionality.
     */
    public companion object;
}

context(determinantComputer: DeterminantComputer<Number, Matrix>)
public fun <Number, Matrix : MDList2<Number>> Matrix.determinant(): Number =
    with(determinantComputer) { this@determinant.determinant() }