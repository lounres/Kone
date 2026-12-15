/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.deque

import de.infix.testBalloon.framework.core.testSuite
import dev.lounres.kone.assertions.*
import dev.lounres.kone.collections.deque.implementations.KoneArrayFixedCapacityCircularDequeDescription
import dev.lounres.kone.collections.deque.implementations.KoneArrayGrowableCircularDequeDescription
import dev.lounres.kone.collections.deque.implementations.KoneArrayResizableCircularDequeDescription
import dev.lounres.kone.collections.deque.implementations.KoneListBackedDequeDescription
import dev.lounres.kone.collections.list.mutableListImplementations
import dev.lounres.kone.repeat
import kotlin.random.Random
import kotlin.random.nextUInt


/**
 * Represents common producers of [KoneDeque].
 *
 * It does not have methods but its inheritors
 * [KoneFixedCapacityDequeProducer], [KoneResizableDequeProducer], and [KoneGrowableDequeProducer] do.
 */
interface KoneDequeProducer
/**
 * Represents producers of [KoneDeque] of fixed capacity.
 */
interface KoneFixedCapacityDequeProducer : KoneDequeProducer {
    /**
     * Produces new fixed-capacity [KoneDeque] for specified [Element] type and of specified [capacity].
     */
    fun <Element> produce(capacity: UInt): KoneDeque<Element>
}
/**
 * Represents producers of resizable [KoneDeque].
 */
interface KoneResizableDequeProducer : KoneDequeProducer {
    /**
     * Produces new resizable [KoneDeque] for specified [Element] type.
     */
    fun <Element> produce(): KoneDeque<Element>
}
/**
 * Represents producers of growable [KoneDeque].
 */
interface KoneGrowableDequeProducer : KoneDequeProducer {
    /**
     * Produces new growable [KoneDeque] for specified [Element] type.
     */
    fun <Element> produce(): KoneDeque<Element>
    /**
     * Produces new growable [KoneDeque] for specified [Element] type and of specified [initialCapacity].
     */
    fun <Element> produce(initialCapacity: UInt): KoneDeque<Element>
}

/**
 * Represents structural validator for specific type of [KoneDeque].
 */
interface KoneDequeValidator {
    /**
     * Validates the [deque] using the [assertionScope] for reporting diagnostics.
     * The validation is structural in the meaning that:
     * 1. [deque] is checked to be of specific type.
     * 2. [deque]'s internal structure is validated to be correct.
     */
    context(assertionScope: AssertionScope)
    fun <Element: Any> validate(deque: KoneDeque<Element>)
}

/**
 * Represents description of specific [KoneDeque] implementation.
 */
interface DequeImplementationDescription {
    /**
     * Returns the name of the implementation class.
     */
    val name: String

    /**
     * Returns [KoneDequeProducer] of the implementation class.
     */
    val dequeProducer: KoneDequeProducer

    /**
     * Returns [KoneDequeValidator] of the implementation class.
     */
    val dequeValidator: KoneDequeValidator
}

/**
 * List of [KoneDeque] descriptions that are used in further tests.
 */
val dequeImplementations = buildList<DequeImplementationDescription> {
    // Adds descriptions of list-backed implementations based on corresponding list descriptions.
    mutableListImplementations.mapTo(this) { KoneListBackedDequeDescription(it) }
    // Adds other implementation descriptions.
    this += listOf(
        KoneArrayFixedCapacityCircularDequeDescription,
        KoneArrayGrowableCircularDequeDescription,
        KoneArrayResizableCircularDequeDescription,
    )
}

/**
 * Represents operations of [KoneDeque] on elements of type [Element].
 */
sealed interface DequeOperation<out Element> {
    /**
     * Corresponds to [KoneDeque.getFirst].
     */
    data class GetFirst<out Element>(val expected: Element) : DequeOperation<Element>
    /**
     * Corresponds to [KoneDeque.getLast].
     */
    data class GetLast<out Element>(val expected: Element) : DequeOperation<Element>
    /**
     * Corresponds to [KoneDeque.addFirst].
     */
    data class AddFirst<out Element>(val element: Element) : DequeOperation<Element>
    /**
     * Corresponds to [KoneDeque.addLast].
     */
    data class AddLast<out Element>(val element: Element) : DequeOperation<Element>
    /**
     * Corresponds to [KoneDeque.removeFirst].
     */
    data object RemoveFirst : DequeOperation<Nothing>
    /**
     * Corresponds to [KoneDeque.removeLast].
     */
    data object RemoveLast : DequeOperation<Nothing>
}

/**
 * Generates a list of random operations on am initially empty [KoneDeque].
 *
 * @param Element The type of elements.
 * @receiver [Random] provider used for deciding which kinds of operations to generate.
 * @param randomElement Random generator of elements of type [Element]
 * @param capacity If the [KoneDeque] is of fixed capacity, is the capacity or `null` otherwise.
 * @param numberOfOperations The length of the returned operations list.
 */
inline fun <Element> Random.randomDequeOperations(
    randomElement: () -> Element,
    capacity: UInt? = null,
    numberOfOperations: UInt,
): List<DequeOperation<Element>> {
    var currentDeque = listOf<Element>()
    return buildList<DequeOperation<Element>> {
        repeat(numberOfOperations) {
            when {
                currentDeque.isNotEmpty() && nextBoolean() -> {
                    add(
                        if (nextBoolean()) DequeOperation.GetFirst(expected = currentDeque.first())
                        else DequeOperation.GetLast(expected = currentDeque.last())
                    )
                }

                (capacity != null && currentDeque.size == capacity.toInt()) || (currentDeque.isNotEmpty() && nextBoolean()) -> {
                    if (nextBoolean()) {
                        add(DequeOperation.RemoveFirst)
                        currentDeque = currentDeque.subList(1, currentDeque.size)
                    } else {
                        add(DequeOperation.RemoveLast)
                        currentDeque = currentDeque.subList(0, currentDeque.size - 1)
                    }
                }

                else -> {
                    val newElement = randomElement()
                    if (nextBoolean()) {
                        add(DequeOperation.AddFirst(element = newElement))
                        currentDeque = listOf(newElement) + currentDeque
                    } else {
                        add(DequeOperation.AddLast(element = newElement))
                        currentDeque = currentDeque + listOf(newElement)
                    }
                }
            }
        }
    }
}

/**
 * [KoneDeque] implementations TestBalloon-based tests.
 */
val DequeImplementationsTest by testSuite {
    for (impl in dequeImplementations) testSuite(impl.name) {
        val producer = impl.dequeProducer
        val validator = impl.dequeValidator

        context(_: AssertionScope)
        fun <Element : Any> testKoneDequeMutabilityOperationsOn(
            data: List<DequeOperation<Element>>,
            deque: KoneDeque<Element>,
            validator: KoneDequeValidator,
        ) {
            firmly {
                withClue({ "Data: $data" }) {
                    for ([index, operation] in data.withIndex())
                        withClue({ "at iteration $index with operation $operation" }) {
                            when (operation) {
                                is DequeOperation.GetFirst<Element> -> Expect of deque.getFirst() toBe operation.expected
                                is DequeOperation.GetLast<Element> -> Expect of deque.getLast() toBe operation.expected
                                is DequeOperation.AddFirst<Element> -> deque.addFirst(operation.element)
                                is DequeOperation.AddLast<Element> -> deque.addLast(operation.element)
                                DequeOperation.RemoveFirst -> deque.removeFirst()
                                DequeOperation.RemoveLast -> deque.removeLast()
                            }
                            validator.validate(deque)
                        }
                }
            }
        }

        when (producer) {
            is KoneFixedCapacityDequeProducer -> {
                test("test mutability operations") {
                    AssertionScope {
                        repeat(1000u) {
                            val data = Random.randomDequeOperations(randomElement = { Random.nextUInt() }, capacity = 20u, numberOfOperations = 100u)
                            val deque = producer.produce<UInt>(20u)
                            testKoneDequeMutabilityOperationsOn(
                                data = data,
                                deque = deque,
                                validator = validator,
                            )
                        }
                    }
                }
            }
            is KoneResizableDequeProducer -> {
                test("test mutability operations") {
                    AssertionScope {
                        repeat(1000u) {
                            val data = Random.randomDequeOperations(randomElement = { Random.nextUInt() }, numberOfOperations = 100u)
                            val deque = producer.produce<UInt>()
                            testKoneDequeMutabilityOperationsOn(
                                data = data,
                                deque = deque,
                                validator = validator,
                            )
                        }
                    }
                }
            }
            is KoneGrowableDequeProducer -> {
                test("test mutability operations") {
                    AssertionScope {
                        repeat(1000u) {
                            val data = Random.randomDequeOperations(randomElement = { Random.nextUInt() }, numberOfOperations = 100u)
                            val deque = producer.produce<UInt>()
                            testKoneDequeMutabilityOperationsOn(
                                data = data,
                                deque = deque,
                                validator = validator,
                            )
                        }
                    }
                }
                test("test mutability operations with ensured capacity") {
                    AssertionScope {
                        repeat(1000u) {
                            val data = Random.randomDequeOperations(randomElement = { Random.nextUInt() }, numberOfOperations = 100u)
                            val deque = producer.produce<UInt>(20u)
                            testKoneDequeMutabilityOperationsOn(
                                data = data,
                                deque = deque,
                                validator = validator,
                            )
                        }
                    }
                }
            }
        }
    }
}