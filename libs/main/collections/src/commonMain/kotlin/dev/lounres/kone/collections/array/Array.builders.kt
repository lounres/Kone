/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

@file:Suppress("UNCHECKED_CAST")

package dev.lounres.kone.collections.array

import dev.lounres.kone.collections.iterable.KoneIterable
import dev.lounres.kone.collections.iterator.getAndMoveNext
import kotlinx.library.watchdog.IntentionallyBooleanParameter


// region General arrays

/**
 * Returns a [KoneMutableArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun <reified Element> KoneMutableArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Element): KoneMutableArray<Element> =
    KoneMutableArray(Array(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun <reified Element> KoneMutableArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Element): KoneMutableArray<Element> =
    if (indices.first > indices.last) KoneMutableArray(emptyArray())
    else KoneMutableArray(Array((indices.last - indices.first + 1u).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun <reified Element> KoneArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Element): KoneArray<Element> =
    KoneArray(Array(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun <reified Element> KoneArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Element): KoneArray<Element> =
    if (indices.first > indices.last) KoneArray(emptyArray())
    else KoneArray(Array((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun <reified Element> KoneMutableArray.Companion.induce(size: UInt, initialElement: Element, inducer: (index: UInt, previous: Element) -> Element): KoneMutableArray<Element> =
    if (size == 0u) KoneMutableArray(emptyArray())
    else {
        var current = initialElement
        KoneMutableArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun <reified Element> KoneMutableArray.Companion.induce(indices: UIntRange, initialElement: Element, inducer: (index: UInt, previous: Element) -> Element): KoneMutableArray<Element> =
    if (indices.first > indices.last) KoneMutableArray(emptyArray())
    else {
        var current = initialElement
        KoneMutableArray.generate(indices.last - indices.first + 1u) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun <reified Element> KoneArray.Companion.induce(size: UInt, initialElement: Element, inducer: (index: UInt, previous: Element) -> Element): KoneArray<Element> =
    if (size == 0u) KoneArray(emptyArray())
    else {
        var current = initialElement
        KoneArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun <reified Element> KoneArray.Companion.induce(indices: UIntRange, initialElement: Element, inducer: (index: UInt, previous: Element) -> Element): KoneArray<Element> =
    if (indices.first > indices.last) KoneArray(emptyArray())
    else {
        var current = initialElement
        KoneArray.generate(indices.last - indices.first + 1u) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableArray] of provided [size] filled with the [element].
 */
public inline fun <reified Element> KoneMutableArray.Companion.fill(size: UInt, element: Element): KoneMutableArray<Element> =
    KoneMutableArray.generate(size) { element }

/**
 * Returns a [KoneMutableArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public inline fun <reified Element> KoneMutableArray.Companion.fill(indices: UIntRange, element: Element): KoneMutableArray<Element> =
    KoneMutableArray.generate(indices) { element }

/**
 * Returns a [KoneArray] of provided [size] filled with the [element].
 */
public inline fun <reified Element> KoneArray.Companion.fill(size: UInt, element: Element): KoneArray<Element> =
    KoneArray.generate(size) { element }

/**
 * Returns a [KoneArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public inline fun <reified Element> KoneArray.Companion.fill(indices: UIntRange, element: Element): KoneArray<Element> =
    KoneArray.generate(indices) { element }

/**
 * Returns an empty [KoneMutableArray].
 */
public inline fun <reified Element> KoneMutableArray.Companion.empty(): KoneMutableArray<Element> = KoneMutableArray(emptyArray())

/**
 * Returns an empty [KoneArray].
 */
public inline fun <reified Element> KoneArray.Companion.empty(): KoneArray<Element> = KoneArray(emptyArray())

/**
 * Returns a [KoneMutableArray] with provided [elements].
 */
public inline fun <reified Element> KoneMutableArray.Companion.of(vararg elements: Element): KoneMutableArray<Element> =
    KoneMutableArray(elements as Array<Element>)

/**
 * Returns a [KoneArray] with provided [elements].
 */
public inline fun <reified Element> KoneArray.Companion.of(vararg elements: Element): KoneArray<Element> =
    KoneArray(elements as Array<Element>)

/**
 * Returns a [KoneMutableArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public inline fun <reified Element> KoneIterable<Element>.toKoneMutableArray(): KoneMutableArray<Element> {
    val iterator = iterator()
    return KoneMutableArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public inline fun <reified Element> KoneIterable<Element>.toKoneArray(): KoneArray<Element> {
    val iterator = iterator()
    return KoneArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Boolean

/**
 * Returns a [KoneMutableBooleanArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableBooleanArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Boolean): KoneMutableBooleanArray =
    KoneMutableBooleanArray(BooleanArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableBooleanArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableBooleanArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Boolean): KoneMutableBooleanArray =
    if (indices.first > indices.last) KoneMutableBooleanArray(BooleanArray(0))
    else KoneMutableBooleanArray(BooleanArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneBooleanArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneBooleanArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Boolean): KoneBooleanArray =
    KoneBooleanArray(BooleanArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneBooleanArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneBooleanArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Boolean): KoneBooleanArray =
    if (indices.first > indices.last) KoneBooleanArray(BooleanArray(0))
    else KoneBooleanArray(BooleanArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableBooleanArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public inline fun KoneMutableBooleanArray.Companion.induce(size: UInt, initialElement: Boolean, inducer: (index: UInt, previous: Boolean) -> Boolean): KoneMutableBooleanArray =
    if (size == 0u) KoneMutableBooleanArray(BooleanArray(0))
    else {
        var current = initialElement
        KoneMutableBooleanArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableBooleanArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public inline fun KoneMutableBooleanArray.Companion.induce(indices: UIntRange, initialElement: Boolean, inducer: (index: UInt, previous: Boolean) -> Boolean): KoneMutableBooleanArray =
    if (indices.isEmpty()) KoneMutableBooleanArray(BooleanArray(0))
    else {
        var current = initialElement
        KoneMutableBooleanArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneBooleanArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public inline fun KoneBooleanArray.Companion.induce(size: UInt, initialElement: Boolean, inducer: (index: UInt, previous: Boolean) -> Boolean): KoneBooleanArray =
    if (size == 0u) KoneBooleanArray(BooleanArray(0))
    else {
        var current = initialElement
        KoneBooleanArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneBooleanArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public inline fun KoneBooleanArray.Companion.induce(indices: UIntRange, initialElement: Boolean, inducer: (index: UInt, previous: Boolean) -> Boolean): KoneBooleanArray =
    if (indices.isEmpty()) KoneBooleanArray(BooleanArray(0))
    else {
        var current = initialElement
        KoneBooleanArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneBooleanArray] of provided [size] filled with the [element].
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public fun KoneBooleanArray.Companion.fill(size: UInt, element: Boolean = false): KoneBooleanArray =
    KoneBooleanArray(BooleanArray(size.toInt()) { element })

/**
 * Returns a [KoneBooleanArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public fun KoneBooleanArray.Companion.fill(indices: UIntRange, element: Boolean = false): KoneBooleanArray =
    KoneBooleanArray(BooleanArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneMutableBooleanArray] of provided [size] filled with the [element].
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public fun KoneMutableBooleanArray.Companion.fill(size: UInt, element: Boolean = false): KoneMutableBooleanArray =
    KoneMutableBooleanArray(BooleanArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableBooleanArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public fun KoneMutableBooleanArray.Companion.fill(indices: UIntRange, element: Boolean = false): KoneMutableBooleanArray =
    KoneMutableBooleanArray(BooleanArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableBooleanArray].
 */
public fun KoneMutableBooleanArray.Companion.empty(): KoneMutableBooleanArray = KoneMutableBooleanArray(BooleanArray(0))

/**
 * Returns an empty [KoneBooleanArray].
 */
public fun KoneBooleanArray.Companion.empty(): KoneBooleanArray = KoneBooleanArray(BooleanArray(0))

/**
 * Returns a [KoneMutableBooleanArray] with provided [elements].
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public fun KoneMutableBooleanArray.Companion.of(vararg elements: Boolean): KoneMutableBooleanArray =
    KoneMutableBooleanArray(elements)

/**
 * Returns a [KoneBooleanArray] with provided [elements].
 */
@IntentionallyBooleanParameter(reason = API_DESIGN)
public fun KoneBooleanArray.Companion.of(vararg elements: Boolean): KoneBooleanArray =
    KoneBooleanArray(elements)

/**
 * Returns a [KoneMutableBooleanArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Boolean>.toKoneMutableBooleanArray(): KoneMutableBooleanArray {
    val iterator = iterator()
    return KoneMutableBooleanArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneBooleanArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Boolean>.toKoneBooleanArray(): KoneBooleanArray {
    val iterator = iterator()
    return KoneBooleanArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Char

/**
 * Returns a [KoneMutableCharArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableCharArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Char): KoneMutableCharArray =
    KoneMutableCharArray(CharArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableCharArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableCharArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Char): KoneMutableCharArray =
    if (indices.first > indices.last) KoneMutableCharArray(CharArray(0))
    else KoneMutableCharArray(CharArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneCharArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneCharArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Char): KoneCharArray =
    KoneCharArray(CharArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneCharArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneCharArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Char): KoneCharArray =
    if (indices.first > indices.last) KoneCharArray(CharArray(0))
    else KoneCharArray(CharArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableCharArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableCharArray.Companion.induce(size: UInt, initialElement: Char, inducer: (index: UInt, previous: Char) -> Char): KoneMutableCharArray =
    if (size == 0u) KoneMutableCharArray(CharArray(0))
    else {
        var current = initialElement
        KoneMutableCharArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableCharArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableCharArray.Companion.induce(indices: UIntRange, initialElement: Char, inducer: (index: UInt, previous: Char) -> Char): KoneMutableCharArray =
    if (indices.isEmpty()) KoneMutableCharArray(CharArray(0))
    else {
        var current = initialElement
        KoneMutableCharArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneCharArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneCharArray.Companion.induce(size: UInt, initialElement: Char, inducer: (index: UInt, previous: Char) -> Char): KoneCharArray =
    if (size == 0u) KoneCharArray(CharArray(0))
    else {
        var current = initialElement
        KoneCharArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneCharArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneCharArray.Companion.induce(indices: UIntRange, initialElement: Char, inducer: (index: UInt, previous: Char) -> Char): KoneCharArray =
    if (indices.isEmpty()) KoneCharArray(CharArray(0))
    else {
        var current = initialElement
        KoneCharArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableCharArray] of provided [size] filled with the [element].
 */
public fun KoneMutableCharArray.Companion.fill(size: UInt, element: Char = '\u0000'): KoneMutableCharArray =
    KoneMutableCharArray(CharArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableCharArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableCharArray.Companion.fill(indices: UIntRange, element: Char = '\u0000'): KoneMutableCharArray =
    KoneMutableCharArray(CharArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneCharArray] of provided [size] filled with the [element].
 */
public fun KoneCharArray.Companion.fill(size: UInt, element: Char = '\u0000'): KoneCharArray =
    KoneCharArray(CharArray(size.toInt()) { element })

/**
 * Returns a [KoneCharArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneCharArray.Companion.fill(indices: UIntRange, element: Char = '\u0000'): KoneCharArray =
    KoneCharArray(CharArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableCharArray].
 */
public fun KoneMutableCharArray.Companion.empty(): KoneMutableCharArray = KoneMutableCharArray(CharArray(0))

/**
 * Returns an empty [KoneCharArray].
 */
public fun KoneCharArray.Companion.empty(): KoneCharArray = KoneCharArray(CharArray(0))

/**
 * Returns a [KoneMutableCharArray] with provided [elements].
 */
public fun KoneMutableCharArray.Companion.of(vararg elements: Char): KoneMutableCharArray =
    KoneMutableCharArray(elements)

/**
 * Returns a [KoneCharArray] with provided [elements].
 */
public fun KoneCharArray.Companion.of(vararg elements: Char): KoneCharArray =
    KoneCharArray(elements)

/**
 * Returns a [KoneMutableCharArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Char>.toKoneMutableCharArray(): KoneMutableCharArray {
    val iterator = iterator()
    return KoneMutableCharArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneCharArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Char>.toKoneCharArray(): KoneCharArray {
    val iterator = iterator()
    return KoneCharArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Byte

/**
 * Returns a [KoneMutableByteArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableByteArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Byte): KoneMutableByteArray =
    KoneMutableByteArray(ByteArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableByteArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableByteArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Byte): KoneMutableByteArray =
    if (indices.first > indices.last) KoneMutableByteArray(ByteArray(0))
    else KoneMutableByteArray(ByteArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneByteArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneByteArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Byte): KoneByteArray =
    KoneByteArray(ByteArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneByteArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneByteArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Byte): KoneByteArray =
    if (indices.first > indices.last) KoneByteArray(ByteArray(0))
    else KoneByteArray(ByteArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableByteArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableByteArray.Companion.induce(size: UInt, initialElement: Byte, inducer: (index: UInt, previous: Byte) -> Byte): KoneMutableByteArray =
    if (size == 0u) KoneMutableByteArray(ByteArray(0))
    else {
        var current = initialElement
        KoneMutableByteArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableByteArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableByteArray.Companion.induce(indices: UIntRange, initialElement: Byte, inducer: (index: UInt, previous: Byte) -> Byte): KoneMutableByteArray =
    if (indices.isEmpty()) KoneMutableByteArray(ByteArray(0))
    else {
        var current = initialElement
        KoneMutableByteArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneByteArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneByteArray.Companion.induce(size: UInt, initialElement: Byte, inducer: (index: UInt, previous: Byte) -> Byte): KoneByteArray =
    if (size == 0u) KoneByteArray(ByteArray(0))
    else {
        var current = initialElement
        KoneByteArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneByteArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneByteArray.Companion.induce(indices: UIntRange, initialElement: Byte, inducer: (index: UInt, previous: Byte) -> Byte): KoneByteArray =
    if (indices.isEmpty()) KoneByteArray(ByteArray(0))
    else {
        var current = initialElement
        KoneByteArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableByteArray] of provided [size] filled with the [element].
 */
public fun KoneMutableByteArray.Companion.fill(size: UInt, element: Byte = 0): KoneMutableByteArray =
    KoneMutableByteArray(ByteArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableByteArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableByteArray.Companion.fill(indices: UIntRange, element: Byte = 0): KoneMutableByteArray =
    KoneMutableByteArray(ByteArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneByteArray] of provided [size] filled with the [element].
 */
public fun KoneByteArray.Companion.fill(size: UInt, element: Byte = 0): KoneByteArray =
    KoneByteArray(ByteArray(size.toInt()) { element })

/**
 * Returns a [KoneByteArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneByteArray.Companion.fill(indices: UIntRange, element: Byte = 0): KoneByteArray =
    KoneByteArray(ByteArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableByteArray].
 */
public fun KoneMutableByteArray.Companion.empty(): KoneMutableByteArray = KoneMutableByteArray(ByteArray(0))

/**
 * Returns an empty [KoneByteArray].
 */
public fun KoneByteArray.Companion.empty(): KoneByteArray = KoneByteArray(ByteArray(0))

/**
 * Returns a [KoneMutableByteArray] with provided [elements].
 */
public fun KoneMutableByteArray.Companion.of(vararg elements: Byte): KoneMutableByteArray =
    KoneMutableByteArray(elements)

/**
 * Returns a [KoneByteArray] with provided [elements].
 */
public fun KoneByteArray.Companion.of(vararg elements: Byte): KoneByteArray =
    KoneByteArray(elements)

/**
 * Returns a [KoneMutableByteArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Byte>.toKoneMutableByteArray(): KoneMutableByteArray {
    val iterator = iterator()
    return KoneMutableByteArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneByteArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Byte>.toKoneByteArray(): KoneByteArray {
    val iterator = iterator()
    return KoneByteArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Short

/**
 * Returns a [KoneMutableShortArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableShortArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Short): KoneMutableShortArray =
    KoneMutableShortArray(ShortArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableShortArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableShortArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Short): KoneMutableShortArray =
    if (indices.first > indices.last) KoneMutableShortArray(ShortArray(0))
    else KoneMutableShortArray(ShortArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneShortArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneShortArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Short): KoneShortArray =
    KoneShortArray(ShortArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneShortArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneShortArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Short): KoneShortArray =
    if (indices.first > indices.last) KoneShortArray(ShortArray(0))
    else KoneShortArray(ShortArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableShortArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableShortArray.Companion.induce(size: UInt, initialElement: Short, inducer: (index: UInt, previous: Short) -> Short): KoneMutableShortArray =
    if (size == 0u) KoneMutableShortArray(ShortArray(0))
    else {
        var current = initialElement
        KoneMutableShortArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableShortArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableShortArray.Companion.induce(indices: UIntRange, initialElement: Short, inducer: (index: UInt, previous: Short) -> Short): KoneMutableShortArray =
    if (indices.isEmpty()) KoneMutableShortArray(ShortArray(0))
    else {
        var current = initialElement
        KoneMutableShortArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneShortArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneShortArray.Companion.induce(size: UInt, initialElement: Short, inducer: (index: UInt, previous: Short) -> Short): KoneShortArray =
    if (size == 0u) KoneShortArray(ShortArray(0))
    else {
        var current = initialElement
        KoneShortArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneShortArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneShortArray.Companion.induce(indices: UIntRange, initialElement: Short, inducer: (index: UInt, previous: Short) -> Short): KoneShortArray =
    if (indices.isEmpty()) KoneShortArray(ShortArray(0))
    else {
        var current = initialElement
        KoneShortArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableShortArray] of provided [size] filled with the [element].
 */
public fun KoneMutableShortArray.Companion.fill(size: UInt, element: Short = 0): KoneMutableShortArray =
    KoneMutableShortArray(ShortArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableShortArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableShortArray.Companion.fill(indices: UIntRange, element: Short = 0): KoneMutableShortArray =
    KoneMutableShortArray(ShortArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneShortArray] of provided [size] filled with the [element].
 */
public fun KoneShortArray.Companion.fill(size: UInt, element: Short = 0): KoneShortArray =
    KoneShortArray(ShortArray(size.toInt()) { element })

/**
 * Returns a [KoneShortArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneShortArray.Companion.fill(indices: UIntRange, element: Short = 0): KoneShortArray =
    KoneShortArray(ShortArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableShortArray].
 */
public fun KoneMutableShortArray.Companion.empty(): KoneMutableShortArray = KoneMutableShortArray(ShortArray(0))

/**
 * Returns an empty [KoneShortArray].
 */
public fun KoneShortArray.Companion.empty(): KoneShortArray = KoneShortArray(ShortArray(0))

/**
 * Returns a [KoneMutableShortArray] with provided [elements].
 */
public fun KoneMutableShortArray.Companion.of(vararg elements: Short): KoneMutableShortArray =
    KoneMutableShortArray(elements)

/**
 * Returns a [KoneShortArray] with provided [elements].
 */
public fun KoneShortArray.Companion.of(vararg elements: Short): KoneShortArray =
    KoneShortArray(elements)

/**
 * Returns a [KoneMutableShortArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Short>.toKoneMutableShortArray(): KoneMutableShortArray {
    val iterator = iterator()
    return KoneMutableShortArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneShortArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Short>.toKoneShortArray(): KoneShortArray {
    val iterator = iterator()
    return KoneShortArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Int

/**
 * Returns a [KoneMutableIntArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableIntArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Int): KoneMutableIntArray =
    KoneMutableIntArray(IntArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableIntArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableIntArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Int): KoneMutableIntArray =
    if (indices.first > indices.last) KoneMutableIntArray(IntArray(0))
    else KoneMutableIntArray(IntArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneIntArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneIntArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Int): KoneIntArray =
    KoneIntArray(IntArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneIntArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneIntArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Int): KoneIntArray =
    if (indices.first > indices.last) KoneIntArray(IntArray(0))
    else KoneIntArray(IntArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableIntArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableIntArray.Companion.induce(size: UInt, initialElement: Int, inducer: (index: UInt, previous: Int) -> Int): KoneMutableIntArray =
    if (size == 0u) KoneMutableIntArray(IntArray(0))
    else {
        var current = initialElement
        KoneMutableIntArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableIntArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableIntArray.Companion.induce(indices: UIntRange, initialElement: Int, inducer: (index: UInt, previous: Int) -> Int): KoneMutableIntArray =
    if (indices.isEmpty()) KoneMutableIntArray(IntArray(0))
    else {
        var current = initialElement
        KoneMutableIntArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneIntArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneIntArray.Companion.induce(size: UInt, initialElement: Int, inducer: (index: UInt, previous: Int) -> Int): KoneIntArray =
    if (size == 0u) KoneIntArray(IntArray(0))
    else {
        var current = initialElement
        KoneIntArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneIntArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneIntArray.Companion.induce(indices: UIntRange, initialElement: Int, inducer: (index: UInt, previous: Int) -> Int): KoneIntArray =
    if (indices.isEmpty()) KoneIntArray(IntArray(0))
    else {
        var current = initialElement
        KoneIntArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableIntArray] of provided [size] filled with the [element].
 */
public fun KoneMutableIntArray.Companion.fill(size: UInt, element: Int = 0): KoneMutableIntArray =
    KoneMutableIntArray(IntArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableIntArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableIntArray.Companion.fill(indices: UIntRange, element: Int = 0): KoneMutableIntArray =
    KoneMutableIntArray(IntArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneIntArray] of provided [size] filled with the [element].
 */
public fun KoneIntArray.Companion.fill(size: UInt, element: Int = 0): KoneIntArray =
    KoneIntArray(IntArray(size.toInt()) { element })

/**
 * Returns a [KoneIntArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneIntArray.Companion.fill(indices: UIntRange, element: Int = 0): KoneIntArray =
    KoneIntArray(IntArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableIntArray].
 */
public fun KoneMutableIntArray.Companion.empty(): KoneMutableIntArray = KoneMutableIntArray(IntArray(0))

/**
 * Returns an empty [KoneIntArray].
 */
public fun KoneIntArray.Companion.empty(): KoneIntArray = KoneIntArray(IntArray(0))

/**
 * Returns a [KoneMutableIntArray] with provided [elements].
 */
public fun KoneMutableIntArray.Companion.of(vararg elements: Int): KoneMutableIntArray =
    KoneMutableIntArray(elements)

/**
 * Returns a [KoneIntArray] with provided [elements].
 */
public fun KoneIntArray.Companion.of(vararg elements: Int): KoneIntArray =
    KoneIntArray(elements)

/**
 * Returns a [KoneMutableIntArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Int>.toKoneMutableIntArray(): KoneMutableIntArray {
    val iterator = iterator()
    return KoneMutableIntArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneIntArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Int>.toKoneIntArray(): KoneIntArray {
    val iterator = iterator()
    return KoneIntArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Long

/**
 * Returns a [KoneMutableLongArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableLongArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Long): KoneMutableLongArray =
    KoneMutableLongArray(LongArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableLongArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableLongArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Long): KoneMutableLongArray =
    if (indices.first > indices.last) KoneMutableLongArray(LongArray(0))
    else KoneMutableLongArray(LongArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneLongArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneLongArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Long): KoneLongArray =
    KoneLongArray(LongArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneLongArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneLongArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Long): KoneLongArray =
    if (indices.first > indices.last) KoneLongArray(LongArray(0))
    else KoneLongArray(LongArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableLongArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableLongArray.Companion.induce(size: UInt, initialElement: Long, inducer: (index: UInt, previous: Long) -> Long): KoneMutableLongArray =
    if (size == 0u) KoneMutableLongArray(LongArray(0))
    else {
        var current = initialElement
        KoneMutableLongArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableLongArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableLongArray.Companion.induce(indices: UIntRange, initialElement: Long, inducer: (index: UInt, previous: Long) -> Long): KoneMutableLongArray =
    if (indices.isEmpty()) KoneMutableLongArray(LongArray(0))
    else {
        var current = initialElement
        KoneMutableLongArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneLongArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneLongArray.Companion.induce(size: UInt, initialElement: Long, inducer: (index: UInt, previous: Long) -> Long): KoneLongArray =
    if (size == 0u) KoneLongArray(LongArray(0))
    else {
        var current = initialElement
        KoneLongArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneLongArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneLongArray.Companion.induce(indices: UIntRange, initialElement: Long, inducer: (index: UInt, previous: Long) -> Long): KoneLongArray =
    if (indices.isEmpty()) KoneLongArray(LongArray(0))
    else {
        var current = initialElement
        KoneLongArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableLongArray] of provided [size] filled with the [element].
 */
public fun KoneMutableLongArray.Companion.fill(size: UInt, element: Long = 0): KoneMutableLongArray =
    KoneMutableLongArray(LongArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableLongArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableLongArray.Companion.fill(indices: UIntRange, element: Long = 0): KoneMutableLongArray =
    KoneMutableLongArray(LongArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneLongArray] of provided [size] filled with the [element].
 */
public fun KoneLongArray.Companion.fill(size: UInt, element: Long = 0): KoneLongArray =
    KoneLongArray(LongArray(size.toInt()) { element })

/**
 * Returns a [KoneLongArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneLongArray.Companion.fill(indices: UIntRange, element: Long = 0): KoneLongArray =
    KoneLongArray(LongArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableLongArray].
 */
public fun KoneMutableLongArray.Companion.empty(): KoneMutableLongArray = KoneMutableLongArray(LongArray(0))

/**
 * Returns an empty [KoneLongArray].
 */
public fun KoneLongArray.Companion.empty(): KoneLongArray = KoneLongArray(LongArray(0))

/**
 * Returns a [KoneMutableLongArray] with provided [elements].
 */
public fun KoneMutableLongArray.Companion.of(vararg elements: Long): KoneMutableLongArray =
    KoneMutableLongArray(elements)

/**
 * Returns a [KoneLongArray] with provided [elements].
 */
public fun KoneLongArray.Companion.of(vararg elements: Long): KoneLongArray =
    KoneLongArray(elements)

/**
 * Returns a [KoneMutableLongArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Long>.toKoneMutableLongArray(): KoneMutableLongArray {
    val iterator = iterator()
    return KoneMutableLongArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneLongArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Long>.toKoneLongArray(): KoneLongArray {
    val iterator = iterator()
    return KoneLongArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Float

/**
 * Returns a [KoneMutableFloatArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableFloatArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Float): KoneMutableFloatArray =
    KoneMutableFloatArray(FloatArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableFloatArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableFloatArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Float): KoneMutableFloatArray =
    if (indices.first > indices.last) KoneMutableFloatArray(FloatArray(0))
    else KoneMutableFloatArray(FloatArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneFloatArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneFloatArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Float): KoneFloatArray =
    KoneFloatArray(FloatArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneFloatArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneFloatArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Float): KoneFloatArray =
    if (indices.first > indices.last) KoneFloatArray(FloatArray(0))
    else KoneFloatArray(FloatArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableFloatArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableFloatArray.Companion.induce(size: UInt, initialElement: Float, inducer: (index: UInt, previous: Float) -> Float): KoneMutableFloatArray =
    if (size == 0u) KoneMutableFloatArray(FloatArray(0))
    else {
        var current = initialElement
        KoneMutableFloatArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableFloatArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableFloatArray.Companion.induce(indices: UIntRange, initialElement: Float, inducer: (index: UInt, previous: Float) -> Float): KoneMutableFloatArray =
    if (indices.isEmpty()) KoneMutableFloatArray(FloatArray(0))
    else {
        var current = initialElement
        KoneMutableFloatArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneFloatArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneFloatArray.Companion.induce(size: UInt, initialElement: Float, inducer: (index: UInt, previous: Float) -> Float): KoneFloatArray =
    if (size == 0u) KoneFloatArray(FloatArray(0))
    else {
        var current = initialElement
        KoneFloatArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneFloatArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneFloatArray.Companion.induce(indices: UIntRange, initialElement: Float, inducer: (index: UInt, previous: Float) -> Float): KoneFloatArray =
    if (indices.isEmpty()) KoneFloatArray(FloatArray(0))
    else {
        var current = initialElement
        KoneFloatArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableFloatArray] of provided [size] filled with the [element].
 */
public fun KoneMutableFloatArray.Companion.fill(size: UInt, element: Float = 0.0f): KoneMutableFloatArray =
    KoneMutableFloatArray(FloatArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableFloatArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableFloatArray.Companion.fill(indices: UIntRange, element: Float = 0.0f): KoneMutableFloatArray =
    KoneMutableFloatArray(FloatArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneFloatArray] of provided [size] filled with the [element].
 */
public fun KoneFloatArray.Companion.fill(size: UInt, element: Float = 0.0f): KoneFloatArray =
    KoneFloatArray(FloatArray(size.toInt()) { element })

/**
 * Returns a [KoneFloatArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneFloatArray.Companion.fill(indices: UIntRange, element: Float = 0.0f): KoneFloatArray =
    KoneFloatArray(FloatArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableFloatArray].
 */
public fun KoneMutableFloatArray.Companion.empty(): KoneMutableFloatArray = KoneMutableFloatArray(FloatArray(0))

/**
 * Returns an empty [KoneFloatArray].
 */
public fun KoneFloatArray.Companion.empty(): KoneFloatArray = KoneFloatArray(FloatArray(0))

/**
 * Returns a [KoneMutableFloatArray] with provided [elements].
 */
public fun KoneMutableFloatArray.Companion.of(vararg elements: Float): KoneMutableFloatArray =
    KoneMutableFloatArray(elements)

/**
 * Returns a [KoneFloatArray] with provided [elements].
 */
public fun KoneFloatArray.Companion.of(vararg elements: Float): KoneFloatArray =
    KoneFloatArray(elements)

/**
 * Returns a [KoneMutableFloatArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Float>.toKoneMutableFloatArray(): KoneMutableFloatArray {
    val iterator = iterator()
    return KoneMutableFloatArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneFloatArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Float>.toKoneFloatArray(): KoneFloatArray {
    val iterator = iterator()
    return KoneFloatArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region Double

/**
 * Returns a [KoneMutableDoubleArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableDoubleArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Double): KoneMutableDoubleArray =
    KoneMutableDoubleArray(DoubleArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableDoubleArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableDoubleArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Double): KoneMutableDoubleArray =
    if (indices.first > indices.last) KoneMutableDoubleArray(DoubleArray(0))
    else KoneMutableDoubleArray(DoubleArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneDoubleArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneDoubleArray.Companion.generate(size: UInt, initializer: (index: UInt) -> Double): KoneDoubleArray =
    KoneDoubleArray(DoubleArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneDoubleArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneDoubleArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> Double): KoneDoubleArray =
    if (indices.first > indices.last) KoneDoubleArray(DoubleArray(0))
    else KoneDoubleArray(DoubleArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableDoubleArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableDoubleArray.Companion.induce(size: UInt, initialElement: Double, inducer: (index: UInt, previous: Double) -> Double): KoneMutableDoubleArray =
    if (size == 0u) KoneMutableDoubleArray(DoubleArray(0))
    else {
        var current = initialElement
        KoneMutableDoubleArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableDoubleArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableDoubleArray.Companion.induce(indices: UIntRange, initialElement: Double, inducer: (index: UInt, previous: Double) -> Double): KoneMutableDoubleArray =
    if (indices.isEmpty()) KoneMutableDoubleArray(DoubleArray(0))
    else {
        var current = initialElement
        KoneMutableDoubleArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneDoubleArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneDoubleArray.Companion.induce(size: UInt, initialElement: Double, inducer: (index: UInt, previous: Double) -> Double): KoneDoubleArray =
    if (size == 0u) KoneDoubleArray(DoubleArray(0))
    else {
        var current = initialElement
        KoneDoubleArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneDoubleArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneDoubleArray.Companion.induce(indices: UIntRange, initialElement: Double, inducer: (index: UInt, previous: Double) -> Double): KoneDoubleArray =
    if (indices.isEmpty()) KoneDoubleArray(DoubleArray(0))
    else {
        var current = initialElement
        KoneDoubleArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableDoubleArray] of provided [size] filled with the [element].
 */
public fun KoneMutableDoubleArray.Companion.fill(size: UInt, element: Double = 0.0): KoneMutableDoubleArray =
    KoneMutableDoubleArray(DoubleArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableDoubleArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableDoubleArray.Companion.fill(indices: UIntRange, element: Double = 0.0): KoneMutableDoubleArray =
    KoneMutableDoubleArray(DoubleArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneDoubleArray] of provided [size] filled with the [element].
 */
public fun KoneDoubleArray.Companion.fill(size: UInt, element: Double = 0.0): KoneDoubleArray =
    KoneDoubleArray(DoubleArray(size.toInt()) { element })

/**
 * Returns a [KoneDoubleArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneDoubleArray.Companion.fill(indices: UIntRange, element: Double = 0.0): KoneDoubleArray =
    KoneDoubleArray(DoubleArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableDoubleArray].
 */
public fun KoneMutableDoubleArray.Companion.empty(): KoneMutableDoubleArray = KoneMutableDoubleArray(DoubleArray(0))

/**
 * Returns an empty [KoneDoubleArray].
 */
public fun KoneDoubleArray.Companion.empty(): KoneDoubleArray = KoneDoubleArray(DoubleArray(0))

/**
 * Returns a [KoneMutableDoubleArray] with provided [elements].
 */
public fun KoneMutableDoubleArray.Companion.of(vararg elements: Double): KoneMutableDoubleArray =
    KoneMutableDoubleArray(elements)

/**
 * Returns a [KoneDoubleArray] with provided [elements].
 */
public fun KoneDoubleArray.Companion.of(vararg elements: Double): KoneDoubleArray =
    KoneDoubleArray(elements)

/**
 * Returns a [KoneMutableDoubleArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Double>.toKoneMutableDoubleArray(): KoneMutableDoubleArray {
    val iterator = iterator()
    return KoneMutableDoubleArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneDoubleArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<Double>.toKoneDoubleArray(): KoneDoubleArray {
    val iterator = iterator()
    return KoneDoubleArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region UByte

/**
 * Returns a [KoneMutableUByteArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableUByteArray.Companion.generate(size: UInt, initializer: (index: UInt) -> UByte): KoneMutableUByteArray =
    KoneMutableUByteArray(UByteArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableUByteArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableUByteArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> UByte): KoneMutableUByteArray =
    if (indices.first > indices.last) KoneMutableUByteArray(UByteArray(0))
    else KoneMutableUByteArray(UByteArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneUByteArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneUByteArray.Companion.generate(size: UInt, initializer: (index: UInt) -> UByte): KoneUByteArray =
    KoneUByteArray(UByteArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneUByteArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneUByteArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> UByte): KoneUByteArray =
    if (indices.first > indices.last) KoneUByteArray(UByteArray(0))
    else KoneUByteArray(UByteArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableUByteArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableUByteArray.Companion.induce(size: UInt, initialElement: UByte, inducer: (index: UInt, previous: UByte) -> UByte): KoneMutableUByteArray =
    if (size == 0u) KoneMutableUByteArray(UByteArray(0))
    else {
        var current = initialElement
        KoneMutableUByteArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableUByteArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableUByteArray.Companion.induce(indices: UIntRange, initialElement: UByte, inducer: (index: UInt, previous: UByte) -> UByte): KoneMutableUByteArray =
    if (indices.isEmpty()) KoneMutableUByteArray(UByteArray(0))
    else {
        var current = initialElement
        KoneMutableUByteArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneUByteArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneUByteArray.Companion.induce(size: UInt, initialElement: UByte, inducer: (index: UInt, previous: UByte) -> UByte): KoneUByteArray =
    if (size == 0u) KoneUByteArray(UByteArray(0))
    else {
        var current = initialElement
        KoneUByteArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneUByteArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneUByteArray.Companion.induce(indices: UIntRange, initialElement: UByte, inducer: (index: UInt, previous: UByte) -> UByte): KoneUByteArray =
    if (indices.isEmpty()) KoneUByteArray(UByteArray(0))
    else {
        var current = initialElement
        KoneUByteArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableUByteArray] of provided [size] filled with the [element].
 */
public fun KoneMutableUByteArray.Companion.fill(size: UInt, element: UByte = 0u): KoneMutableUByteArray =
    KoneMutableUByteArray(UByteArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableUByteArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableUByteArray.Companion.fill(indices: UIntRange, element: UByte = 0u): KoneMutableUByteArray =
    KoneMutableUByteArray(UByteArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneUByteArray] of provided [size] filled with the [element].
 */
public fun KoneUByteArray.Companion.fill(size: UInt, element: UByte = 0u): KoneUByteArray =
    KoneUByteArray(UByteArray(size.toInt()) { element })

/**
 * Returns a [KoneUByteArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneUByteArray.Companion.fill(indices: UIntRange, element: UByte = 0u): KoneUByteArray =
    KoneUByteArray(UByteArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableUByteArray].
 */
public fun KoneMutableUByteArray.Companion.empty(): KoneMutableUByteArray = KoneMutableUByteArray(UByteArray(0))

/**
 * Returns an empty [KoneUByteArray].
 */
public fun KoneUByteArray.Companion.empty(): KoneUByteArray = KoneUByteArray(UByteArray(0))

/**
 * Returns a [KoneMutableUByteArray] with provided [elements].
 */
public fun KoneMutableUByteArray.Companion.of(vararg elements: UByte): KoneMutableUByteArray =
    KoneMutableUByteArray(elements)

/**
 * Returns a [KoneUByteArray] with provided [elements].
 */
public fun KoneUByteArray.Companion.of(vararg elements: UByte): KoneUByteArray =
    KoneUByteArray(elements)

/**
 * Returns a [KoneMutableUByteArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<UByte>.toKoneMutableUByteArray(): KoneMutableUByteArray {
    val iterator = iterator()
    return KoneMutableUByteArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneUByteArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<UByte>.toKoneUByteArray(): KoneUByteArray {
    val iterator = iterator()
    return KoneUByteArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region UShort

/**
 * Returns a [KoneMutableUShortArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableUShortArray.Companion.generate(size: UInt, initializer: (index: UInt) -> UShort): KoneMutableUShortArray =
    KoneMutableUShortArray(UShortArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableUShortArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableUShortArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> UShort): KoneMutableUShortArray =
    if (indices.first > indices.last) KoneMutableUShortArray(UShortArray(0))
    else KoneMutableUShortArray(UShortArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneUShortArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneUShortArray.Companion.generate(size: UInt, initializer: (index: UInt) -> UShort): KoneUShortArray =
    KoneUShortArray(UShortArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneUShortArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneUShortArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> UShort): KoneUShortArray =
    if (indices.first > indices.last) KoneUShortArray(UShortArray(0))
    else KoneUShortArray(UShortArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableUShortArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableUShortArray.Companion.induce(size: UInt, initialElement: UShort, inducer: (index: UInt, previous: UShort) -> UShort): KoneMutableUShortArray =
    if (size == 0u) KoneMutableUShortArray(UShortArray(0))
    else {
        var current = initialElement
        KoneMutableUShortArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableUShortArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableUShortArray.Companion.induce(indices: UIntRange, initialElement: UShort, inducer: (index: UInt, previous: UShort) -> UShort): KoneMutableUShortArray =
    if (indices.isEmpty()) KoneMutableUShortArray(UShortArray(0))
    else {
        var current = initialElement
        KoneMutableUShortArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneUShortArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneUShortArray.Companion.induce(size: UInt, initialElement: UShort, inducer: (index: UInt, previous: UShort) -> UShort): KoneUShortArray =
    if (size == 0u) KoneUShortArray(UShortArray(0))
    else {
        var current = initialElement
        KoneUShortArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneUShortArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneUShortArray.Companion.induce(indices: UIntRange, initialElement: UShort, inducer: (index: UInt, previous: UShort) -> UShort): KoneUShortArray =
    if (indices.isEmpty()) KoneUShortArray(UShortArray(0))
    else {
        var current = initialElement
        KoneUShortArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableUShortArray] of provided [size] filled with the [element].
 */
public fun KoneMutableUShortArray.Companion.fill(size: UInt, element: UShort = 0u): KoneMutableUShortArray =
    KoneMutableUShortArray(UShortArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableUShortArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableUShortArray.Companion.fill(indices: UIntRange, element: UShort = 0u): KoneMutableUShortArray =
    KoneMutableUShortArray(UShortArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneUShortArray] of provided [size] filled with the [element].
 */
public fun KoneUShortArray.Companion.fill(size: UInt, element: UShort = 0u): KoneUShortArray =
    KoneUShortArray(UShortArray(size.toInt()) { element })

/**
 * Returns a [KoneUShortArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneUShortArray.Companion.fill(indices: UIntRange, element: UShort = 0u): KoneUShortArray =
    KoneUShortArray(UShortArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableUShortArray].
 */
public fun KoneMutableUShortArray.Companion.empty(): KoneMutableUShortArray = KoneMutableUShortArray(UShortArray(0))

/**
 * Returns an empty [KoneUShortArray].
 */
public fun KoneUShortArray.Companion.empty(): KoneUShortArray = KoneUShortArray(UShortArray(0))

/**
 * Returns a [KoneMutableUShortArray] with provided [elements].
 */
public fun KoneMutableUShortArray.Companion.of(vararg elements: UShort): KoneMutableUShortArray =
    KoneMutableUShortArray(elements)

/**
 * Returns a [KoneUShortArray] with provided [elements].
 */
public fun KoneUShortArray.Companion.of(vararg elements: UShort): KoneUShortArray =
    KoneUShortArray(elements)

/**
 * Returns a [KoneMutableUShortArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<UShort>.toKoneMutableUShortArray(): KoneMutableUShortArray {
    val iterator = iterator()
    return KoneMutableUShortArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneUShortArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<UShort>.toKoneUShortArray(): KoneUShortArray {
    val iterator = iterator()
    return KoneUShortArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region UInt

/**
 * Returns a [KoneMutableUIntArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableUIntArray.Companion.generate(size: UInt, initializer: (index: UInt) -> UInt): KoneMutableUIntArray =
    KoneMutableUIntArray(UIntArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableUIntArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableUIntArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> UInt): KoneMutableUIntArray =
    if (indices.first > indices.last) KoneMutableUIntArray(UIntArray(0))
    else KoneMutableUIntArray(UIntArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneUIntArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneUIntArray.Companion.generate(size: UInt, initializer: (index: UInt) -> UInt): KoneUIntArray =
    KoneUIntArray(UIntArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneUIntArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneUIntArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> UInt): KoneUIntArray =
    if (indices.first > indices.last) KoneUIntArray(UIntArray(0))
    else KoneUIntArray(UIntArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableUIntArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableUIntArray.Companion.induce(size: UInt, initialElement: UInt, inducer: (index: UInt, previous: UInt) -> UInt): KoneMutableUIntArray =
    if (size == 0u) KoneMutableUIntArray(UIntArray(0))
    else {
        var current = initialElement
        KoneMutableUIntArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableUIntArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableUIntArray.Companion.induce(indices: UIntRange, initialElement: UInt, inducer: (index: UInt, previous: UInt) -> UInt): KoneMutableUIntArray =
    if (indices.isEmpty()) KoneMutableUIntArray(UIntArray(0))
    else {
        var current = initialElement
        KoneMutableUIntArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneUIntArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneUIntArray.Companion.induce(size: UInt, initialElement: UInt, inducer: (index: UInt, previous: UInt) -> UInt): KoneUIntArray =
    if (size == 0u) KoneUIntArray(UIntArray(0))
    else {
        var current = initialElement
        KoneUIntArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneUIntArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneUIntArray.Companion.induce(indices: UIntRange, initialElement: UInt, inducer: (index: UInt, previous: UInt) -> UInt): KoneUIntArray =
    if (indices.isEmpty()) KoneUIntArray(UIntArray(0))
    else {
        var current = initialElement
        KoneUIntArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableUIntArray] of provided [size] filled with the [element].
 */
public fun KoneMutableUIntArray.Companion.fill(size: UInt, element: UInt = 0u): KoneMutableUIntArray =
    KoneMutableUIntArray(UIntArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableUIntArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableUIntArray.Companion.fill(indices: UIntRange, element: UInt = 0u): KoneMutableUIntArray =
    KoneMutableUIntArray(UIntArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneUIntArray] of provided [size] filled with the [element].
 */
public fun KoneUIntArray.Companion.fill(size: UInt, element: UInt = 0u): KoneUIntArray =
    KoneUIntArray(UIntArray(size.toInt()) { element })

/**
 * Returns a [KoneUIntArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneUIntArray.Companion.fill(indices: UIntRange, element: UInt = 0u): KoneUIntArray =
    KoneUIntArray(UIntArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableUIntArray].
 */
public fun KoneMutableUIntArray.Companion.empty(): KoneMutableUIntArray = KoneMutableUIntArray(UIntArray(0))

/**
 * Returns an empty [KoneUIntArray].
 */
public fun KoneUIntArray.Companion.empty(): KoneUIntArray = KoneUIntArray(UIntArray(0))

/**
 * Returns a [KoneMutableUIntArray] with provided [elements].
 */
public fun KoneMutableUIntArray.Companion.of(vararg elements: UInt): KoneMutableUIntArray =
    KoneMutableUIntArray(elements)

/**
 * Returns a [KoneUIntArray] with provided [elements].
 */
public fun KoneUIntArray.Companion.of(vararg elements: UInt): KoneUIntArray =
    KoneUIntArray(elements)

/**
 * Returns a [KoneMutableUIntArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<UInt>.toKoneMutableUIntArray(): KoneMutableUIntArray {
    val iterator = iterator()
    return KoneMutableUIntArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneUIntArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<UInt>.toKoneUIntArray(): KoneUIntArray {
    val iterator = iterator()
    return KoneUIntArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion

// region ULong

/**
 * Returns a [KoneMutableULongArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneMutableULongArray.Companion.generate(size: UInt, initializer: (index: UInt) -> ULong): KoneMutableULongArray =
    KoneMutableULongArray(ULongArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneMutableULongArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneMutableULongArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> ULong): KoneMutableULongArray =
    if (indices.first > indices.last) KoneMutableULongArray(ULongArray(0))
    else KoneMutableULongArray(ULongArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneULongArray] of provided [size] of elements produced by the [initializer].
 *
 * The element with index `i` (from `0` to [size] exclusive) is `initializer(i)`.
 * All [initializer] invocations are computed consecutively on values from `0` to [size] exclusive
 * in their order starting with `0`.
 */
public inline fun KoneULongArray.Companion.generate(size: UInt, initializer: (index: UInt) -> ULong): KoneULongArray =
    KoneULongArray(ULongArray(size.toInt()) { initializer(it.toUInt()) })

/**
 * Returns a [KoneULongArray] of elements produced by the [initializer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The element with index `i` (from `0` to `size` exclusive) is `initializer(I)`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive).
 * All [initializer] invocations are computed consecutively on values from `indices.first` to `indices.last` inclusive
 * in their order starting with `indices.first`.
 */
public inline fun KoneULongArray.Companion.generate(indices: UIntRange, initializer: (index: UInt) -> ULong): KoneULongArray =
    if (indices.first > indices.last) KoneULongArray(ULongArray(0))
    else KoneULongArray(ULongArray((indices.last + 1u - indices.first).toInt()) { initializer(it.toUInt() + indices.first) })

/**
 * Returns a [KoneMutableULongArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneMutableULongArray.Companion.induce(size: UInt, initialElement: ULong, inducer: (index: UInt, previous: ULong) -> ULong): KoneMutableULongArray =
    if (size == 0u) KoneMutableULongArray(ULongArray(0))
    else {
        var current = initialElement
        KoneMutableULongArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableULongArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneMutableULongArray.Companion.induce(indices: UIntRange, initialElement: ULong, inducer: (index: UInt, previous: ULong) -> ULong): KoneMutableULongArray =
    if (indices.isEmpty()) KoneMutableULongArray(ULongArray(0))
    else {
        var current = initialElement
        KoneMutableULongArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneULongArray] of provided [size] of elements induced by the [inducer].
 *
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `1` to [size] exclusive) is `inducer(i, a[i-1])`
 * where `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `1` to [size] exclusive
 * in their order starting with `1`.
 */
public inline fun KoneULongArray.Companion.induce(size: UInt, initialElement: ULong, inducer: (index: UInt, previous: ULong) -> ULong): KoneULongArray =
    if (size == 0u) KoneULongArray(ULongArray(0))
    else {
        var current = initialElement
        KoneULongArray.generate(size) { if (it == 0u) current else inducer(it, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneULongArray] of elements induced by the [inducer] on indices from [indices].
 *
 * The size of the array is `indices.last - indices.first + 1u`;
 * if the value is non-positive, an empty array is returned.
 * The first element (if there is one) is [initialElement].
 * The element with index `i` (from `0` to `size` exclusive) is `inducer(I, a[i-1])`
 * where `I` is `i`-th element in [indices] (from `indices.first` to `indices.last` inclusive)
 * and `a[i-1]` denotes previous element in the array.
 * All [inducer] invocations are computed consecutively on values from `indices.first + 1u` to `indices.last` inclusive
 * in their order starting with `indices.first + 1u`.
 */
public inline fun KoneULongArray.Companion.induce(indices: UIntRange, initialElement: ULong, inducer: (index: UInt, previous: ULong) -> ULong): KoneULongArray =
    if (indices.isEmpty()) KoneULongArray(ULongArray(0))
    else {
        var current = initialElement
        KoneULongArray.generate(indices.last + 1u - indices.first) { if (it == 0u) current else inducer(it + indices.first, current).also { new -> current = new } }
    }

/**
 * Returns a [KoneMutableULongArray] of provided [size] filled with the [element].
 */
public fun KoneMutableULongArray.Companion.fill(size: UInt, element: ULong = 0u): KoneMutableULongArray =
    KoneMutableULongArray(ULongArray(size.toInt()) { element })

/**
 * Returns a [KoneMutableULongArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneMutableULongArray.Companion.fill(indices: UIntRange, element: ULong = 0u): KoneMutableULongArray =
    KoneMutableULongArray(ULongArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns a [KoneULongArray] of provided [size] filled with the [element].
 */
public fun KoneULongArray.Companion.fill(size: UInt, element: ULong = 0u): KoneULongArray =
    KoneULongArray(ULongArray(size.toInt()) { element })

/**
 * Returns a [KoneULongArray] of size `indices.last - indices.first + 1u` filled with the [element].
 *
 * If the "size" is non-positive, an empty array is returned.
 */
public fun KoneULongArray.Companion.fill(indices: UIntRange, element: ULong = 0u): KoneULongArray =
    KoneULongArray(ULongArray((indices.last + 1u - indices.first).toInt()) { element })

/**
 * Returns an empty [KoneMutableULongArray].
 */
public fun KoneMutableULongArray.Companion.empty(): KoneMutableULongArray = KoneMutableULongArray(ULongArray(0))

/**
 * Returns an empty [KoneULongArray].
 */
public fun KoneULongArray.Companion.empty(): KoneULongArray = KoneULongArray(ULongArray(0))

/**
 * Returns a [KoneMutableULongArray] with provided [elements].
 */
public fun KoneMutableULongArray.Companion.of(vararg elements: ULong): KoneMutableULongArray =
    KoneMutableULongArray(elements)

/**
 * Returns a [KoneULongArray] with provided [elements].
 */
public fun KoneULongArray.Companion.of(vararg elements: ULong): KoneULongArray =
    KoneULongArray(elements)

/**
 * Returns a [KoneMutableULongArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<ULong>.toKoneMutableULongArray(): KoneMutableULongArray {
    val iterator = iterator()
    return KoneMutableULongArray.generate(size) { iterator.getAndMoveNext() }
}

/**
 * Returns a [KoneULongArray] with elements from the iterable.
 *
 * The [KoneIterable]'s [size][KoneIterable.size] is used as a size of the new array.
 * The content is retrieved by iterating over the iterable.
 */
public fun KoneIterable<ULong>.toKoneULongArray(): KoneULongArray {
    val iterator = iterator()
    return KoneULongArray.generate(size) { iterator.getAndMoveNext() }
}

// endregion