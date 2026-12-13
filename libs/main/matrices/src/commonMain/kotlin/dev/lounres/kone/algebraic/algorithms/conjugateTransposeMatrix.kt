/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic.algorithms

import dev.lounres.kone.algebraic.ComplexNumber
import dev.lounres.kone.contexts.KoneContext
import dev.lounres.kone.contextsKeys.GenerateKoneContextKey
import dev.lounres.kone.multidimensionalCollections.MDList2
import dev.lounres.kone.registry.SuppliedTypeRegistryKey
import dev.lounres.kone.suppliedTypes.Suppliable
import dev.lounres.kone.suppliedTypes.SuppliedType
import dev.lounres.kone.suppliedTypes.Supply
import dev.lounres.kone.suppliedTypes.of


@Suppliable
public class ConjugateTransposeMatrixKey<@Supply Number, @Supply Matrix : MDList2<ComplexNumber<Number>>> : SuppliedTypeRegistryKey<Matrix>() {
    override fun toString(): String = "dev.lounres.kone.algebraic.algorithms.ConjugateTransposeMatrixKey<${SuppliedType.of<Number>()}, ${SuppliedType.of<Matrix>()}>"
}

@GenerateKoneContextKey
public fun interface ConjugateTransposeMatrixComputer<out Number, Matrix : MDList2<ComplexNumber<Number>>> : KoneContext {
    public fun Matrix.conjugateTranspose(): Matrix
    
    /**
     * Companion object for [ConjugateTransposeMatrixComputer] interface providing interface-associated functionality.
     */
    public companion object;
}

context(conjugateTransposeMatrixComputer: ConjugateTransposeMatrixComputer<Number, Matrix>)
public fun <Number, Matrix : MDList2<ComplexNumber<Number>>> Matrix.conjugateTranspose(): Matrix =
    with(conjugateTransposeMatrixComputer) { this@conjugateTranspose.conjugateTranspose() }