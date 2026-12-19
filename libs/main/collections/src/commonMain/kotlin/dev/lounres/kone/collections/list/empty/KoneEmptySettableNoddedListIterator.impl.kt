/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.list.empty

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI
import dev.lounres.kone.collections.list.KoneSettableListNode
import dev.lounres.kone.collections.list.KoneSettableNoddedListIterator
import dev.lounres.kone.collections.noNextElementInIteratorException
import dev.lounres.kone.collections.noPreviousElementInIteratorException


@OptIn(DelicateCollectionsInheritanceAPI::class)
internal object KoneEmptySettableNoddedListIterator: KoneSettableNoddedListIterator<Nothing> {
    override fun hasNext(): Boolean = false
    override fun getNext(): Nothing = noNextElementInIteratorException()
    override fun getNextNode(): KoneSettableListNode<Nothing> = noNextElementInIteratorException()
    override fun moveNext() = noNextElementInIteratorException()
    override fun nextIndex(): UInt = noNextElementInIteratorException()
    override fun setNext(element: Nothing) = noNextElementInIteratorException()

    override fun hasPrevious(): Boolean = false
    override fun getPrevious(): Nothing = noPreviousElementInIteratorException()
    override fun getPreviousNode(): KoneSettableListNode<Nothing> = noPreviousElementInIteratorException()
    override fun movePrevious() = noPreviousElementInIteratorException()
    override fun previousIndex(): UInt = noPreviousElementInIteratorException()
    override fun setPrevious(element: Nothing) = noPreviousElementInIteratorException()
    
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = super.hashCode()
    override fun toString(): String = super.toString()
}