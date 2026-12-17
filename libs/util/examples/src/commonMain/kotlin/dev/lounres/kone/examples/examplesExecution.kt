/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.examples

import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyUndocumented
import kotlin.reflect.KFunction0


@IntentionallyUndocumented(reason = ExemptionReason.TODO, description = "Examples public look is WIP.")
public fun execute(vararg functions: KFunction0<*>) {
    for (func in functions) {
        println("### Executing \"${func.name}\"")
        val _ = func()
        println()
    }
}