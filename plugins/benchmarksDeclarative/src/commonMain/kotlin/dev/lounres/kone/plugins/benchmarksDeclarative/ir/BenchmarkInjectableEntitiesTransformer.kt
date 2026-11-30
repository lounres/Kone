/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.types.typeOrNull
import org.jetbrains.kotlin.ir.visitors.IrTransformer


class BenchmarkInjectableEntitiesTransformer(
    private val pluginContext: IrPluginContext,
    private val irRuntimeReferences: IrRuntimeReferences,
) : IrTransformer<Nothing?>() {
    override fun visitSimpleFunction(
        declaration: IrSimpleFunction,
        data: Nothing?
    ): IrStatement {
        if (declaration.isBenchmarkInjectable) {
            for (parameter in declaration.parameters) {
                val parameterContextType = parameter.type.asSimpleTypeForClass(irRuntimeReferences.koneBenchmarkInjectionContextClassIrClassSymbol)
                if (parameterContextType !== null) {
                    parameter.type = parameterContextType.arguments[0].typeOrNull ?: pluginContext.irBuiltIns.anyNType
                    break
                }
            }
        }
        return super.visitSimpleFunction(declaration, data)
    }
    
    override fun visitProperty(
        declaration: IrProperty,
        data: Nothing?
    ): IrStatement {
        if (declaration.isBenchmarkInjectable) {
            val getter = declaration.getter
            if (getter !== null) {
                for (parameter in getter.parameters) {
                    val parameterContextType = parameter.type.asSimpleTypeForClass(irRuntimeReferences.koneBenchmarkInjectionContextClassIrClassSymbol)
                    if (parameterContextType !== null) {
                        parameter.type = parameterContextType.arguments[0].typeOrNull ?: pluginContext.irBuiltIns.anyNType
                        break
                    }
                }
            }
        }
        return super.visitProperty(declaration, data)
    }
}