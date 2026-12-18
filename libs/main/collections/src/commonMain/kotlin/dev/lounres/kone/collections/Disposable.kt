/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections

import kotlinx.library.watchdog.IntentionallyOpen


// TODO: Maybe move to separate 'disposables' module?
/**
 * Represents disposable structure that is optimized for GC when is disposed.
 *
 * It's not thread-safe unless otherwise stated.
 */
@IntentionallyOpen(reason = API_DESIGN)
public interface Disposable {
    /**
     * Flag of being disposed.
     */
    public val isDisposed: Boolean
    /**
     * Disposes the structure and its internal ones.
     *
     * Must be idempotent: subsequent calls to the method must be effectless.
     * It's not thread-safe unless otherwise stated.
     */
    public fun dispose()
}