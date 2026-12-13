/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.relations


/**
 * Default [Equality] implementation that delegates the comparison to [Any.equals].
 */
internal object DefaultEquality: Equality<Any?> {
    override fun Any?.equalsTo(other: Any?): Boolean = this == other
}

/**
 * [Equality] implementation that delegates the comparison to reference equality.
 */
internal object AbsoluteEquality: Equality<Any?> {
    override fun Any?.equalsTo(other: Any?): Boolean = this === other
}

/**
 * [Equality] implementation that always returns `true`.
 */
internal object AlwaysAcceptingEquality: Equality<Any?> {
    override fun Any?.equalsTo(other: Any?): Boolean = true
}

/**
 * [Equality] implementation that always returns `false`.
 */
internal object AlwaysDenyingEquality: Equality<Any?> {
    override fun Any?.equalsTo(other: Any?): Boolean = false
}

/**
 * Default [Hashing] implementation that delegates hashing to [Any.hashCode].
 */
internal object DefaultHashing: Hashing<Any?> {
    override fun Any?.hash(): Int = this.hashCode()
}

/**
 * Default [Order] implementation on [Comparable]s that delegates comparison to the [Comparable]s' own comparison.
 */
@Suppress("UNCHECKED_CAST")
@PublishedApi
internal object DefaultOrderOnComparables: Order<Any?> {
    override fun Any?.compareWith(other: Any?): ComparisonResult =
        (this as Comparable<Any?>).compareTo(other).asComparisonResult()
}

/**
 * Default [Comparator] implementation on [Comparable]s that delegates comparison to the [Comparable]s' own comparison.
 */
@Suppress("UNCHECKED_CAST")
@PublishedApi
internal object DefaultComparatorOnComparables: Comparator<Any?> {
    override fun compare(left: Any?, right: Any?): ComparisonResult =
        (left as Comparable<Any?>).compareTo(right).asComparisonResult()
}