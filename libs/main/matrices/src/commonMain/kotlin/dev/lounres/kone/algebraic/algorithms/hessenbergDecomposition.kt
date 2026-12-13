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


// X = Q H Q^*, Q - unitary, H - upper Hessenberg
public data class HessenbergDecomposition<out Number, out Matrix : MDList2<Number>>(
    val leftUnitary: Matrix,
    val middleUpperHessenberg: Matrix,
    val rightUnitary: Matrix,
) {
    @Suppliable
    public class Key<@Supply Number, @Supply Matrix : MDList2<Number>> : SuppliedTypeRegistryKey<HessenbergDecomposition<Number, Matrix>>() {
        override fun toString(): String = "dev.lounres.kone.algebraic.algorithms.HessenbergDecomposition.Key<${SuppliedType.of<Number>()}, ${SuppliedType.of<Matrix>()}>"
    }
}

@GenerateKoneContextKey
public fun interface HessenbergDecompositionComputer<out Number, Matrix : MDList2<Number>> : KoneContext {
    public fun Matrix.hessenbergDecomposition(): HessenbergDecomposition<Number, Matrix>
    
    /**
     * Companion object for [HessenbergDecompositionComputer] interface providing interface-associated functionality.
     */
    public companion object;
}

context(hessenbergDecompositionComputer: HessenbergDecompositionComputer<Number, Matrix>)
public fun <Number, Matrix : MDList2<Number>> Matrix.hessenbergDecomposition(): HessenbergDecomposition<Number, Matrix> =
    with(hessenbergDecompositionComputer) { this@hessenbergDecomposition.hessenbergDecomposition() }