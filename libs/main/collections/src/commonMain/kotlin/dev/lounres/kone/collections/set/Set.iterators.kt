/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.set

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI
import dev.lounres.kone.collections.NoFollowingElementInIteratorException
import dev.lounres.kone.collections.iterator.KoneIterator
import dev.lounres.kone.collections.iterator.KoneRemovableIterator
import dev.lounres.kone.collections.iterator.KoneReversibleIterator
import dev.lounres.kone.collections.iterator.KoneReversibleRemovableIterator


/**
 * Represents iterator over [KoneSet] with iteration order coincident with the list elements order.
 * See [KoneIterator] for more.
 */
public typealias KoneSetIterator<Element> = KoneIterator<Element>

/**
 * Represents iterator over [KoneMutableSet] with iteration order coincident with the list elements order.
 * See [KoneRemovableIterator] for more.
 */
public typealias KoneRemovableSetIterator<Element> = KoneRemovableIterator<Element>

/**
 * Represents iterator over [KoneNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneNoddedSetIterator<out Element> : KoneSetIterator<Element> {
    /**
     * Returns a node corresponding to the next element
     * or throws [NoFollowingElementInIteratorException] if there is no next element.
     */
    public fun getNextNode(): KoneSetNode<Element>
}

/**
 * Represents iterator over [KoneMutableNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneRemovableNoddedSetIterator<out Element> : KoneNoddedSetIterator<Element>, KoneRemovableSetIterator<Element> {
    override fun getNextNode(): KoneRemovableSetNode<Element>
}

/**
 * Represents iterator over [KoneLinkedSet] with iteration order coincident with the list elements order.
 * See [KoneReversibleIterator] for more.
 */
public typealias KoneLinkedSetIterator<Element> = KoneReversibleIterator<Element>

/**
 * Represents iterator over [KoneMutableLinkedSet] with iteration order coincident with the list elements order.
 * See [KoneReversibleRemovableIterator] for more.
 */
public typealias KoneRemovableLinkedSetIterator<Element> = KoneReversibleRemovableIterator<Element>

/**
 * Represents iterator over [KoneLinkedNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneLinkedNoddedSetIterator<out Element> : KoneLinkedSetIterator<Element>, KoneNoddedSetIterator<Element> {
    override fun getNextNode(): KoneLinkedSetNode<Element>
    /**
     * Returns a node corresponding to the previous element
     * or throws [NoFollowingElementInIteratorException] if there is no next element.
     */
    public fun getPreviousNode(): KoneLinkedSetNode<Element>
}

/**
 * Represents iterator over [KoneMutableLinkedNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneRemovableLinkedNoddedSetIterator<out Element> : KoneLinkedNoddedSetIterator<Element>, KoneRemovableLinkedSetIterator<Element>, KoneRemovableNoddedSetIterator<Element> {
    override fun getNextNode(): KoneRemovableLinkedSetNode<Element>
    override fun getPreviousNode(): KoneRemovableLinkedSetNode<Element>
}