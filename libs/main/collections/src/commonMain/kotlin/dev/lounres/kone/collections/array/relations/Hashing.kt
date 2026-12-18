/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.array.relations

import dev.lounres.kone.collections.array.*
import dev.lounres.kone.contexts.invoke
import dev.lounres.kone.relations.Hashing
import dev.lounres.kone.relations.defaultFor
import dev.lounres.kone.relations.hash


internal class KoneMutableArrayHashing<Element>(val elementHashing: Hashing<Element>) : Hashing<KoneMutableArray<Element>> {
    override fun KoneMutableArray<Element>.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun <Element> Hashing.Companion.defaultForKoneMutableArray(elementHashing: Hashing<Element> = Hashing.defaultFor()): Hashing<KoneMutableArray<Element>> =
    KoneMutableArrayHashing(elementHashing)

internal class KoneArrayHashing<Element>(val elementHashing: Hashing<Element>) : Hashing<KoneArray<Element>> {
    override fun KoneArray<Element>.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun <Element> Hashing.Companion.defaultForKoneArray(elementHashing: Hashing<Element> = Hashing.defaultFor()): Hashing<KoneArray<Element>> =
    KoneArrayHashing(elementHashing)

internal class KoneMutableBooleanArrayHashing(val elementHashing: Hashing<Boolean>) : Hashing<KoneMutableBooleanArray> {
    override fun KoneMutableBooleanArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableBooleanArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableBooleanArray(elementHashing: Hashing<Boolean> = Hashing.defaultFor()): Hashing<KoneMutableBooleanArray> =
    KoneMutableBooleanArrayHashing(elementHashing)

internal class KoneBooleanArrayHashing(val elementHashing: Hashing<Boolean>) : Hashing<KoneBooleanArray> {
    override fun KoneBooleanArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneBooleanArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneBooleanArray(elementHashing: Hashing<Boolean> = Hashing.defaultFor()): Hashing<KoneBooleanArray> =
    KoneBooleanArrayHashing(elementHashing)

internal class KoneMutableCharArrayHashing(val elementHashing: Hashing<Char>) : Hashing<KoneMutableCharArray> {
    override fun KoneMutableCharArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableCharArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableCharArray(elementHashing: Hashing<Char> = Hashing.defaultFor()): Hashing<KoneMutableCharArray> =
    KoneMutableCharArrayHashing(elementHashing)

internal class KoneCharArrayHashing(val elementHashing: Hashing<Char>) : Hashing<KoneCharArray> {
    override fun KoneCharArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneCharArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneCharArray(elementHashing: Hashing<Char> = Hashing.defaultFor()): Hashing<KoneCharArray> =
    KoneCharArrayHashing(elementHashing)

internal class KoneMutableByteArrayHashing(val elementHashing: Hashing<Byte>) : Hashing<KoneMutableByteArray> {
    override fun KoneMutableByteArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableByteArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableByteArray(elementHashing: Hashing<Byte> = Hashing.defaultFor()): Hashing<KoneMutableByteArray> =
    KoneMutableByteArrayHashing(elementHashing)

internal class KoneByteArrayHashing(val elementHashing: Hashing<Byte>) : Hashing<KoneByteArray> {
    override fun KoneByteArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneByteArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneByteArray(elementHashing: Hashing<Byte> = Hashing.defaultFor()): Hashing<KoneByteArray> =
    KoneByteArrayHashing(elementHashing)

internal class KoneMutableIntArrayHashing(val elementHashing: Hashing<Int>) : Hashing<KoneMutableIntArray> {
    override fun KoneMutableIntArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableIntArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableIntArray(elementHashing: Hashing<Int> = Hashing.defaultFor()): Hashing<KoneMutableIntArray> =
    KoneMutableIntArrayHashing(elementHashing)

internal class KoneIntArrayHashing(val elementHashing: Hashing<Int>) : Hashing<KoneIntArray> {
    override fun KoneIntArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneIntArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneIntArray(elementHashing: Hashing<Int> = Hashing.defaultFor()): Hashing<KoneIntArray> =
    KoneIntArrayHashing(elementHashing)

internal class KoneMutableLongArrayHashing(val elementHashing: Hashing<Long>) : Hashing<KoneMutableLongArray> {
    override fun KoneMutableLongArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableLongArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableLongArray(elementHashing: Hashing<Long> = Hashing.defaultFor()): Hashing<KoneMutableLongArray> =
    KoneMutableLongArrayHashing(elementHashing)

internal class KoneLongArrayHashing(val elementHashing: Hashing<Long>) : Hashing<KoneLongArray> {
    override fun KoneLongArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneLongArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneLongArray(elementHashing: Hashing<Long> = Hashing.defaultFor()): Hashing<KoneLongArray> =
    KoneLongArrayHashing(elementHashing)

internal class KoneMutableFloatArrayHashing(val elementHashing: Hashing<Float>) : Hashing<KoneMutableFloatArray> {
    override fun KoneMutableFloatArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableFloatArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableFloatArray(elementHashing: Hashing<Float> = Hashing.defaultFor()): Hashing<KoneMutableFloatArray> =
    KoneMutableFloatArrayHashing(elementHashing)

internal class KoneFloatArrayHashing(val elementHashing: Hashing<Float>) : Hashing<KoneFloatArray> {
    override fun KoneFloatArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneFloatArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneFloatArray(elementHashing: Hashing<Float> = Hashing.defaultFor()): Hashing<KoneFloatArray> =
    KoneFloatArrayHashing(elementHashing)

internal class KoneMutableDoubleArrayHashing(val elementHashing: Hashing<Double>) : Hashing<KoneMutableDoubleArray> {
    override fun KoneMutableDoubleArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableDoubleArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableDoubleArray(elementHashing: Hashing<Double> = Hashing.defaultFor()): Hashing<KoneMutableDoubleArray> =
    KoneMutableDoubleArrayHashing(elementHashing)

internal class KoneDoubleArrayHashing(val elementHashing: Hashing<Double>) : Hashing<KoneDoubleArray> {
    override fun KoneDoubleArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneDoubleArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneDoubleArray(elementHashing: Hashing<Double> = Hashing.defaultFor()): Hashing<KoneDoubleArray> =
    KoneDoubleArrayHashing(elementHashing)

internal class KoneMutableUByteArrayHashing(val elementHashing: Hashing<UByte>) : Hashing<KoneMutableUByteArray> {
    override fun KoneMutableUByteArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableUByteArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableUByteArray(elementHashing: Hashing<UByte> = Hashing.defaultFor()): Hashing<KoneMutableUByteArray> =
    KoneMutableUByteArrayHashing(elementHashing)

internal class KoneUByteArrayHashing(val elementHashing: Hashing<UByte>) : Hashing<KoneUByteArray> {
    override fun KoneUByteArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneUByteArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneUByteArray(elementHashing: Hashing<UByte> = Hashing.defaultFor()): Hashing<KoneUByteArray> =
    KoneUByteArrayHashing(elementHashing)

internal class KoneMutableUShortArrayHashing(val elementHashing: Hashing<UShort>) : Hashing<KoneMutableUShortArray> {
    override fun KoneMutableUShortArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableUShortArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableUShortArray(elementHashing: Hashing<UShort> = Hashing.defaultFor()): Hashing<KoneMutableUShortArray> =
    KoneMutableUShortArrayHashing(elementHashing)

internal class KoneUShortArrayHashing(val elementHashing: Hashing<UShort>) : Hashing<KoneUShortArray> {
    override fun KoneUShortArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneUShortArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneUShortArray(elementHashing: Hashing<UShort> = Hashing.defaultFor()): Hashing<KoneUShortArray> =
    KoneUShortArrayHashing(elementHashing)

internal class KoneMutableUIntArrayHashing(val elementHashing: Hashing<UInt>) : Hashing<KoneMutableUIntArray> {
    override fun KoneMutableUIntArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableUIntArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableUIntArray(elementHashing: Hashing<UInt> = Hashing.defaultFor()): Hashing<KoneMutableUIntArray> =
    KoneMutableUIntArrayHashing(elementHashing)

internal class KoneUIntArrayHashing(val elementHashing: Hashing<UInt>) : Hashing<KoneUIntArray> {
    override fun KoneUIntArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneUIntArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneUIntArray(elementHashing: Hashing<UInt> = Hashing.defaultFor()): Hashing<KoneUIntArray> =
    KoneUIntArrayHashing(elementHashing)

internal class KoneMutableULongArrayHashing(val elementHashing: Hashing<ULong>) : Hashing<KoneMutableULongArray> {
    override fun KoneMutableULongArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneMutableULongArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneMutableULongArray(elementHashing: Hashing<ULong> = Hashing.defaultFor()): Hashing<KoneMutableULongArray> =
    KoneMutableULongArrayHashing(elementHashing)

internal class KoneULongArrayHashing(val elementHashing: Hashing<ULong>) : Hashing<KoneULongArray> {
    override fun KoneULongArray.hash(): Int {
        var hash = 1
        for (index in 0u ..< size) elementHashing {
            hash = 31 * hash + this[index].hash()
        }
        return hash
    }
}

/**
 * Returns [Hashing] instance that computes hash code of [KoneULongArray] by its content
 * using [elementHashing] to compute hash code of each element of the content.
 */
public fun Hashing.Companion.defaultForKoneULongArray(elementHashing: Hashing<ULong> = Hashing.defaultFor()): Hashing<KoneULongArray> =
    KoneULongArrayHashing(elementHashing)