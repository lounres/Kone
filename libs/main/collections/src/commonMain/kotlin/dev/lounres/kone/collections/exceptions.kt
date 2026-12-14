/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections

import dev.lounres.kone.collections.map.KoneMap


// TODO: Check that exceptions are used correctly

/**
 * Throws [IndexOutOfBoundsException] with message including provided [index] and [size].
 */
public fun indexOutOfBoundsException(index: UInt, size: UInt): Nothing =
    throw IndexOutOfBoundsException("Index $index is out of bounds for length $size")

/**
 * Represents an exception that is thrown when a user tries to access an element of an empty collection.
 */
public class ElementAccessInEmptyCollectionException(message: String = "Cannot access the element of the empty collection") : NoSuchElementException(message)

/**
 * Throws [ElementAccessInEmptyCollectionException] with message describing that the heap is empty.
 */
public fun accessExtremumOfEmptyHeapException(): Nothing =
    throw ElementAccessInEmptyCollectionException("Cannot access the extremum because the heap is empty")

/**
 * Represents an exception that is thrown when a user tries to get, set, remove, or bypass the next or the previous non-existent element.
 */
public class NoFollowingElementInIteratorException(message: String = "There is no following element in the iterator") : NoSuchElementException(message)

/**
 * Throws [NoFollowingElementInIteratorException] with the provided [message] describing that there is no next element.
 */
public fun noNextElementInIteratorException(message: String = "There is no next element in the iterator"): Nothing =
    throw NoFollowingElementInIteratorException(message)

/**
 * Throws [NoFollowingElementInIteratorException] with the provided [message] describing that there is no previous element.
 */
public fun noPreviousElementInIteratorException(message: String = "There is no previous element in the iterator"): Nothing =
    throw NoFollowingElementInIteratorException(message)

/**
 * Represents exception that is thrown when user tries to get element that matches the provided predicate but there is no such element.
 */
public class NoElementMatchingThePredicateException(message: String = "There is no element matching the predicate.") : NoSuchElementException(message)

/**
 * Throws [NoElementMatchingThePredicateException] with the provided [message] describing that there is no element matching the predicate.
 */
public fun noElementMatchingThePredicateException(message: String = "There is no element matching the predicate."): Nothing =
    throw NoElementMatchingThePredicateException(message)

/**
 * Represents exception that is thrown when user tries to overflow a data structure with fixed capacity.
 */
public class CapacityOverflowException(message: String = "Overflow of collection with fixed capacity") : RuntimeException(message)

/**
 * Throws [CapacityOverflowException] with message including provided [capacity].
 */
public fun capacityOverflowException(capacity: UInt): Nothing =
    throw CapacityOverflowException("Overflow of collection with fixed capacity of $capacity")

/**
 * Represents exception that is thrown when user tries to get some nodded data structure's node that matches given conditions but there is no such element.
 */
public class NoCorrespondingNodeException(message: String = "There is no corresponding node"): NoSuchElementException(message)

/**
 * Throws [NoCorrespondingNodeException] with provided [message].
 */
public fun noCorrespondingNodeException(message: String = "There is no corresponding node"): Nothing =
    throw NoCorrespondingNodeException(message)

/**
 * Default message for set node not found exceptions.
 */
public const val NO_CORRESPONDING_SET_NODE_MESSAGE : String = "There is no node in the set corresponding to the provided element"

/**
 * Throws [NoCorrespondingNodeException] with the default set node message.
 */
public fun noCorrespondingSetNodeException(): Nothing = noCorrespondingNodeException(NO_CORRESPONDING_SET_NODE_MESSAGE)

/**
 * Represents exception that is thrown when user tries to get some [KoneMap] instance's element that matches the provided key but there is no such element.
 */
public class NoMatchingKeyException(message: String = "There is no value for requested key"): NoSuchElementException(message)

/**
 * Throws [NoMatchingKeyException] with message including provided [key].
 */
public fun noMatchingKeyException(key: Any?): Nothing =
    throw NoMatchingKeyException("There is no value for key $key")

/**
 * Represents an exception that is thrown when a user tries to access an element of an empty deque.
 */
public class EmptyDequeAccessException(message: String = "There is no elements in empty deque") : NoSuchElementException(message)

/**
 * Throws [EmptyDequeAccessException] with the default message.
 */
public fun emptyDequeAccessException(): Nothing = throw EmptyDequeAccessException()

/**
 * Represents exception that is thrown when user tries to change detached node's properties.
 */
public class DetachedNodeException(message: String = "The node is already detached, so the operation is undefined in that case.") : IllegalStateException(message)

/**
 * Throws [DetachedNodeException] with the provided [message] describing
 * that the node is already detached and doesn't support used operation.
 */
public fun detachedNodeException(message: String = "The node is already detached, so the operation is undefined in that case."): Nothing =
    throw DetachedNodeException(message)

/**
 * Represents exception that is thrown when user tries to use disposed object.
 */
public class DisposedInstanceException(message: String = "The object is already disposed, so the operation is undefined in that case.") : IllegalStateException(message)

/**
 * Throws [DisposedInstanceException] with the provided [message] describing
 * that the object is already disposed and doesn't support used operation.
 */
public fun disposedInstanceException(message: String = "The object is already disposed, so the operation is undefined in that case."): Nothing =
    throw DisposedInstanceException(message)

/**
 * Represents exception that is thrown when user tries to add more element via [KoneSeveralElementsInserter]
 * than the number of elements [KoneSeveralElementsInserter] was supposed to add.
 */
public class SeveralElementsInserterOverflowException(message: String = "Too many elements were inserted into 'KoneSeveralElementsInserter' inheritor.") : IllegalStateException(message)

/**
 * Throws [SeveralElementsInserterOverflowException] with the provided [message] describing
 * that too many elements were inserted into 'KoneSeveralElementsInserter' inheritor.
 */
public fun severalElementsInserterOverflowException(message: String = "Too many elements were inserted into 'KoneSeveralElementsInserter' inheritor."): Nothing =
    throw SeveralElementsInserterOverflowException(message)

/**
 * Represents exception that is thrown when user tries to close [KoneSeveralElementsInserter]
 * when the number of added elements is less
 * than the number of elements [KoneSeveralElementsInserter] was supposed to add.
 */
public class SeveralElementsInserterElementsLackException(message: String = "Not enough elements were inserted into 'KoneSeveralElementsInserter' inheritor.") : IllegalStateException(message)

/**
 * Throws [SeveralElementsInserterOverflowException] with the provided [message] describing
 * that not enough elements were inserted into 'KoneSeveralElementsInserter' inheritor.
 */
public fun severalElementsInserterElementsLackException(message: String = "Not enough elements were inserted into 'KoneSeveralElementsInserter' inheritor."): Nothing =
    throw SeveralElementsInserterElementsLackException(message)

/**
 * Represents exception that is thrown when user tries to move to next element of [KoneBulkElementsRemover]
 * when there is no next one (i.e. the instance already visited all elements in collection).
 */
public class NoFollowingElementInBulkElementsRemoverException(message: String = "There is no next element in the 'KoneBulkElementsRemover' inheritor.") : IllegalStateException(message)

/**
 * Throws [SeveralElementsInserterOverflowException] with the provided [message] describing
 * that there is no next element in the 'KoneBulkElementsRemover' inheritor.
 */
public fun noNextElementInBulkElementsRemoverException(message: String = "There is no next element in the 'KoneBulkElementsRemover' inheritor."): Nothing =
    throw NoFollowingElementInBulkElementsRemoverException(message)