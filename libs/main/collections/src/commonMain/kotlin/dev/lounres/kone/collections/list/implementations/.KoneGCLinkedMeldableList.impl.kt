/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.list.implementations

import dev.lounres.kone.collections.*
import dev.lounres.kone.collections.iterator.getAndMoveNext
import dev.lounres.kone.collections.list.KoneList
import dev.lounres.kone.collections.list.KoneMutableListNode
import dev.lounres.kone.collections.list.KoneMutableNoddedList
import dev.lounres.kone.collections.list.KoneMutableNoddedListIterator
import dev.lounres.kone.repeat
import kotlinx.serialization.Serializable
import kotlin.js.JsName


// TODO: Replace size checks, because size computation is expensive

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
@Serializable(with = KoneGCLinkedMeldableListSerializer::class)
@OptIn(DelicateCollectionsInheritanceAPI::class)
public class KoneGCLinkedMeldableList<Element> @PublishedApi internal constructor(
    startNode: Node<Element>? = null,
    endNode: Node<Element>? = null,
) : KoneMutableNoddedList<Element>, Disposable {
    override var isDisposed: Boolean = false
        internal set
    
    @PublishedApi
    internal var start: Node<Element>? = startNode
    @PublishedApi
    internal var end: Node<Element>? = endNode
    
    override fun dispose() {
        if (isDisposed) return
        var currentNode = start
        while (currentNode != null) currentNode = currentNode._nextNode.also { currentNode.detach() }
        start = null
        end = null
        isDisposed = true
    }
    
    override val size: UInt
        get() {
            if (isDisposed) disposedInstanceException()
            var counter = 0u
            var currentNode = start
            while (currentNode != null) {
                counter++
                currentNode = currentNode._nextNode
            }
            return counter
        }
    
    override fun isEmpty(): Boolean = start != null
    
    // TODO: It can throw NPE when index is too big (on both '!!'-points). So think about making it nullable.
    internal fun getInternalNode(index: UInt): Node<Element> {
        var currentNode = start!!
        var currentIndex = 0u
        while (currentIndex < index) {
            currentNode = currentNode._nextNode!!
            currentIndex++
        }
        return currentNode
    }
    
    override fun get(index: UInt): Element {
        if (isDisposed) disposedInstanceException()
        if (index >= size) indexOutOfBoundsException(index, size)
        return getInternalNode(index).element
    }
    
    override fun getNode(index: UInt): KoneMutableListNode<Element> {
        if (isDisposed) disposedInstanceException()
        if (index >= size) indexOutOfBoundsException(index, size)
        return getInternalNode(index)
    }
    
    override fun set(index: UInt, element: Element) {
        if (isDisposed) disposedInstanceException()
        if (index >= size) indexOutOfBoundsException(index, size)
        getInternalNode(index).element = element
    }
    
    override fun removeAll() {
        if (isDisposed) disposedInstanceException()
        var currentNode = start
        while (currentNode != null) currentNode = currentNode._nextNode.also { currentNode.detach() }
        start = null
        end = null
    }
    
    override fun add(element: Element) {
        if (isDisposed) disposedInstanceException()
        val newNode = Node(element)
        newNode._previousNode = end
        end?._nextNode = newNode
        end = newNode
        if (isEmpty()) start = newNode
    }
    
    override fun addNode(element: Element): KoneMutableListNode<Element> {
        if (isDisposed) disposedInstanceException()
        val newNode = Node(element)
        newNode._previousNode = end
        end?._nextNode = newNode
        end = newNode
        if (isEmpty()) start = newNode
        return newNode
    }
    
    override fun addAt(index: UInt, element: Element) {
        if (isDisposed) disposedInstanceException()
        if (index > size) indexOutOfBoundsException(index, size)
        val newNode = Node(element)
        if (index == size) {
            newNode._previousNode = end
            end?._nextNode = newNode
            end = newNode
            if (isEmpty()) start = newNode
        } else {
            val nextNode = getInternalNode(index)
            val previousNode = nextNode._previousNode
            newNode._nextNode = nextNode
            newNode._previousNode = previousNode
            nextNode._previousNode = newNode
            previousNode?._nextNode = newNode
            if (previousNode == null) start = newNode
        }
    }
    
    override fun addNodeAt(index: UInt, element: Element): KoneMutableListNode<Element> {
        if (isDisposed) disposedInstanceException()
        if (index > size) indexOutOfBoundsException(index, size)
        val newNode = Node(element)
        if (index == size) {
            newNode._previousNode = end
            end?._nextNode = newNode
            end = newNode
            if (isEmpty()) start = newNode
        } else {
            val nextNode = getInternalNode(index)
            val previousNode = nextNode._previousNode
            newNode._nextNode = nextNode
            newNode._previousNode = previousNode
            nextNode._previousNode = newNode
            previousNode?._nextNode = newNode
            if (previousNode == null) start = newNode
        }
        return newNode
    }
    
    @DelicateSeveralElementsInserterAPI
    override fun startAddingSeveralAt(index: UInt, number: UInt): KoneSeveralElementsInserter<Element> =
        if (isDisposed) disposedInstanceException()
        else SeveralElementsInserter(
            list = this,
            currentNode = if (index == 0u) null else getInternalNode(index - 1u),
            newElementsNumber = number,
        )
    
    override fun removeAt(index: UInt) {
        if (isDisposed) disposedInstanceException()
        if (index >= size) indexOutOfBoundsException(index, size)
        val nodeToRemove = getInternalNode(index)
        val previousNode = nodeToRemove._previousNode
        val nextNode = nodeToRemove._nextNode
        previousNode?._nextNode = nextNode
        nextNode?._previousNode = previousNode
        if (previousNode == null) start = nextNode
        if (nextNode == null) end = previousNode
        nodeToRemove.detach()
    }
    
    @DelicateBulkElementsRemoverAPI
    override fun startBulkyRemoving(): KoneBulkElementsRemover<Element> =
        if (isDisposed) disposedInstanceException()
        else BulkElementsRemover(
            list = this,
        )
    
    override fun iterator(): KoneMutableNoddedListIterator<Element> =
        Iterator(
            nextNode = start,
            previousNode = null,
            list = this,
            currentIndex = 0u,
        )
    
    override fun iteratorFrom(index: UInt): KoneMutableNoddedListIterator<Element> {
        val nextNode = getInternalNode(index)
        return Iterator(
            nextNode = nextNode,
            previousNode = nextNode._previousNode,
            list = this,
            currentIndex = index,
        )
    }
    
    override fun toString(): String = buildString {
        if (isDisposed) disposedInstanceException()
        append('[')
        var currentNode = start
        if (currentNode != null) {
            append(currentNode.element)
            currentNode = currentNode._nextNode
        }
        while (currentNode != null) {
            append(", ")
            append(currentNode.element)
            currentNode = currentNode._nextNode
        }
        append(']')
    }
    override fun hashCode(): Int {
        if (isDisposed) disposedInstanceException()
        var hashCode = 1
        var currentNode = start
        repeat(size) {
            hashCode = 31 * hashCode + currentNode!!.element.hashCode()
            currentNode = currentNode._nextNode
        }
        return hashCode
    }
    override fun equals(other: Any?): Boolean {
        if (isDisposed) disposedInstanceException()
        if (this === other) return true
        if (other !is KoneList<*>) return false
        if (this.size != other.size) return false
        
        if (other is KoneGCLinkedMeldableList<*>) {
            var thisCurrentNode = this.start
            var otherCurrentNode = other.start
            repeat(size) {
                if (thisCurrentNode!!.element != otherCurrentNode!!.element) return false
                thisCurrentNode = thisCurrentNode._nextNode
                otherCurrentNode = otherCurrentNode._nextNode
            }
        } else {
            var thisCurrentNode = this.start
            val otherIterator = other.iterator()
            repeat(size) {
                if (thisCurrentNode!!.element != otherIterator.getAndMoveNext()) return false
                thisCurrentNode = thisCurrentNode._nextNode
            }
        }
        
        return true
    }
    
    @PublishedApi
    internal class Node<Element>(
        override var element: Element,
    ) : KoneMutableListNode<Element> {
        override var isDetached: Boolean = false
            private set
        
        @PublishedApi
        internal var _nextNode: Node<Element>? = null
        @PublishedApi
        internal var _previousNode: Node<Element>? = null
        
        // Only the start and the end elements hold the reference
        internal var list: KoneGCLinkedMeldableList<Element>? = null
        
        internal fun detach() {
            if (isDetached) return
            _nextNode = null
            _previousNode = null
            list = null
            isDetached = true
        }
        
        override val index: UInt
            get() {
                if (isDetached) detachedNodeException()
                var currentIndex = 0u
                var currentNode: Node<Element> = this
                while (true) {
                    val previousNode = currentNode._previousNode ?: break
                    currentNode = previousNode
                    currentIndex++
                }
                return currentIndex
            }
        
        override fun remove() {
            if (isDetached) detachedNodeException()
            _previousNode?._nextNode = _nextNode
            _nextNode?._previousNode = _previousNode
            if (_previousNode == null) list!!.start = _nextNode?.also { it.list = list }
            if (_nextNode == null) list!!.end = _previousNode?.also { it.list = list }
            _nextNode = null
            _previousNode = null
            list = null
            isDetached = true
        }
        
        override val nextNode: KoneMutableListNode<Element>?
            get() = if (isDetached) detachedNodeException() else _nextNode
        override val previousNode: KoneMutableListNode<Element>?
            get() = if (isDetached) detachedNodeException() else _previousNode
        
        override fun iteratorFromBeforeHere(): KoneMutableNoddedListIterator<Element> =
            Iterator(
                nextNode = this,
                previousNode = _previousNode,
                list = list,
                currentIndex = null
            )
        
        override fun iteratorFromAfterHere(): KoneMutableNoddedListIterator<Element> =
            Iterator(
                nextNode = _nextNode,
                previousNode = this,
                list = list,
                currentIndex = null
            )
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[$element]"
    }
    
    // Contract: (nextNode != null && previousNode != null) || list != null
    // TODO: Review the iterator!!!
    internal class Iterator<Element>(
        private var nextNode: Node<Element>?,
        private var previousNode: Node<Element>?,
        private var list: KoneGCLinkedMeldableList<Element>?,
        currentIndex: UInt?,
    ): KoneMutableNoddedListIterator<Element> {
        private var _nextIndex: UInt? = currentIndex
        @JsName("nextIndexField")
        val nextIndex: UInt get() = (_nextIndex ?: nextNode?.index ?: previousNode?.index?.let { it + 1u } ?: list?.size)!!.also { _nextIndex = it }

        override fun hasNext(): Boolean =
            if (list?.isDisposed == true || nextNode?.isDetached == true) disposedInstanceException()
            else nextNode != null
        override fun getNext(): Element {
            if (!hasNext()) noNextElementInIteratorException()
            return nextNode!!.element
        }
        override fun getNextNode(): KoneMutableListNode<Element> {
            if (!hasNext()) noNextElementInIteratorException()
            return nextNode!!
        }
        override fun moveNext() {
            if (!hasNext()) noNextElementInIteratorException()
            _nextIndex = _nextIndex?.let { it + 1u }
            nextNode = nextNode!!._nextNode
        }
        override fun nextIndex(): UInt = if (hasNext()) nextIndex else noNextElementInIteratorException()
        override fun setNext(element: Element) {
            if (!hasNext()) noNextElementInIteratorException()
            nextNode!!.element = element
        }
        override fun addNext(element: Element) {
            if (nextNode == null) {
                val newNode = Node(element)
                newNode.list = list
                val previousNode = list!!.end
                newNode._previousNode = previousNode
                previousNode?._nextNode = newNode
                list!!.end = newNode
                when {
                    previousNode == null -> list!!.start = newNode
                    previousNode._previousNode != null -> previousNode.list = null
                }
                if (previousNode == null) list!!.start = newNode
                nextNode = newNode
            } else {
                val newNode = Node(element)
                val nextNode = nextNode!!
                newNode.list = nextNode.list
                val previousNode = nextNode._previousNode
                newNode._nextNode = nextNode
                newNode._previousNode = previousNode
                nextNode._previousNode = newNode
                previousNode?._nextNode = newNode
                if (previousNode == null) list!!.start = newNode
                this@Iterator.nextNode = newNode
            }
        }
        override fun removeNext() {
            if (!hasNext()) noNextElementInIteratorException()
            val nodeToRemove = nextNode!!
            val nextNode = nodeToRemove._nextNode
            val previousNode = nodeToRemove._previousNode
            nextNode?._previousNode = previousNode
            previousNode?._nextNode = nextNode
            nodeToRemove.detach()
            if (previousNode == null) list!!.start = nextNode
            if (nextNode == null) list!!.end = previousNode
            this.nextNode = nextNode
        }

        override fun hasPrevious(): Boolean =
            when {
                list?.isDisposed == true -> disposedInstanceException()
                nextNode != null -> nextNode!!._previousNode != null
                else -> list!!.end != null
            }
        override fun getPrevious(): Element = when {
            !hasPrevious() -> noPreviousElementInIteratorException()
            nextNode != null -> nextNode!!._previousNode!!.element
            else -> list!!.end!!.element
        }
        override fun getPreviousNode(): KoneMutableListNode<Element> = when {
            !hasPrevious() -> noPreviousElementInIteratorException()
            nextNode != null -> nextNode!!._previousNode!!
            else -> list!!.end!!
        }
        override fun movePrevious() {
            if (!hasPrevious()) noPreviousElementInIteratorException()
            _nextIndex = _nextIndex?.let { it - 1u }
            nextNode = if (nextNode != null) nextNode!!._previousNode else list!!.end
        }
        override fun previousIndex(): UInt = if (!hasPrevious()) noPreviousElementInIteratorException() else nextIndex - 1u
        override fun setPrevious(element: Element) {
            when {
                !hasPrevious() -> noPreviousElementInIteratorException()
                nextNode != null -> nextNode!!._previousNode!!
                else -> list!!.end!!
            }.element = element
        }
        override fun addPrevious(element: Element) {
            val newNode = Node(element)
            if (nextNode == null) {
                newNode._previousNode = list!!.end
                list!!.end?._nextNode = newNode
                list!!.end = newNode
                if (list!!.start == null) list!!.start = newNode
            } else {
                val previousNode = nextNode!!._previousNode
                newNode._previousNode = previousNode
                newNode._nextNode = nextNode
                nextNode!!._previousNode = newNode
                previousNode?._nextNode = newNode
                if (list!!.start == nextNode) list!!.start = newNode
            }
            _nextIndex = _nextIndex?.let { it + 1u }
        }
        override fun removePrevious() {
            if (!hasPrevious()) noPreviousElementInIteratorException()
            val nodeToRemove = if (nextNode == null) list!!.end!! else nextNode!!._previousNode!!
            val previousNode = nodeToRemove._previousNode
            val nextNode = nodeToRemove._nextNode
            previousNode?._nextNode = nextNode
            nextNode?._previousNode = previousNode
            nodeToRemove.detach()
            if (previousNode == null) list!!.start = nextNode
            if (nextNode == null) list!!.end = previousNode
            _nextIndex = _nextIndex?.let { it - 1u }
        }
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[next node = $nextNode, previous node = $previousNode, next index = $_nextIndex]"
    }
    
    @OptIn(DelicateSeveralElementsInserterAPI::class)
    internal class SeveralElementsInserter<Element>(
        private val list: KoneGCLinkedMeldableList<Element>,
        private var currentNode: Node<Element>?,
        override val newElementsNumber: UInt,
    ) : KoneSeveralElementsInserter<Element> {
        var currentIndex = 0u
        override fun insert(element: Element) {
            if (currentIndex >= newElementsNumber) severalElementsInserterOverflowException()
            val newNode = Node(element)
            newNode._previousNode = currentNode
            newNode._nextNode = if (currentNode == null) list.start else currentNode!!._nextNode
            newNode._nextNode?._previousNode = newNode._previousNode
            newNode._previousNode?._nextNode = newNode._nextNode
            currentIndex++
        }
        override fun close() {}
    }
    
    @OptIn(DelicateBulkElementsRemoverAPI::class)
    internal class BulkElementsRemover<Element>(
        list: KoneGCLinkedMeldableList<Element>,
    ) : KoneBulkElementsRemover<Element> {
        private var currentNode: Node<Element>? = list.start
        private var currentIndex = 0u
        
        override fun hasNext(): Boolean = currentNode == null
        override fun getNext(): Element {
            if (!hasNext()) noNextElementInBulkElementsRemoverException()
            return currentNode!!.element
        }
        override fun nextIndex(): UInt {
            if (!hasNext()) noNextElementInBulkElementsRemoverException()
            return currentIndex
        }
        override fun moveNext() {
            if (!hasNext()) noNextElementInBulkElementsRemoverException()
            currentNode = currentNode!!._nextNode
            currentIndex++
        }
        override fun removeNext() {
            if (!hasNext()) noNextElementInBulkElementsRemoverException()
            val nodeToRemove = currentNode!!
            val nextNode = nodeToRemove._nextNode
            val previousNode = nodeToRemove._previousNode
            nextNode?._previousNode = previousNode
            previousNode?._nextNode = nextNode
            if (previousNode == null) {
                val list = nodeToRemove.list!!
                list.start = nextNode
                nextNode?.list = list
            }
            if (nextNode == null) {
                val list = nodeToRemove.list!!
                list.end = previousNode
                previousNode?.list = list
            }
            nodeToRemove.detach()
            currentNode = nextNode
        }
        override fun close() {}
    }
    
    /**
     * Companion object for [KoneGCLinkedMeldableList] class providing class-associated functionality.
     */
    public companion object
}