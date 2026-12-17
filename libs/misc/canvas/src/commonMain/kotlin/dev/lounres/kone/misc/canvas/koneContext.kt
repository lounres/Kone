/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.misc.canvas

import dev.lounres.kone.algebraic.Field
import dev.lounres.kone.algebraic.setSafeDefaultForDouble
import dev.lounres.kone.computationalGeometry.default2.EuclideanSpace2OverField
import dev.lounres.kone.computationalGeometry.default2.EuclideanSpace2OverFieldForSuppliableTopLevelFunctions.setFor
import dev.lounres.kone.contexts.KoneContextRegistry
import dev.lounres.kone.contexts.KoneContextRegistryBuilderDsl
import dev.lounres.kone.contexts.buildWithProvider
import dev.lounres.kone.registry.MutableOwnedProviderRegistry


public val defaultKoneContextRegistryBuilder: context(KoneContextRegistry.Provider) (@KoneContextRegistryBuilderDsl MutableOwnedProviderRegistry<KoneContextRegistry>).() -> Unit = {
    Field.setSafeDefaultForDouble()
    EuclideanSpace2OverField.setFor<Double>()
}

public val defaultKoneContextRegistry: KoneContextRegistry = KoneContextRegistry.buildWithProvider {
    defaultKoneContextRegistryBuilder()
}