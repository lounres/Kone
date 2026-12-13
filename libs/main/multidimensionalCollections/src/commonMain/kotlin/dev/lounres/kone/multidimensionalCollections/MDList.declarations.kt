/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.multidimensionalCollections

import kotlinx.serialization.Serializable


// TODO: Maybe `MDSizeIndexer` should be part of the structure?..

@Serializable(with = MDListSerializer::class)
public interface MDList<out E> {
    public val size: MDSize
    
    public operator fun get(index: MDIndex): E
    
    /**
     * Companion object for [MDList] interface providing interface-associated functionality.
     */
    public companion object
}

@Serializable(with = SettableMDListSerializer::class)
public interface SettableMDList<E>: MDList<E> {
    public operator fun set(index: MDIndex, element: E)
    
    /**
     * Companion object for [SettableMDList] interface providing interface-associated functionality.
     */
    public companion object
}