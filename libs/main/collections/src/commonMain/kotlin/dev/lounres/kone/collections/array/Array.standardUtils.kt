/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.array


// TODO: Think about what to add for Kone arrays

/**
 * Copies the content of [this] [KoneMutableArray] into a new [KoneArray].
 */
public fun <Element> KoneMutableArray<Element>.toKoneArray(): KoneArray<Element> = KoneArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableBooleanArray] into a new [KoneBooleanArray].
 */
public fun KoneMutableBooleanArray.toKoneBooleanArray(): KoneBooleanArray = KoneBooleanArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableCharArray] into a new [KoneCharArray].
 */
public fun KoneMutableCharArray.toKoneCharArray(): KoneCharArray = KoneCharArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableByteArray] into a new [KoneByteArray].
 */
public fun KoneMutableByteArray.toKoneByteArray(): KoneByteArray = KoneByteArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableShortArray] into a new [KoneShortArray].
 */
public fun KoneMutableShortArray.toKoneShortArray(): KoneShortArray = KoneShortArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableIntArray] into a new [KoneIntArray].
 */
public fun KoneMutableIntArray.toKoneIntArray(): KoneIntArray = KoneIntArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableLongArray] into a new [KoneLongArray].
 */
public fun KoneMutableLongArray.toKoneLongArray(): KoneLongArray = KoneLongArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableFloatArray] into a new [KoneFloatArray].
 */
public fun KoneMutableFloatArray.toKoneFloatArray(): KoneFloatArray = KoneFloatArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableDoubleArray] into a new [KoneDoubleArray].
 */
public fun KoneMutableDoubleArray.toKoneDoubleArray(): KoneDoubleArray = KoneDoubleArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableUByteArray] into a new [KoneUByteArray].
 */
public fun KoneMutableUByteArray.toKoneUByteArray(): KoneUByteArray = KoneUByteArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableUShortArray] into a new [KoneUShortArray].
 */
public fun KoneMutableUShortArray.toKoneUShortArray(): KoneUShortArray = KoneUShortArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableUIntArray] into a new [KoneUIntArray].
 */
public fun KoneMutableUIntArray.toKoneUIntArray(): KoneUIntArray = KoneUIntArray(array.copyOf())
/**
 * Copies the content of [this] [KoneMutableULongArray] into a new [KoneULongArray].
 */
public fun KoneMutableULongArray.toKoneULongArray(): KoneULongArray = KoneULongArray(array.copyOf())

/**
 * Represents [this] [KoneMutableArray] as a [KoneArray].
 * The backing array is preserved as-is.
 */
public fun <Element> KoneMutableArray<Element>.asKoneArray(): KoneArray<Element> = KoneArray(array)
/**
 * Represents [this] [KoneMutableBooleanArray] as a [KoneBooleanArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableBooleanArray.asKoneBooleanArray(): KoneBooleanArray = KoneBooleanArray(array)
/**
 * Represents [this] [KoneMutableCharArray] as a [KoneCharArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableCharArray.asKoneCharArray(): KoneCharArray = KoneCharArray(array)
/**
 * Represents [this] [KoneMutableByteArray] as a [KoneByteArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableByteArray.asKoneByteArray(): KoneByteArray = KoneByteArray(array)
/**
 * Represents [this] [KoneMutableShortArray] as a [KoneShortArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableShortArray.asKoneShortArray(): KoneShortArray = KoneShortArray(array)
/**
 * Represents [this] [KoneMutableIntArray] as a [KoneIntArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableIntArray.asKoneIntArray(): KoneIntArray = KoneIntArray(array)
/**
 * Represents [this] [KoneMutableLongArray] as a [KoneLongArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableLongArray.asKoneLongArray(): KoneLongArray = KoneLongArray(array)
/**
 * Represents [this] [KoneMutableFloatArray] as a [KoneFloatArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableFloatArray.asKoneFloatArray(): KoneFloatArray = KoneFloatArray(array)
/**
 * Represents [this] [KoneMutableDoubleArray] as a [KoneDoubleArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableDoubleArray.asKoneDoubleArray(): KoneDoubleArray = KoneDoubleArray(array)
/**
 * Represents [this] [KoneMutableUByteArray] as a [KoneUByteArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableUByteArray.asKoneUByteArray(): KoneUByteArray = KoneUByteArray(array)
/**
 * Represents [this] [KoneMutableUShortArray] as a [KoneUShortArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableUShortArray.asKoneUShortArray(): KoneUShortArray = KoneUShortArray(array)
/**
 * Represents [this] [KoneMutableUIntArray] as a [KoneUIntArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableUIntArray.asKoneUIntArray(): KoneUIntArray = KoneUIntArray(array)
/**
 * Represents [this] [KoneMutableULongArray] as a [KoneULongArray].
 * The backing array is preserved as-is.
 */
public fun KoneMutableULongArray.asKoneULongArray(): KoneULongArray = KoneULongArray(array)

// TODO: Wait for actual decision with equals operator
/**
 * Compares contents of [this] and [other] [KoneByteArray]s.
 */
public infix fun KoneByteArray.contentEquals(other: KoneByteArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneBooleanArray]s.
 */
public infix fun KoneBooleanArray.contentEquals(other: KoneBooleanArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneCharArray]s.
 */
public infix fun KoneCharArray.contentEquals(other: KoneCharArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneShortArray]s.
 */
public infix fun KoneShortArray.contentEquals(other: KoneShortArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneIntArray]s.
 */
public infix fun KoneIntArray.contentEquals(other: KoneIntArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneLongArray]s.
 */
public infix fun KoneLongArray.contentEquals(other: KoneLongArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneFloatArray]s.
 */
public infix fun KoneFloatArray.contentEquals(other: KoneFloatArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneDoubleArray]s.
 */
public infix fun KoneDoubleArray.contentEquals(other: KoneDoubleArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneUByteArray]s.
 */
public infix fun KoneUByteArray.contentEquals(other: KoneUByteArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneUShortArray]s.
 */
public infix fun KoneUShortArray.contentEquals(other: KoneUShortArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneUIntArray]s.
 */
public infix fun KoneUIntArray.contentEquals(other: KoneUIntArray): Boolean = this.array.contentEquals(other.array)
/**
 * Compares contents of [this] and [other] [KoneULongArray]s.
 */
public infix fun KoneULongArray.contentEquals(other: KoneULongArray): Boolean = this.array.contentEquals(other.array)

// TODO: Wait for actual decision with hashCode operator
/**
 * Computes hash code of content of [this] [KoneByteArray].
 */
public fun KoneByteArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneBooleanArray].
 */
public fun KoneBooleanArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneCharArray].
 */
public fun KoneCharArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneShortArray].
 */
public fun KoneShortArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneIntArray].
 */
public fun KoneIntArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneLongArray].
 */
public fun KoneLongArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneFloatArray].
 */
public fun KoneFloatArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneDoubleArray].
 */
public fun KoneDoubleArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneUByteArray].
 */
public fun KoneUByteArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneUShortArray].
 */
public fun KoneUShortArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneUIntArray].
 */
public fun KoneUIntArray.contentHashCode(): Int = this.array.contentHashCode()
/**
 * Computes hash code of content of [this] [KoneULongArray].
 */
public fun KoneULongArray.contentHashCode(): Int = this.array.contentHashCode()

/**
 * Checks if the [KoneArray] is not empty.
 */
public fun KoneArray<*>.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableArray] is not empty.
 */
public fun KoneMutableArray<*>.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneBooleanArray] is not empty.
 */
public fun KoneBooleanArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableBooleanArray] is not empty.
 */
public fun KoneMutableBooleanArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneCharArray] is not empty.
 */
public fun KoneCharArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableCharArray] is not empty.
 */
public fun KoneMutableCharArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneByteArray] is not empty.
 */
public fun KoneByteArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableByteArray] is not empty.
 */
public fun KoneMutableByteArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneShortArray] is not empty.
 */
public fun KoneShortArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableShortArray] is not empty.
 */
public fun KoneMutableShortArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneIntArray] is not empty.
 */
public fun KoneIntArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableIntArray] is not empty.
 */
public fun KoneMutableIntArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneLongArray] is not empty.
 */
public fun KoneLongArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableLongArray] is not empty.
 */
public fun KoneMutableLongArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneFloatArray] is not empty.
 */
public fun KoneFloatArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableFloatArray] is not empty.
 */
public fun KoneMutableFloatArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneDoubleArray] is not empty.
 */
public fun KoneDoubleArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableDoubleArray] is not empty.
 */
public fun KoneMutableDoubleArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneUByteArray] is not empty.
 */
public fun KoneUByteArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableUByteArray] is not empty.
 */
public fun KoneMutableUByteArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneUShortArray] is not empty.
 */
public fun KoneUShortArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableUShortArray] is not empty.
 */
public fun KoneMutableUShortArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneUIntArray] is not empty.
 */
public fun KoneUIntArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableUIntArray] is not empty.
 */
public fun KoneMutableUIntArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneULongArray] is not empty.
 */
public fun KoneULongArray.isNotEmpty(): Boolean = !isEmpty()
/**
 * Checks if the [KoneMutableULongArray] is not empty.
 */
public fun KoneMutableULongArray.isNotEmpty(): Boolean = !isEmpty()