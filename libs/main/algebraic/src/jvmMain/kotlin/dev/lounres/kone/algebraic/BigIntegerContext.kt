/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic

import dev.lounres.kone.contexts.KoneContextRegistry
import dev.lounres.kone.maybe.Maybe
import dev.lounres.kone.maybe.None
import dev.lounres.kone.maybe.Some
import dev.lounres.kone.registry.MutableOwnedProviderRegistry
import dev.lounres.kone.registry.correspondsTo
import dev.lounres.kone.registry.withImpliedUsingFirst
import dev.lounres.kone.relations.*
import java.math.BigInteger
import kotlin.toBigInteger


/**
 * [BigInteger] context implementing [Reification], [Equality], [Order], [Hashing], and [EuclideanRing].
 *
 * Operations are delegated to the default implementations on [BigInteger].
 */
private data object BigIntegerContext : Reification<BigInteger>, Equality<BigInteger>, Order<BigInteger>, Hashing<BigInteger>, EuclideanRing<BigInteger> {
    // region Reification
    override fun contains(element: Any?): Boolean = element is BigInteger
    override fun reifyMaybe(element: Any?): Maybe<BigInteger> = if (element is BigInteger) Some(element) else None
    override fun reifyOrNull(element: Any?): BigInteger? = element as? BigInteger
    override fun reify(element: Any?): BigInteger = element as? BigInteger ?: reificationException()
    // endregion
    
    // region Order
    override fun BigInteger.compareWith(other: BigInteger): ComparisonResult = this.compareTo(other).asComparisonResult()
    // endregion

    // region Constants
    override val zero: BigInteger = BigInteger.ZERO
    override val one: BigInteger = BigInteger.ONE
    // endregion

    // region Conversion
    override fun valueOf(arg: Int): BigInteger = arg.toBigInteger()
    override fun valueOf(arg: UInt): BigInteger = arg.toBigInteger()
    override fun valueOf(arg: Long): BigInteger = arg.toBigInteger()
    override fun valueOf(arg: ULong): BigInteger = arg.toBigInteger()
    // endregion
    
    // region BigInteger-Int operations
    override val numberPlusInt: Plus<BigInteger, Int, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusInt: Minus<BigInteger, Int, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesInt: Times<BigInteger, Int, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    // endregion
    
    // region BigInteger-UInt operations
    override val numberPlusUInt: Plus<BigInteger, UInt, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusUInt: Minus<BigInteger, UInt, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesUInt: Times<BigInteger, UInt, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    // endregion
    
    // region BigInteger-Long operations
    override val numberPlusLong: Plus<BigInteger, Long, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusLong: Minus<BigInteger, Long, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesLong: Times<BigInteger, Long, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    // endregion
    
    // region BigInteger-ULong operations
    override val numberPlusULong: Plus<BigInteger, ULong, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusULong: Minus<BigInteger, ULong, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesULong: Times<BigInteger, ULong, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    // endregion
    
    // region Int-BigInteger operations
    override val intPlusNumber: Plus<Int, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val intMinusNumber: Minus<Int, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val intTimesNumber: Times<Int, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    // endregion
    
    // region UInt-BigInteger operations
    override val uIntPlusNumber: Plus<UInt, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val uIntMinusNumber: Minus<UInt, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val uIntTimesNumber: Times<UInt, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    // endregion
    
    // region Long-BigInteger operations
    override val longPlusNumber: Plus<Long, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val longMinusNumber: Minus<Long, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val longTimesNumber: Times<Long, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    // endregion
    
    // region ULong-BigInteger operations
    override val uLongPlusNumber: Plus<ULong, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val uLongMinusNumber: Minus<ULong, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val uLongTimesNumber: Times<ULong, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    // endregion
    
    // region BigInteger-BigInteger operations
    override val numberUnaryMinus: UnaryMinus<BigInteger, BigInteger> = UnaryMinus { it.negate() }
    override val numberPlusNumber: Plus<BigInteger, BigInteger, BigInteger> = Plus { left, right -> left.add(right) }
    override val numberMinusNumber: Minus<BigInteger, BigInteger, BigInteger> = Minus { left, right -> left.subtract(right) }
    override val numberTimesNumber: Times<BigInteger, BigInteger, BigInteger> = Times { left, right -> left.multiply(right) }
    override val numberDivideRemainderNumber: DivideRemainder<BigInteger, BigInteger, EuclideanDivisionResult<BigInteger>> = DivideRemainder { left, right ->
        val [quotient, remainder] = left.divideAndRemainder(right)
        EuclideanDivisionResult(quotient = quotient, remainder = remainder)
    }
    override val numberDivideNumber: Divide<BigInteger, BigInteger, BigInteger> = Divide { left, right -> left.divide(right) }
    override val numberRemainderNumber: Remainder<BigInteger, BigInteger, BigInteger> = Remainder { left, right -> left.remainder(right) }
    // endregion
}

/**
 * Returns the [BigInteger] reification context (a singleton implementing [Reification] for [BigInteger]).
 *
 * @return The [Reification] context for [BigInteger].
 */
public fun Reification.Companion.defaultForBigInteger(): Reification<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] equality context (a singleton implementing [Equality] for [BigInteger]).
 *
 * @return The [Equality] context for [BigInteger].
 */
public fun Equality.Companion.defaultForBigInteger(): Equality<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] order context (a singleton implementing [Order] for [BigInteger]).
 *
 * @return The [Order] context for [BigInteger].
 */
public fun Order.Companion.defaultForBigInteger(): Order<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] hashing context (a singleton implementing [Hashing] for [BigInteger]).
 *
 * @return The [Hashing] context for [BigInteger].
 */
public fun Hashing.Companion.defaultForBigInteger(): Hashing<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] euclidean ring context (a singleton implementing [EuclideanRing] for [BigInteger]).
 *
 * @return The [EuclideanRing] context for [BigInteger].
 */
public fun EuclideanRing.Companion.defaultForBigInteger(): EuclideanRing<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] euclidean semiring context (a singleton implementing [EuclideanSemiring] for [BigInteger]).
 *
 * @return The [EuclideanSemiring] context for [BigInteger].
 */
public fun EuclideanSemiring.Companion.defaultForBigInteger(): EuclideanSemiring<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] commutative ring context (a singleton implementing [CommutativeRing] for [BigInteger]).
 *
 * @return The [CommutativeRing] context for [BigInteger].
 */
public fun CommutativeRing.Companion.defaultForBigInteger(): CommutativeRing<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] ring context (a singleton implementing [Ring] for [BigInteger]).
 *
 * @return The [Ring] context for [BigInteger].
 */
public fun Ring.Companion.defaultForBigInteger(): Ring<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] commutative semiring context (a singleton implementing [CommutativeSemiring] for [BigInteger]).
 *
 * @return The [CommutativeSemiring] context for [BigInteger].
 */
public fun CommutativeSemiring.Companion.defaultForBigInteger(): CommutativeSemiring<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] semiring context (a singleton implementing [Semiring] for [BigInteger]).
 *
 * @return The [Semiring] context for [BigInteger].
 */
public fun Semiring.Companion.defaultForBigInteger(): Semiring<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] commutative group context (a singleton implementing [CommutativeGroup] for [BigInteger]).
 *
 * @return The [CommutativeGroup] context for [BigInteger].
 */
public fun CommutativeGroup.Companion.defaultForBigInteger(): CommutativeGroup<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] group context (a singleton implementing [Group] for [BigInteger]).
 *
 * @return The [Group] context for [BigInteger].
 */
public fun Group.Companion.defaultForBigInteger(): Group<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] commutative monoid context (a singleton implementing [CommutativeMonoid] for [BigInteger]).
 *
 * @return The [CommutativeMonoid] context for [BigInteger].
 */
public fun CommutativeMonoid.Companion.defaultForBigInteger(): CommutativeMonoid<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] monoid context (a singleton implementing [Monoid] for [BigInteger]).
 *
 * @return The [Monoid] context for [BigInteger].
 */
public fun Monoid.Companion.defaultForBigInteger(): Monoid<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] commutative semigroup context (a singleton implementing [CommutativeSemigroup] for [BigInteger]).
 *
 * @return The [CommutativeSemigroup] context for [BigInteger].
 */
public fun CommutativeSemigroup.Companion.defaultForBigInteger(): CommutativeSemigroup<BigInteger> = BigIntegerContext
/**
 * Returns the [BigInteger] semigroup context (a singleton implementing [Semigroup] for [BigInteger]).
 *
 * @return The [Semigroup] context for [BigInteger].
 */
public fun Semigroup.Companion.defaultForBigInteger(): Semigroup<BigInteger> = BigIntegerContext

/**
 * Registers the [Reification] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Reification.Companion.setDefaultForBigInteger() {
    Reification.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Equality] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Equality.Companion.setDefaultForBigInteger() {
    Equality.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Order] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Order.Companion.setDefaultForBigInteger() {
    Order.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Hashing] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Hashing.Companion.setDefaultForBigInteger() {
    Hashing.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [EuclideanRing] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun EuclideanRing.Companion.setDefaultForBigInteger() {
    EuclideanRing.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [EuclideanSemiring] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun EuclideanSemiring.Companion.setDefaultForBigInteger() {
    EuclideanSemiring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [CommutativeRing] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeRing.Companion.setDefaultForBigInteger() {
    CommutativeRing.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Ring] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Ring.Companion.setDefaultForBigInteger() {
    Ring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [CommutativeSemiring] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeSemiring.Companion.setDefaultForBigInteger() {
    CommutativeSemiring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Semiring] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Semiring.Companion.setDefaultForBigInteger() {
    Semiring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [CommutativeGroup] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeGroup.Companion.setDefaultForBigInteger() {
    CommutativeGroup.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Group] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Group.Companion.setDefaultForBigInteger() {
    Group.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [CommutativeMonoid] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeMonoid.Companion.setDefaultForBigInteger() {
    CommutativeMonoid.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Monoid] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Monoid.Companion.setDefaultForBigInteger() {
    Monoid.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [CommutativeSemigroup] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeSemigroup.Companion.setDefaultForBigInteger() {
    CommutativeSemigroup.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
/**
 * Registers the [Semigroup] context for [BigInteger] in the given [registry].
 *
 * @param registry The mutable owned provider registry to register the context into.
 */
context(registry: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Semigroup.Companion.setDefaultForBigInteger() {
    Semigroup.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}