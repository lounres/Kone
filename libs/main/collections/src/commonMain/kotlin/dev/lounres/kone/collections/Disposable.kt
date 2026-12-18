/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections

import kotlinx.library.watchdog.IntentionallyOpen

/**
 * Represents disposable structure that is optimized for GC when is disposed.
 */
@IntentionallyOpen(reason = API_DESIGN)
public interface Disposable {
    /**
     * Flag of being disposed.
     */
    public val isDisposed: Boolean
    /**
     * Disposes the structure and its dependent ones.
     */
    public fun dispose()
}