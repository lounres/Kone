/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.computationalGeometry.angles

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline
import kotlin.math.TAU
import kotlin.math.cos
import kotlin.math.sin


@Serializable
@JvmInline
public value class Angle internal constructor(internal val value: Double) {
    /**
     * Companion object for [Angle] class providing class-associated functionality.
     */
    public companion object {
        public val zero: Angle = Angle(0.0)
        public val right: Angle = Angle(TAU / 4)
        public val straight: Angle = Angle(TAU / 2)
        public val full: Angle = Angle(TAU)
    }
}

public operator fun Angle.plus(other: Angle): Angle = Angle(this.value + other.value)
public operator fun Angle.minus(other: Angle): Angle = Angle(this.value - other.value)

public operator fun Angle.times(other: Double): Angle = Angle(this.value * other)
public operator fun Double.times(other: Angle): Angle = Angle(this * other.value)
public operator fun Angle.div(other: Double): Angle = Angle(this.value / other)

public val Double.radians: Angle get() = Angle(this)
public val Double.degrees: Angle get() = Angle(this / 360.0 * TAU)

public fun Angle.inRadians(): Double = value
public fun Angle.inDegrees(): Double = value / TAU * 360.0

public fun cos(angle: Angle): Double = cos(angle.inRadians())
public fun sin(angle: Angle): Double = sin(angle.inRadians())