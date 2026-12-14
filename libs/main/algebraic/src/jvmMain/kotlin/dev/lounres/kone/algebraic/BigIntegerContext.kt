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


private data object BigIntegerContext : Reification<BigInteger>, Equality<BigInteger>, Order<BigInteger>, Hashing<BigInteger>, EuclideanRing<BigInteger> {
    // region Reification
    override fun contains(element: Any?): Boolean = element is BigInteger
    override fun reifyMaybe(element: Any?): Maybe<BigInteger> = if (element is BigInteger) Some(element) else None
    override fun reifyOrNull(element: Any?): BigInteger? = element as? BigInteger
    override fun reify(element: Any?): BigInteger = element as? BigInteger ?: reificationException()
    // endregion
    
    override fun BigInteger.compareWith(other: BigInteger): ComparisonResult = this.compareTo(other).asComparisonResult()

    override val zero: BigInteger = BigInteger.ZERO
    override val one: BigInteger = BigInteger.ONE

    override fun valueOf(arg: Int): BigInteger = arg.toBigInteger()
    override fun valueOf(arg: UInt): BigInteger = arg.toBigInteger()
    override fun valueOf(arg: Long): BigInteger = arg.toBigInteger()
    override fun valueOf(arg: ULong): BigInteger = arg.toBigInteger()
    
    override val numberPlusInt: Plus<BigInteger, Int, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusInt: Minus<BigInteger, Int, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesInt: Times<BigInteger, Int, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    
    override val numberPlusUInt: Plus<BigInteger, UInt, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusUInt: Minus<BigInteger, UInt, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesUInt: Times<BigInteger, UInt, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    
    override val numberPlusLong: Plus<BigInteger, Long, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusLong: Minus<BigInteger, Long, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesLong: Times<BigInteger, Long, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    
    override val numberPlusULong: Plus<BigInteger, ULong, BigInteger> = Plus { left, right -> left.add(right.toBigInteger()) }
    override val numberMinusULong: Minus<BigInteger, ULong, BigInteger> = Minus { left, right -> left.subtract(right.toBigInteger()) }
    override val numberTimesULong: Times<BigInteger, ULong, BigInteger> = Times { left, right -> left.multiply(right.toBigInteger()) }
    
    override val intPlusNumber: Plus<Int, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val intMinusNumber: Minus<Int, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val intTimesNumber: Times<Int, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    
    override val uIntPlusNumber: Plus<UInt, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val uIntMinusNumber: Minus<UInt, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val uIntTimesNumber: Times<UInt, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    
    override val longPlusNumber: Plus<Long, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val longMinusNumber: Minus<Long, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val longTimesNumber: Times<Long, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    
    override val uLongPlusNumber: Plus<ULong, BigInteger, BigInteger> = Plus { left, right -> left.toBigInteger().add(right) }
    override val uLongMinusNumber: Minus<ULong, BigInteger, BigInteger> = Minus { left, right -> left.toBigInteger().subtract(right) }
    override val uLongTimesNumber: Times<ULong, BigInteger, BigInteger> = Times { left, right -> left.toBigInteger().multiply(right) }
    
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
}

// TODO: KT-11968
public data object BigIntegerCompanion

public fun Reification.Companion.defaultForBigInteger(): Reification<BigInteger> = BigIntegerContext
public fun Equality.Companion.defaultForBigInteger(): Equality<BigInteger> = BigIntegerContext
public fun Order.Companion.defaultForBigInteger(): Order<BigInteger> = BigIntegerContext
public fun Hashing.Companion.defaultForBigInteger(): Hashing<BigInteger> = BigIntegerContext
public fun EuclideanRing.Companion.defaultForBigInteger(): EuclideanRing<BigInteger> = BigIntegerContext
public fun EuclideanSemiring.Companion.defaultForBigInteger(): EuclideanSemiring<BigInteger> = BigIntegerContext
public fun CommutativeRing.Companion.defaultForBigInteger(): CommutativeRing<BigInteger> = BigIntegerContext
public fun Ring.Companion.defaultForBigInteger(): Ring<BigInteger> = BigIntegerContext
public fun CommutativeSemiring.Companion.defaultForBigInteger(): CommutativeSemiring<BigInteger> = BigIntegerContext
public fun Semiring.Companion.defaultForBigInteger(): Semiring<BigInteger> = BigIntegerContext
public fun CommutativeGroup.Companion.defaultForBigInteger(): CommutativeGroup<BigInteger> = BigIntegerContext
public fun Group.Companion.defaultForBigInteger(): Group<BigInteger> = BigIntegerContext
public fun CommutativeMonoid.Companion.defaultForBigInteger(): CommutativeMonoid<BigInteger> = BigIntegerContext
public fun Monoid.Companion.defaultForBigInteger(): Monoid<BigInteger> = BigIntegerContext
public fun CommutativeSemigroup.Companion.defaultForBigInteger(): CommutativeSemigroup<BigInteger> = BigIntegerContext
public fun Semigroup.Companion.defaultForBigInteger(): Semigroup<BigInteger> = BigIntegerContext

context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Reification.Companion.setDefaultForBigInteger() {
    Reification.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Equality.Companion.setDefaultForBigInteger() {
    Equality.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Order.Companion.setDefaultForBigInteger() {
    Order.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Hashing.Companion.setDefaultForBigInteger() {
    Hashing.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun EuclideanRing.Companion.setDefaultForBigInteger() {
    EuclideanRing.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun EuclideanSemiring.Companion.setDefaultForBigInteger() {
    EuclideanSemiring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeRing.Companion.setDefaultForBigInteger() {
    CommutativeRing.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Ring.Companion.setDefaultForBigInteger() {
    Ring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeSemiring.Companion.setDefaultForBigInteger() {
    CommutativeSemiring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Semiring.Companion.setDefaultForBigInteger() {
    Semiring.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeGroup.Companion.setDefaultForBigInteger() {
    CommutativeGroup.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Group.Companion.setDefaultForBigInteger() {
    Group.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeMonoid.Companion.setDefaultForBigInteger() {
    CommutativeMonoid.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Monoid.Companion.setDefaultForBigInteger() {
    Monoid.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun CommutativeSemigroup.Companion.setDefaultForBigInteger() {
    CommutativeSemigroup.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}
context(_: MutableOwnedProviderRegistry<KoneContextRegistry>)
public fun Semigroup.Companion.setDefaultForBigInteger() {
    Semigroup.Key<BigInteger>().withImpliedUsingFirst correspondsTo BigIntegerContext
}