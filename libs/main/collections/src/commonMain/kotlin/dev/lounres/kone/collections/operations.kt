/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections

import dev.lounres.kone.collections.iterator.KoneExtendableIterator
import dev.lounres.kone.collections.iterator.KoneRemovableIterator
import kotlinx.library.watchdog.IntentionallyOpen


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
@SubclassOptInRequired(DelicateSeveralElementsInserterAPI::class)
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
@OptIn(DelicateSeveralElementsInserterAPI::class)
private class KoneSeveralElementsInserterBackedByIterator<in Element>(
    override val newElementsNumber: UInt,
    private val iterator: KoneExtendableIterator<Element>,
) : KoneSeveralElementsInserter<Element> {
    /**
     * Counter of currently added elements.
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

/**
 * Represents a controller for action of removing several elements from a collection.
 * It means that the usual workflow is the following:
 * 1. User "freezes" collection and receives [KoneBulkElementsRemover] instance.
 *    ("Frozen" collection is prohibited from execution of other operations on it.
 *    Behaviour of operation called on frozen collection is undefined
 *    and depends on the collection implementation.)
 * 2. User iterates over elements of the collection
 *    by checking presence of next element via the [hasNext] method of the received [KoneSeveralElementsInserter] instance
 *    and either skipping or removing the next element via [moveNext] and [removeNext] methods.
 *    While iterating, user can access current element and its (initial) index in the collection via [getNext] and [nextIndex] methods.
 * 3. After iterating over all of the elements (when [hasNext] returns `false`) or earlier,
 *    user calls [close] method of the received [KoneSeveralElementsInserter] instance.
 *    After the call the [KoneSeveralElementsInserter] instance is not usable,
 *    but the initial collection is unfrozen.
 *
 * @usesMathJax
 */
@SubclassOptInRequired(DelicateBulkElementsRemoverAPI::class)
public interface KoneBulkElementsRemover<out Element> {
    /**
     * Returns `true` if there is non-visited element of the collection.
     */
    public fun hasNext(): Boolean

    /**
     * Returns currently visited element of the collection.
     */
    public fun getNext(): Element

    /**
     * Returns (initial) index if currently visited element of the collection.
     */
    public fun nextIndex(): UInt

    /**
     * Moves to the next element leaving currently visited element of the collection untouched.
     */
    public fun moveNext()

    /**
     * Moves to the next element removing currently visited element of the collection.
     */
    public fun removeNext()

    /**
     * Closes the remover submitting the removal of the elements and unfreezing the corresponding collection.
     */
    public fun close()

    /**
     * Companion object for [KoneBulkElementsRemover] interface providing interface-associated functionality.
     */
    public companion object;
}

/**
 * Default [KoneBulkElementsRemover] implementation that implements its logic via [KoneRemovableIterator].
 *
 * @param iterator The iterator that backs the remover implementation.
 */
@OptIn(DelicateBulkElementsRemoverAPI::class)
private class KoneBulkElementsRemoverBackedByIterator<out Element>(
    private val iterator: KoneRemovableIterator<Element>,
) : KoneBulkElementsRemover<Element> {
    /**
     * Counter of already iterated elements.
     * Used to return (initial) index of currently visited element.
     */
    private var nextElementIndex = 0u
    override fun hasNext(): Boolean = iterator.hasNext()
    override fun getNext(): Element = iterator.getNext()
    override fun nextIndex(): UInt = nextElementIndex
    override fun moveNext() {
        nextElementIndex++
        iterator.moveNext()
    }
    override fun removeNext() {
        nextElementIndex++
        iterator.removeNext()
    }
    override fun close() {}
}

/**
 * Returns default [KoneBulkElementsRemover] implementation that implements its logic via provided [iterator].
 *
 * @param iterator The iterator that backs the inserter implementation.
 */
public fun <Element> KoneBulkElementsRemover.Companion.basedOnIterator(
    iterator: KoneRemovableIterator<Element>,
): KoneBulkElementsRemover<Element> = KoneBulkElementsRemoverBackedByIterator(
    iterator = iterator,
)