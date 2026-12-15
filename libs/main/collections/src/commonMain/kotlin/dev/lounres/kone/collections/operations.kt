/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections

import dev.lounres.kone.collections.iterator.KoneExtendableIterator
import dev.lounres.kone.collections.iterator.KoneRemovableIterator


/**
 * Represents a controller for action of adding several elements into a collection.
 * It means that the usual workflow is the following:
 * 1. User "freezes" collection and, for some specified number \(n\), receives [KoneSeveralElementsInserter] instance.
 *    ("Frozen" collection is prohibited from execution of other operations on it.
 *    Behaviour of operation called on frozen collection is undefined
 *    and depends on the collection implementation.)
 * 2. User inserts several elements to the collection
 *    via the [insert] method of the received [KoneSeveralElementsInserter] instance.
 * 3. After adding exactly \(n\) elements,
 *    user calls [close] method of the received [KoneSeveralElementsInserter] instance.
 *    After the call the [KoneSeveralElementsInserter] instance is not usable,
 *    but the initial collection is unfrozen.
 *
 * @usesMathJax
 */
public interface KoneSeveralElementsInserter<in Element> {
    /**
     * The number of elements the inserter is supposed to insert.
     */
    public val newElementsNumber: UInt

    /**
     * Inserts another element into corresponding collection.
     *
     * @throws SeveralElementsInserterOverflowException
     * If there are already [newElementsNumber] elements inserted into the collection,
     * but another one is attempted to be inserted.
     */
    public fun insert(element: Element)

    /**
     * Closes the inserter submitting the collected elements and unfreezing the corresponding collection.
     *
     * @throws SeveralElementsInserterElementsLackException
     * If there are less than [newElementsNumber] elements inserted into the collection,
     * but the inserter is attempted to be closed.
     */
    public fun close()

    /**
     * Companion object for [KoneSeveralElementsInserter] interface providing interface-associated functionality.
     */
    public companion object;
}

/**
 * Default [KoneSeveralElementsInserter] implementation that implements its logic via [KoneExtendableIterator].
 *
 * @param iterator The iterator that backs the inserter implementation.
 */
private class KoneSeveralElementsInserterBackedByIterator<in Element>(
    override val newElementsNumber: UInt,
    private val iterator: KoneExtendableIterator<Element>,
) : KoneSeveralElementsInserter<Element> {
    /**
     * Counter gf currently added elements.
     */
    private var currentNumberOfAddedElements = 0u

    override fun insert(element: Element) {
        if (currentNumberOfAddedElements == newElementsNumber) severalElementsInserterOverflowException()
        iterator.addNext(element)
        iterator.moveNext()
        currentNumberOfAddedElements++
    }

    override fun close() {
        if (currentNumberOfAddedElements < newElementsNumber) severalElementsInserterElementsLackException()
    }
}

/**
 * Returns default [KoneSeveralElementsInserter] implementation that implements its logic via provided [iterator].
 *
 * @param newElementsNumber The number of elements to insert.
 * @param iterator The iterator that backs the inserter implementation.
 */
public fun <Element> KoneSeveralElementsInserter.Companion.basedOnIterator(
    newElementsNumber: UInt,
    iterator: KoneExtendableIterator<Element>,
): KoneSeveralElementsInserter<Element> = KoneSeveralElementsInserterBackedByIterator(
    newElementsNumber = newElementsNumber,
    iterator = iterator,
)

public interface KoneBulkElementsRemover<out Element> {
    public fun hasNext(): Boolean
    public fun getNext(): Element
    public fun nextIndex(): UInt
    public fun moveNext()
    public fun removeNext()
    public fun close()

    public companion object;
}

private class KoneBulkElementsRemoverBackedByIterator<out Element>(
    private val iterator: KoneRemovableIterator<Element>,
) : KoneBulkElementsRemover<Element> {
    private var nextElementIndex = 0u
    override fun hasNext(): Boolean = iterator.hasNext()
    override fun getNext(): Element = iterator.getNext()
    override fun nextIndex(): UInt = nextElementIndex
    override fun moveNext() {
        nextElementIndex++
        iterator.moveNext()
    }
    override fun removeNext() {
        iterator.removeNext()
    }
    override fun close() {}
}

public fun <Element> KoneBulkElementsRemover.Companion.basedOnIterator(
    iterator: KoneRemovableIterator<Element>,
): KoneBulkElementsRemover<Element> = KoneBulkElementsRemoverBackedByIterator(
    iterator = iterator,
)