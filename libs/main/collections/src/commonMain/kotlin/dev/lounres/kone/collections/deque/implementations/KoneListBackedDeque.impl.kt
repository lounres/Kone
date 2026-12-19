/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.deque.implementations

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI
import dev.lounres.kone.collections.deque.KoneDeque
import dev.lounres.kone.collections.emptyDequeAccessException
import dev.lounres.kone.collections.list.KoneMutableList
import dev.lounres.kone.collections.list.lastIndex
import dev.lounres.kone.collections.utils.first
import dev.lounres.kone.collections.utils.last
import kotlin.jvm.JvmInline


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
@JvmInline
public value class KoneListBackedDeque<Element>(internal val data: KoneMutableList<Element>) : KoneDeque<Element> {
    override val size: UInt get() = data.size
    
    override fun getFirst(): Element = if (data.isEmpty()) emptyDequeAccessException() else data.first()
    override fun getLast(): Element = if (data.isEmpty()) emptyDequeAccessException() else data.last()
    override fun addFirst(element: Element) {
        data.addAt(0u, element)
    }
    override fun addLast(element: Element) {
        data.addAt(data.size, element)
    }
    override fun removeFirst() {
        if (data.isEmpty()) emptyDequeAccessException()
        data.removeAt(0u)
    }
    override fun removeLast() {
        if (data.isEmpty()) emptyDequeAccessException()
        data.removeAt(data.lastIndex)
    }
    override fun removeAll() {
        data.removeAll()
    }
    
    // TODO: Override 'toString', 'equals', and 'hashCode'
//    override fun toString(): String {
//        return super.toString()
//    }
//    override fun equals(other: Any?): Boolean {
//        return super.equals(other)
//    }
//    override fun hashCode(): Int {
//        return super.hashCode()
//    }
}