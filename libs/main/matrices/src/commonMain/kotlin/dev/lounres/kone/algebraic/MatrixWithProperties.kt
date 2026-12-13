/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic

import dev.lounres.kone.multidimensionalCollections.MDList2
import dev.lounres.kone.registry.MutableOwnedProviderRegistry
import dev.lounres.kone.registry.OwnedProviderRegistry
import dev.lounres.kone.registry.build


public data class MatrixWithProperties<Number, Matrix : MDList2<Number>>(
    val matrix: Matrix,
    val properties: OwnedProviderRegistry<MatrixWithProperties<Number, Matrix>>,
) : MDList2<Number> by matrix {
    /**
     * Companion object for [MatrixWithProperties] class providing class-associated functionality.
     */
    public companion object;
    
    public fun interface Provider<Number, Matrix : MDList2<Number>> {
        public fun get(): MatrixWithProperties<Number, Matrix>
    }
}

public inline fun <Number, Matrix : MDList2<Number>> MatrixWithProperties(
    matrix: Matrix,
    propertiesBuilder: context(MatrixWithProperties.Provider<Number, Matrix>) MutableOwnedProviderRegistry<MatrixWithProperties<Number, Matrix>>.() -> Unit,
): MatrixWithProperties<Number, Matrix> {
    val provider = object : MatrixWithProperties.Provider<Number, Matrix> {
        var result: MatrixWithProperties<Number, Matrix>? = null
        override fun get(): MatrixWithProperties<Number, Matrix> =
            result ?: error("MatrixWithProperties is not yet initialized but was requested by its properties.")
    }
    val result = MatrixWithProperties(
        matrix = matrix,
        properties = OwnedProviderRegistry.build { propertiesBuilder(provider, this) }
    )
    provider.result = result
    return result
}