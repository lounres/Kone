/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections

import dev.lounres.kone.collections.iterator.KoneExtendableIterator
import dev.lounres.kone.collections.iterator.KoneRemovableIterator


public interface KoneSeveralElementsInserter<in Element> {
    public val newElementsNumber: UInt
    public fun insert(element: Element)
    public fun close()

    public companion object;
}

private class KoneSeveralElementsInserterBackedByIterator<in Element>(
    override val newElementsNumber: UInt,
    private val iterator: KoneExtendableIterator<Element>,
) : KoneSeveralElementsInserter<Element> {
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