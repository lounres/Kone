/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.algebraic

import dev.lounres.kone.contexts.KoneContextInclude
import dev.lounres.kone.contexts.invoke
import dev.lounres.kone.contextsKeys.GenerateKoneContextKey
import kotlinx.library.watchdog.IntentionallyOpen
import kotlinx.serialization.Serializable


/**
 * Wrapper class for a result of Euclidean division (a.k.a. a division with remainder).
 * See [EuclideanSemiring]'s or [EuclideanRing]'s docs for more.
 *
 * @param Number The type of elements being divided.
 * @param quotient The quotient of the division.
 * @param remainder The remainder of the division.
 */
@Serializable
@WillBecomeValue
public class EuclideanDivisionResult<Number>(public val quotient: Number, public val remainder: Number) {
    override fun toString(): String = "EuclideanDivisionResult(quotient=$quotient, remainder=$remainder)"
    override fun equals(other: Any?): Boolean = other is EuclideanDivisionResult<*> && quotient == other.quotient && remainder == other.remainder
    override fun hashCode(): Int = quotient.hashCode() * 31 + remainder.hashCode()
}

/**
 * Describes a context that represents Euclidean semiring
 * (i.e. [Euclidean ring](https://en.wikipedia.org/wiki/Euclidean_domain) (a.k.a. Euclidean domain) but without subtraction).
 *
 * > **Note!**
 * Euclidean norm is not provided by the interface.
 * It means that only the Euclidean division operations are provided
 * mentioning that *there is* some Euclidean norm, so that the operations satisfy conditions on it,
 * but no actual programming representation of the norm is provided.
 *
 * @param Number The type of elements of the Euclidean semiring.
 */
@IntentionallyOpen(reason = API_DESIGN)
@GenerateKoneContextKey
public interface EuclideanSemiring<Number> : CommutativeSemiring<Number> {
    /**
     * The Euclidean division (division with remainder) operation on elements of type [Number] with [EuclideanDivisionResult] as result.
     *
     * @return The division context represented as [DivideRemainder] instance.
     */
    @KoneContextInclude
    public val numberDivideRemainderNumber: DivideRemainder<Number, Number, EuclideanDivisionResult<Number>>
    /**
     * The Euclidean division (division with remainder) operation on elements of type [Number] with quotient as result.
     *
     * Default implementation uses resulting quotient of [DivideRemainder] operation.
     *
     * @return The division context represented as [Divide] instance.
     */
    @KoneContextInclude
    public val numberDivideNumber: Divide<Number, Number, Number> get() = Divide { left, right -> numberDivideRemainderNumber { left divrem right }.quotient }
    /**
     * The Euclidean division (division with remainder) operation on elements of type [Number] with remainder as result.
     *
     * Default implementation uses resulting remainder of [DivideRemainder] operation.
     *
     * @return The division context represented as [Remainder] instance.
     */
    @KoneContextInclude
    public val numberRemainderNumber: Remainder<Number, Number, Number> get() = Remainder { left, right -> numberDivideRemainderNumber { left divrem right }.remainder }
    
    /**
     * Companion object for [EuclideanSemiring] interface providing interface-associated functionality.
     */
    public companion object;
}

/**
 * Describes a context that represents [Euclidean ring](https://en.wikipedia.org/wiki/Euclidean_domain) (a.k.a. Euclidean domain).
 *
 * > **Note!**
 * Euclidean norm is not provided by the interface.
 * It means that only the Euclidean division operations are provided
 * mentioning that *there is* some Euclidean norm, so that the operations satisfy conditions on it,
 * but no actual programming representation of the norm is provided.
 *
 * @param Number The type of elements of the Euclidean semiring.
 */
@IntentionallyOpen(reason = API_DESIGN)
@GenerateKoneContextKey
public interface EuclideanRing<Number> : CommutativeRing<Number>, EuclideanSemiring<Number> {
    /**
     * Companion object for [EuclideanRing] interface providing interface-associated functionality.
     */
    public companion object;
}