/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

@file:Suppress("ArrayInDataClass")

package dev.lounres.kone.collections.array

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI
import dev.lounres.kone.collections.indexOutOfBoundsException
import dev.lounres.kone.collections.iterator.KoneLinearIterator
import dev.lounres.kone.collections.iterator.KoneSettableLinearIterator
import dev.lounres.kone.collections.list.KoneList
import dev.lounres.kone.collections.list.KoneSettableList
import kotlinx.library.watchdog.IntentionallyMutableCollection
import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline


// FIXME: KT-42977
/**
 * An immutable wrapper for standard [Array] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [Array] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@JvmInline
public value class KoneArray<out Element>(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: Array<out Element>,
): KoneList<Element> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })

    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Element =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Element> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Element> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }

    override fun toString(): String = array.contentToString()

    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneArray<*>) return false
//        return array.contentEquals(other.array)
//    }

    /**
     * [KoneLinearIterator] implementation for [KoneArray].
     *
     * @param array The [Array] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator<Element>(open val array: Array<out Element>, protected var index: Int = 0): KoneLinearIterator<Element> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Element = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())

        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Element = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [Array] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [Array] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@JvmInline
public value class KoneMutableArray<Element>(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: Array<Element>,
): KoneSettableList<Element> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })

    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Element =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Element) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }

    public override operator fun iterator(): KoneSettableLinearIterator<Element> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Element> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }

    override fun toString(): String = array.contentToString()

    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableArray<*>) return false
//        return array.contentEquals(other.array)
//    }

    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableArray].
     *
     * @param array The [Array] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator<Element>(override val array: Array<Element>, index: Int = 0): KoneArray.Iterator<Element>(array, index), KoneSettableLinearIterator<Element> {
        override fun setNext(element: Element) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Element) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [BooleanArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [BooleanArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneBooleanArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: BooleanArray,
): KoneList<Boolean> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Boolean =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Boolean> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Boolean> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneBooleanArray].
     *
     * @param array The [BooleanArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: BooleanArray, protected var index: Int = 0): KoneLinearIterator<Boolean> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Boolean = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Boolean = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneBooleanArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [BooleanArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [BooleanArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableBooleanArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: BooleanArray,
): KoneSettableList<Boolean> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Boolean =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Boolean) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Boolean> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Boolean> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableBooleanArray].
     *
     * @param array The [BooleanArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: BooleanArray, index: Int = 0): KoneBooleanArray.Iterator(array, index), KoneSettableLinearIterator<Boolean> {
        override fun setNext(element: Boolean) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Boolean) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableBooleanArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [CharArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [CharArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneCharArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: CharArray,
): KoneList<Char> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Char =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Char> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Char> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneCharArray].
     *
     * @param array The [CharArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: CharArray, protected var index: Int = 0): KoneLinearIterator<Char> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Char = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Char = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneCharArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [CharArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [CharArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableCharArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: CharArray,
): KoneSettableList<Char> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Char =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Char) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Char> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Char> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableCharArray].
     *
     * @param array The [CharArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: CharArray, index: Int = 0): KoneCharArray.Iterator(array, index), KoneSettableLinearIterator<Char> {
        override fun setNext(element: Char) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Char) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableCharArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [ByteArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [ByteArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneByteArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: ByteArray,
): KoneList<Byte> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Byte =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Byte> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Byte> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneByteArray].
     *
     * @param array The [ByteArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: ByteArray, protected var index: Int = 0): KoneLinearIterator<Byte> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Byte = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Byte = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneByteArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [ByteArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [ByteArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableByteArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: ByteArray,
): KoneSettableList<Byte> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Byte =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Byte) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Byte> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Byte> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableByteArray].
     *
     * @param array The [ByteArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: ByteArray, index: Int = 0): KoneByteArray.Iterator(array, index), KoneSettableLinearIterator<Byte> {
        override fun setNext(element: Byte) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Byte) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableByteArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [ShortArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [ShortArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneShortArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: ShortArray,
): KoneList<Short> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })

    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Short =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Short> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Short> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }

    override fun toString(): String = array.contentToString()

    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }

    /**
     * [KoneLinearIterator] implementation for [KoneShortArray].
     *
     * @param array The [ShortArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: ShortArray, protected var index: Int = 0): KoneLinearIterator<Short> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Short = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())

        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Short = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneShortArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [ShortArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [ShortArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableShortArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: ShortArray,
): KoneSettableList<Short> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })

    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Short =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Short) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Short> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Short> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }

    override fun toString(): String = array.contentToString()

    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }

    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableShortArray].
     *
     * @param array The [ShortArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: ShortArray, index: Int = 0): KoneShortArray.Iterator(array, index), KoneSettableLinearIterator<Short> {
        override fun setNext(element: Short) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Short) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableShortArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [IntArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [IntArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneIntArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: IntArray,
): KoneList<Int> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Int =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Int> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Int> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneIntArray].
     *
     * @param array The [IntArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: IntArray, protected var index: Int = 0): KoneLinearIterator<Int> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Int = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Int = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneIntArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [IntArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [IntArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableIntArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: IntArray,
): KoneSettableList<Int> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Int =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Int) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Int> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Int> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableIntArray].
     *
     * @param array The [IntArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: IntArray, index: Int = 0): KoneIntArray.Iterator(array, index), KoneSettableLinearIterator<Int> {
        override fun setNext(element: Int) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Int) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableIntArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [LongArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [LongArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneLongArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: LongArray,
): KoneList<Long> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Long =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Long> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Long> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneLongArray].
     *
     * @param array The [LongArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: LongArray, protected var index: Int = 0): KoneLinearIterator<Long> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Long = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Long = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneLongArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [LongArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [LongArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableLongArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: LongArray,
): KoneSettableList<Long> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Long =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Long) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Long> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Long> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableLongArray].
     *
     * @param array The [LongArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: LongArray, index: Int = 0): KoneLongArray.Iterator(array, index), KoneSettableLinearIterator<Long> {
        override fun setNext(element: Long) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Long) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableLongArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [FloatArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [FloatArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneFloatArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: FloatArray,
): KoneList<Float> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Float =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Float> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Float> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneFloatArray].
     *
     * @param array The [FloatArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: FloatArray, protected var index: Int = 0): KoneLinearIterator<Float> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Float = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Float = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneFloatArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [FloatArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [FloatArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableFloatArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: FloatArray,
): KoneSettableList<Float> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Float =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Float) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Float> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Float> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableFloatArray].
     *
     * @param array The [FloatArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: FloatArray, index: Int = 0): KoneFloatArray.Iterator(array, index), KoneSettableLinearIterator<Float> {
        override fun setNext(element: Float) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Float) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableFloatArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [DoubleArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [DoubleArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneDoubleArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: DoubleArray,
): KoneList<Double> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Double =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<Double> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<Double> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneDoubleArray].
     *
     * @param array The [DoubleArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: DoubleArray, protected var index: Int = 0): KoneLinearIterator<Double> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): Double = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): Double = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneDoubleArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [DoubleArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [DoubleArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableDoubleArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: DoubleArray,
): KoneSettableList<Double> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): Double =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: Double) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<Double> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<Double> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableDoubleArray].
     *
     * @param array The [DoubleArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: DoubleArray, index: Int = 0): KoneDoubleArray.Iterator(array, index), KoneSettableLinearIterator<Double> {
        override fun setNext(element: Double) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: Double) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableDoubleArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [UByteArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [UByteArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneUByteArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: UByteArray,
): KoneList<UByte> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): UByte =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<UByte> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<UByte> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneUByteArray].
     *
     * @param array The [UByteArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: UByteArray, protected var index: Int = 0): KoneLinearIterator<UByte> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): UByte = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): UByte = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneUByteArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [UByteArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [UByteArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableUByteArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: UByteArray,
): KoneSettableList<UByte> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): UByte =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: UByte) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<UByte> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<UByte> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableUByteArray].
     *
     * @param array The [UByteArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: UByteArray, index: Int = 0): KoneUByteArray.Iterator(array, index), KoneSettableLinearIterator<UByte> {
        override fun setNext(element: UByte) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: UByte) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableUByteArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [UShortArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [UShortArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneUShortArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: UShortArray,
): KoneList<UShort> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): UShort =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<UShort> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<UShort> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneUShortArray].
     *
     * @param array The [UShortArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: UShortArray, protected var index: Int = 0): KoneLinearIterator<UShort> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): UShort = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): UShort = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneUShortArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [UShortArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [UShortArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableUShortArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: UShortArray,
): KoneSettableList<UShort> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): UShort =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: UShort) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<UShort> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<UShort> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableUShortArray].
     *
     * @param array The [UShortArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: UShortArray, index: Int = 0): KoneUShortArray.Iterator(array, index), KoneSettableLinearIterator<UShort> {
        override fun setNext(element: UShort) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: UShort) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableUShortArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [UIntArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [UIntArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneUIntArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: UIntArray,
): KoneList<UInt> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): UInt =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<UInt> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<UInt> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneUIntArray].
     *
     * @param array The [UIntArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: UIntArray, protected var index: Int = 0): KoneLinearIterator<UInt> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): UInt = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): UInt = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneUIntArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [UIntArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [UIntArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableUIntArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: UIntArray,
): KoneSettableList<UInt> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): UInt =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: UInt) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<UInt> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<UInt> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableUIntArray].
     *
     * @param array The [UIntArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: UIntArray, index: Int = 0): KoneUIntArray.Iterator(array, index), KoneSettableLinearIterator<UInt> {
        override fun setNext(element: UInt) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: UInt) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableUIntArray] class providing class-associated functionality.
     */
    public companion object
}

// FIXME: KT-42977
/**
 * An immutable wrapper for standard [ULongArray] with unsigned indexation that also implements [KoneList].
 *
 * @param array The backing [ULongArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneULongArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: ULongArray,
): KoneList<ULong> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> E): this(Array(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): ULong =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun iterator(): KoneLinearIterator<ULong> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneLinearIterator<ULong> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneLinearIterator] implementation for [KoneULongArray].
     *
     * @param array The [ULongArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal open class Iterator(val array: ULongArray, protected var index: Int = 0): KoneLinearIterator<ULong> {
        override fun hasNext(): Boolean = index < array.size
        override fun getNext(): ULong = if (hasNext()) array[index] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun moveNext() {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index++
        }
        override fun nextIndex(): UInt = if (hasNext()) index.toUInt() else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        
        override fun hasPrevious(): Boolean = index > 0
        override fun getPrevious(): ULong = if (hasPrevious()) array[index - 1] else indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
        override fun movePrevious() {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            index--
        }
        override fun previousIndex(): UInt = (index - 1).toUInt()
        
        override fun equals(other: Any?): Boolean = this === other
        override fun hashCode(): Int = super.hashCode()
        override fun toString(): String = "${super.toString()}[at index $index]"
    }
    
    /**
     * Companion object for [KoneULongArray] class providing class-associated functionality.
     */
    public companion object
}

/**
 * A wrapper for standard [ULongArray] with unsigned indexation that also implements [KoneSettableList].
 *
 * @param array The backing [ULongArray] instance.
 */
@OptIn(DelicateCollectionsInheritanceAPI::class)
@Serializable
@JvmInline
public value class KoneMutableULongArray(
    @IntentionallyMutableCollection(reason = API_DESIGN)
    internal val array: ULongArray,
): KoneSettableList<ULong> {
    // FIXME: KT-30915
//    public constructor(size: UInt, init: (UInt) -> ULong): this(ULongArray(size.toInt()) { init(it.toUInt()) })
    
    public override val size: UInt get() = array.size.toUInt()
    public override operator fun get(index: UInt): ULong =
        if (index in 0u ..< array.size.toUInt()) array[index.toInt()]
        else indexOutOfBoundsException(index, array.size.toUInt())
    public override operator fun set(index: UInt, element: ULong) {
        if (index !in 0u ..< array.size.toUInt()) indexOutOfBoundsException(index, array.size.toUInt())
        array[index.toInt()] = element
    }
    public override operator fun iterator(): KoneSettableLinearIterator<ULong> = Iterator(array)
    public override fun iteratorFrom(index: UInt): KoneSettableLinearIterator<ULong> {
        require(index <= size)
        return Iterator(array, index.toInt())
    }
    
    override fun toString(): String = array.contentToString()
    
    // FIXME: KT-24874
//    override fun hashCode(): Int = array.contentHashCode()
//    override fun equals(other: Any?): Boolean {
//        if (other !is KoneMutableUIntArray<*>) return false
//        return array.contentEquals(other.array)
//    }
    
    /**
     * [KoneSettableLinearIterator] implementation for [KoneMutableULongArray].
     *
     * @param array The [ULongArray] to iterate over.
     * @param index Stores current index of iterator's head. Must be from `0` to `array.size` inclusive.
     */
    internal class Iterator(array: ULongArray, index: Int = 0): KoneULongArray.Iterator(array, index), KoneSettableLinearIterator<ULong> {
        override fun setNext(element: ULong) {
            if (!hasNext()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index] = element
        }
        override fun setPrevious(element: ULong) {
            if (!hasPrevious()) indexOutOfBoundsException(index.toUInt(), array.size.toUInt())
            array[index - 1] = element
        }
    }
    
    /**
     * Companion object for [KoneMutableULongArray] class providing class-associated functionality.
     */
    public companion object
}