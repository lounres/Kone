/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.misc.benchmarks.declarative.internal

import dev.lounres.kone.misc.benchmarks.declarative.KoneDisposableValue


@Deprecated(message = "... intrinsic ...", level = HIDDEN)
public data class InjectedValue<out T>(
    val value: T,
    val disposal: KoneDisposableValue<T>? = null,
)