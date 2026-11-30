/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.fir

import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrar


class FirBenchmarksDeclarativeExtensionRegistrar : FirExtensionRegistrar() {
    override fun ExtensionRegistrarContext.configurePlugin() {
        +::BenchmarksDeclarativeCheckersExtension

        registerDiagnosticContainers(BenchmarksDeclarativeCheckersExtension.Errors)
    }
}