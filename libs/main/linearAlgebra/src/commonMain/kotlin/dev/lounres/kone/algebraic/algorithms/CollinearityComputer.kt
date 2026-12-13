/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic.algorithms


public interface CollinearityComputer<in Vector> {
    public fun checkCollinearity(vector1: Vector, vector2: Vector): Boolean
    
    /**
     * Companion object for [CollinearityComputer] interface providing interface-associated functionality.
     */
    public companion object;
}