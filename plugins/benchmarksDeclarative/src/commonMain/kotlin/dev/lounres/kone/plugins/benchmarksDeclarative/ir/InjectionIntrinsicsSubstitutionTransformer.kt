/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksDeclarative.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.visitors.IrTransformer


class InjectionIntrinsicsSubstitutionTransformer(
    private val pluginContext: IrPluginContext,
    private val irRuntimeReferences: IrRuntimeReferences,
) : IrTransformer<Nothing?>() {
    override fun visitCall(expression: IrCall, data: Nothing?): IrElement =
        if (expression.symbol in irRuntimeReferences.injectionPropertiesGettersIrSimpleFunctionSymbols) expression.arguments[0]!!
        else super.visitCall(expression, data)
}