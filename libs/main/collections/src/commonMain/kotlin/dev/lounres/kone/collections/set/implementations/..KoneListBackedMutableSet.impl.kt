/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.set.implementations

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI
import dev.lounres.kone.collections.iterable.contains
import dev.lounres.kone.collections.iterator.KoneRemovableIterator
import dev.lounres.kone.collections.iterator.getAndMoveNext
import dev.lounres.kone.collections.iterator.next
import dev.lounres.kone.collections.list.KoneMutableList
import dev.lounres.kone.collections.set.KoneMutableReifiedSet
import dev.lounres.kone.collections.set.KoneMutableSet
import dev.lounres.kone.collections.utils.firstIndexOf
import dev.lounres.kone.collections.utils.iterator
import dev.lounres.kone.contexts.invoke
import dev.lounres.kone.relations.Equality
import dev.lounres.kone.relations.Reification
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString


//@Serializable(with = KoneListBackedMutableSetWithContextSerializer::class)

// TODO: Add implementation description.
// TODO: Add implementation details.
// TODO: Add operations complexity table.
/**
 * ???
 *
 * # Implementation details
 *
 * ???
 *
 * ## Time complexity of operations
 *
 * ???
 *
 * | Operation | Worst case | Average |
 * |-----------|------------|---------|
 * |    ???    |    ???     |   ???   |
 *
 * @usesMathJax
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
public open class KoneListBackedMutableSet<Element> @PublishedApi internal constructor(
    public val elementEquality: Equality<Element>,
    internal val backingList: KoneMutableList<Element>,
) : KoneMutableSet<Element> { // TODO: Make it `KoneMutableLinkedSet`
    override val size: UInt
        get() = backingList.size

    override fun contains(element: Element): Boolean = elementEquality { element in backingList }

    override fun add(element: Element) {
        if (elementEquality { element !in backingList }) backingList.add(element)
    }

    override fun removeAll() {
        backingList.removeAll()
    }

    override fun remove(element: Element) {
        val index = elementEquality { backingList.firstIndexOf(element) }
        if (index != backingList.size) backingList.removeAt(index)
    }

    override fun iterator(): KoneRemovableIterator<Element> = backingList.iterator()

    // TODO: Override equals and `hashCode`
    override fun equals(other: Any?): Boolean {
        return super.equals(other)
    }
    override fun hashCode(): Int {
        return super.hashCode()
    }

    override fun toString(): String = buildString {
        append('[')
        val iterator = backingList.iterator()
        if (iterator.hasNext()) append(iterator.getAndMoveNext())
        for (element in iterator) {
            append(", ")
            append(element)
        }
        append(']')
    }
    
    /**
     * Companion object for [KoneListBackedMutableSet] class providing class-associated functionality.
     */
    public companion object
}

// TODO: Add implementation description.
// TODO: Add implementation details.
// TODO: Add operations complexity table.
/**
 * ???
 *
 * # Implementation details
 *
 * ???
 *
 * ## Time complexity of operations
 *
 * ???
 *
 * | Operation | Worst case | Average |
 * |-----------|------------|---------|
 * |    ???    |    ???     |   ???   |
 *
 * @usesMathJax
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
public class KoneListBackedMutableReifiedSet<Element> @PublishedApi internal constructor(
    public val elementReification: Reification<Element>,
    elementEquality: Equality<Element>,
    backingList: KoneMutableList<Element>,
) : KoneListBackedMutableSet<Element>(
    elementEquality = elementEquality,
    backingList = backingList,
), KoneMutableReifiedSet<Element> {
    override fun contains(element: Element): Boolean = element in elementReification && super.contains(element)
    
    /**
     * Companion object for [KoneListBackedMutableReifiedSet] class providing class-associated functionality.
     */
    public companion object
}