/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.ir

import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment


class BenchmarksDeclarativeIrGenerationExtension(
    private val lastPhase: UInt = MAX_VALUE,
) : IrGenerationExtension {
    override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
        var currentPhase = 0u
        
        val irRuntimeReferences = IrRuntimeReferences(pluginContext)
        
        if (currentPhase++ == lastPhase) return
        
        moduleFragment.transform(
            BenchmarkInjectableEntitiesTransformer(
                pluginContext = pluginContext,
                irRuntimeReferences = irRuntimeReferences,
            ),
            null,
        )
        
        if (currentPhase++ == lastPhase) return
        
        moduleFragment.transform(
            BenchmarkFunctionsTransformer(
                pluginContext = pluginContext,
                irRuntimeReferences = irRuntimeReferences,
            ),
            null,
        )
        
        if (currentPhase++ == lastPhase) return
        
        moduleFragment.transform(
            InjectionIntrinsicsSubstitutionTransformer(
                pluginContext = pluginContext,
                irRuntimeReferences = irRuntimeReferences,
            ),
            null,
        )
        
        if (currentPhase++ == lastPhase) return
    }
}