/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.utils

import dev.lounres.kone.collections.iterable.KoneIterable
import dev.lounres.kone.collections.iterator.next
import dev.lounres.kone.collections.map.*
import dev.lounres.kone.maybe.Maybe
import dev.lounres.kone.maybe.None
import dev.lounres.kone.maybe.Some
import dev.lounres.kone.relations.*
import kotlinx.library.watchdog.IntentionallyRequiredParameterAfterOptional
import kotlin.contracts.InvocationKind.AT_MOST_ONCE
import kotlin.contracts.InvocationKind.EXACTLY_ONCE


// TODO: Add contextual analogues to map-returning functions

public inline fun <K, V, R> KoneMap<in K, V>.computeOn(key: K, compute: (Maybe<V>) -> R): R
contract [ callsInPlace(compute, EXACTLY_ONCE) ] = compute(getMaybe(key))

public inline fun <K, V, R> KoneMap<K, V>.computeOnOrElse(key: K, defaultResult: () -> R, compute: (value: V) -> R): R
contract [ callsInPlace(defaultResult, AT_MOST_ONCE), callsInPlace(compute, AT_MOST_ONCE) ] =
    when (val value = getMaybe(key)) {
        is Some<V> -> compute(value.value)
        None -> defaultResult()
    }

public inline fun <K, V> KoneMutableMap<in K, V>.change(key: K, transform: (currentValue: V) -> V)
contract [ callsInPlace(transform, AT_MOST_ONCE) ] {
    val node = getNodeOrNull(key)
    if (node != null) node.value = transform(node.value)
}

@IgnorableReturnValue
public inline fun <K, V> KoneMutableMap<K, V>.setOrChange(key: K, valueOnSet: () -> V, transformOnChange: (currentValue: V) -> V): V
contract [ callsInPlace(valueOnPut, AT_MOST_ONCE), callsInPlace(transformOnChange, AT_MOST_ONCE) ] {
    val node = getNodeOrNull(key)
    return if (node != null) transformOnChange(node.value).also { node.value = it } else valueOnSet().also { this[key] = it }
}

public inline fun <K, V> KoneMap<K, V>.withChanged(
    key: K,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    transform: (currentValue: V) -> V
): KoneMap<K, V> contract [ callsInPlace(transform, AT_MOST_ONCE) ] =
    KoneMap.build(initialCapacity = size, keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder) {
        setAllFrom(this@withChanged)
        change(key, transform)
    }

// FIXME: Wait for KT-73135
//@Suppliable
//context(_: KoneContextRegistry)
//public inline fun <@Supply K, V> KoneMap<K, V>.withChangedContextual(
//    key: K,
//    transform: (currentValue: V) -> V
//): KoneMap<K, V> contract [ callsInPlace(transform, AT_MOST_ONCE) ] =
//    KoneMap.buildContextual(initialCapacity = size) {
//        +this@withChangedContextual
//        change(key, transform)
//    }

public inline fun <K, V> KoneMap<K, V>.withChangedReified(
    key: K,
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    transform: (currentValue: V) -> V
): KoneReifiedMap<K, V> contract [ callsInPlace(transform, AT_MOST_ONCE) ] =
    KoneReifiedMap.build(initialCapacity = size, keyReification = keyReification, keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder) {
        setAllFrom(this@withChangedReified)
        change(key, transform)
    }

public inline fun <reified K, V> KoneMap<K, V>.withChangedReified(
    key: K,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    transform: (currentValue: V) -> V
): KoneReifiedMap<K, V> contract [ callsInPlace(transform, AT_MOST_ONCE) ] =
    withChangedReified(
        key = key,
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        transform = transform,
    )

// FIXME: Wait for KT-73135
//@Suppliable
//context(_: KoneContextRegistry)
//public inline fun <@Supply K, V> KoneMap<K, V>.withChangedContextualReified(
//    key: K,
//    transform: (currentValue: V) -> V
//): KoneReifiedMap<K, V> contract [ callsInPlace(transform, AT_MOST_ONCE) ] =
//    KoneReifiedMap.buildContextual(initialCapacity = size) {
//        setAllFrom(this@withChangedContextualReified)
//        change(key, transform)
//    }

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <K, V> KoneMap<out K, V>.withSetOrChanged(
    key: K,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    valueOnSet: () -> V,
    transformOnChange: (currentValue: V) -> V
): KoneMap<K, V> contract [ callsInPlace(valueOnPut, AT_MOST_ONCE), callsInPlace(transformOnChange, AT_MOST_ONCE) ] =
    KoneMap.build(initialCapacity = size + 1u, keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder) {
        setAllFrom(this@withSetOrChanged)
        setOrChange(key, valueOnSet, transformOnChange)
    }

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <K, V> KoneMap<out K, V>.withSetOrChangedReified(
    key: K,
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    valueOnSet: () -> V,
    transformOnChange: (currentValue: V) -> V
): KoneReifiedMap<K, V> contract [ callsInPlace(valueOnPut, AT_MOST_ONCE), callsInPlace(transformOnChange, AT_MOST_ONCE) ] =
    KoneReifiedMap.build(initialCapacity = size + 1u, keyReification = keyReification, keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder) {
        setAllFrom(this@withSetOrChangedReified)
        setOrChange(key, valueOnSet, transformOnChange)
    }

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <reified K, V> KoneMap<out K, V>.withSetOrChangedReified(
    key: K,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    valueOnSet: () -> V,
    transformOnChange: (currentValue: V) -> V
): KoneReifiedMap<K, V> contract [ callsInPlace(valueOnPut, AT_MOST_ONCE), callsInPlace(transformOnChange, AT_MOST_ONCE) ] =
    withSetOrChangedReified(
        key = key,
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        valueOnSet = valueOnSet,
        transformOnChange = transformOnChange,
    )

@IgnorableReturnValue
public fun <K, V, D: KoneMutableMap<K, V>> KoneMap<out K, V>.copyTo(destination: D): D {
    for (entry in this) {
        destination[entry.key] = entry.value
    }
    return destination
}

@IgnorableReturnValue
public inline fun <K, V: W, W, D: KoneMutableMap<K, W>> KoneMap<out K, V>.copyToBy(destination: D, resolve: (key: K, currentValue: W, newValue: V) -> W): D {
    for (entry in this) {
        destination.setOrChange(entry.key, { entry.value }, { resolve(entry.key, it, entry.value) })
    }
    return destination
}

@IgnorableReturnValue
public inline fun <K, V, W, D: KoneMutableMap<K, W>> KoneMap<out K, V>.copyMapTo(destination: D, transform: (KoneMapEntry<K, V>) -> W): D {
    for (entry in this) {
        destination[entry.key] = transform(entry)
    }
    return destination
}

@IgnorableReturnValue
public inline fun <K, V, W, D: KoneMutableMap<K, W>> KoneMap<out K, V>.copyMapToBy(destination: D, transform: (KoneMapEntry<K, V>) -> W, resolve: (key: K, currentValue: W, newValue: V) -> W): D {
    for (entry in this) {
        destination.setOrChange(entry.key, { transform(entry) }, { resolve(entry.key, it, entry.value) })
    }
    return destination
}

public fun <K, V, D: KoneMutableMap<in K, in V>> mergeTo(map1: KoneMap<out K, V>, map2: KoneMap<out K, V>, destination: D): D {
    for (entry in map1) {
        destination.set(entry.key, entry.value)
    }
    for (entry in map2) {
        destination.set(entry.key, entry.value)
    }
    return destination
}

public inline fun <K, V1: W, V2: W, W, D: KoneMutableMap<K, W>> mergeToBy(map1: KoneMap<out K, V1>, map2: KoneMap<out K, V2>, destination: D, resolve: (key: K, value1: V1, value2: V2) -> W): D {
    for (key in map2.keysView) {
        destination.remove(key)
    }
    for (entry in map1) {
        destination.set(entry.key, entry.value)
    }
    for (entry in map2) {
        @Suppress("UNCHECKED_CAST")
        destination.setOrChange(entry.key, { entry.value }, { resolve(entry.key, it as V1, entry.value) })
    }
    return destination
}

public fun <K, V1: W, V2: W, W> merge(
    map1: KoneMap<out K, V1>,
    map2: KoneMap<out K, V2>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
) : KoneMap<K, W> =
    mergeTo(map1, map2, KoneMutableMap.of(keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder))

public fun <K, V1: W, V2: W, W> mergeReified(
    map1: KoneMap<out K, V1>,
    map2: KoneMap<out K, V2>,
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
): KoneReifiedMap<K, W> =
    mergeTo(map1, map2, KoneMutableReifiedMap.of(keyReification = keyReification, keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder))

public inline fun <reified K, V1: W, V2: W, W> mergeReified(
    map1: KoneMap<out K, V1>,
    map2: KoneMap<out K, V2>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
): KoneReifiedMap<K, W> =
    mergeReified(
        map1 = map1,
        map2 = map2,
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
    )

public inline fun <K, V1: W, V2: W, W> mergeBy(
    map1: KoneMap<out K, V1>,
    map2: KoneMap<out K, V2>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    resolve: (key: K, value1: V1, value2: V2) -> W
): KoneMap<K, W> =
    mergeToBy(
        map1,
        map2,
        KoneMutableMap.of(
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        resolve
    )

public inline fun <K, V1: W, V2: W, W> mergeByReified(
    map1: KoneMap<out K, V1>,
    map2: KoneMap<out K, V2>,
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    resolve: (key: K, value1: V1, value2: V2) -> W
): KoneReifiedMap<K, W> =
    mergeToBy(
        map1,
        map2,
        KoneMutableReifiedMap.of(
            keyReification = keyReification,
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        resolve
    )

public inline fun <reified K, V1: W, V2: W, W> mergeByReified(
    map1: KoneMap<out K, V1>,
    map2: KoneMap<out K, V2>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    resolve: (key: K, value1: V1, value2: V2) -> W
): KoneReifiedMap<K, W> =
    mergeByReified(
        map1,
        map2,
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        resolve
    )

@IgnorableReturnValue
public inline fun <T, K, V, D : KoneMutableMap<K, V>> KoneIterable<T>.associateTo(destination: D, transform: (T) -> KoneMapEntry<K, V>, resolve: (key: K, currentValue: V, newValue: V) -> V): D {
    for (element in this) {
        val [key, value] = transform(element)
        destination.setOrChange(key, { value }, { resolve(key, it, value) })
    }
    return destination
}

public inline fun <T, K, V, D : KoneMutableMap<in K, V>> KoneIterable<T>.associateByTo(destination: D, keySelector: (T) -> K, valueTransform: (T) -> V, resolve: (key: K, currentValue: V, newValue: V) -> V): D {
    for (element in this) {
        val key = keySelector(element)
        val value = valueTransform(element)
        destination.setOrChange(key, { value }, { resolve(key, it, value) })
    }
    return destination
}

public inline fun <T, K, D : KoneMutableMap<K, T>> KoneIterable<T>.associateByTo(destination: D, keySelector: (T) -> K, resolve: (key: K, currentValue: T, newValue: T) -> T): D {
    for (element in this) {
        val key = keySelector(element)
        destination.setOrChange(key, { element }, { resolve(key, it, element) })
    }
    return destination
}

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, K, V> KoneIterable<T>.associate(
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    transform: (T) -> KoneMapEntry<K, V>,
    resolve: (key: K, currentValue: V, newValue: V) -> V
): KoneMap<K, V> =
    associateTo(KoneMutableMap.of(keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder), transform, resolve)

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, K, V> KoneIterable<T>.associateReified(
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    transform: (T) -> KoneMapEntry<K, V>,
    resolve: (key: K, currentValue: V, newValue: V) -> V
): KoneReifiedMap<K, V> =
    associateTo(KoneMutableReifiedMap.of(keyReification = keyReification, keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder), transform, resolve)

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, reified K, V> KoneIterable<T>.associateReified(
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    transform: (T) -> KoneMapEntry<K, V>,
    resolve: (key: K, currentValue: V, newValue: V) -> V,
): KoneReifiedMap<K, V> =
    associateReified(
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        transform = transform,
        resolve = resolve,
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, K, V> KoneIterable<T>.associateBy(
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    keySelector: (T) -> K,
    valueTransform: (T) -> V,
    resolve: (key: K, currentValue: V, newValue: V) -> V
): KoneMap<K, V> =
    associateByTo(
        KoneMutableMap.of(
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        keySelector,
        valueTransform,
        resolve
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, K, V> KoneIterable<T>.associateByReified(
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    keySelector: (T) -> K,
    valueTransform: (T) -> V,
    resolve: (key: K, currentValue: V, newValue: V) -> V,
): KoneReifiedMap<K, V> =
    associateByTo(
        KoneMutableReifiedMap.of(
            keyReification = keyReification,
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        keySelector,
        valueTransform,
        resolve,
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, reified K, V> KoneIterable<T>.associateByReified(
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    keySelector: (T) -> K,
    valueTransform: (T) -> V,
    resolve: (key: K, currentValue: V, newValue: V) -> V,
): KoneReifiedMap<K, V> =
    associateByReified(
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        keySelector,
        valueTransform,
        resolve,
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, K> KoneIterable<T>.associateBy(
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    keySelector: (T) -> K,
    resolve: (key: K, currentValue: T, newValue: T) -> T
): KoneMap<K, T> =
    associateByTo(
        KoneMutableMap.of(
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        keySelector,
        resolve
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, K> KoneIterable<T>.associateByReified(
    keyReification: Reification<K>,
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    keySelector: (T) -> K,
    resolve: (key: K, currentValue: T, newValue: T) -> T
): KoneReifiedMap<K, T> =
    associateByTo(
        KoneMutableReifiedMap.of(
            keyReification = keyReification,
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        keySelector,
        resolve
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <T, reified K> KoneIterable<T>.associateByReified(
    keyEquality: Equality<K> = Equality.defaultFor(),
    keyHashing: Hashing<K>? = null,
    keyOrder: Order<K>? = null,
    keySelector: (T) -> K,
    resolve: (key: K, currentValue: T, newValue: T) -> T
): KoneReifiedMap<K, T> =
    associateByReified(
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        keySelector,
        resolve
    )

@IgnorableReturnValue
public inline fun <K, V, W, D : KoneMutableMap<in K, W>> KoneMap<out K, V>.mapValuesTo(destination: D, transform: (KoneMapEntry<K, V>) -> W, resolve: (key: K, currentValue: W, newValue: W) -> W): D =
    nodesView.associateByTo(destination, { it.key }, transform, resolve)

@IgnorableReturnValue
public inline fun <K, V, L, D : KoneMutableMap<in L, V>> KoneMap<out K, V>.mapKeysTo(destination: D, transform: (KoneMapEntry<K, V>) -> L, resolve: (key: L, currentValue: V, newValue: V) -> V): D =
    nodesView.associateByTo(destination, transform, { it.value }, resolve)

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <K, V, L> KoneMap<out K, V>.mapKeys(
    keyEquality: Equality<L> = Equality.defaultFor(),
    keyHashing: Hashing<L>? = null,
    keyOrder: Order<L>? = null,
    transform: (KoneMapEntry<K, V>) -> L,
    resolve: (key: L, currentValue: V, newValue: V) -> V
): KoneMap<L, V> =
    mapKeysTo(KoneMutableMap.of(keyEquality = keyEquality, keyHashing = keyHashing, keyOrder = keyOrder), transform, resolve)

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <K, V, L> KoneMap<out K, V>.mapKeysReified(
    keyReification: Reification<L>,
    keyEquality: Equality<L> = Equality.defaultFor(),
    keyHashing: Hashing<L>? = null,
    keyOrder: Order<L>? = null,
    transform: (KoneMapEntry<K, V>) -> L,
    resolve: (key: L, currentValue: V, newValue: V) -> V,
): KoneReifiedMap<L, V> =
    mapKeysTo(
        KoneMutableReifiedMap.of(
            keyReification = keyReification,
            keyEquality = keyEquality,
            keyHashing = keyHashing,
            keyOrder = keyOrder,
        ),
        transform,
        resolve
    )

@IntentionallyRequiredParameterAfterOptional(reason = API_DESIGN)
public inline fun <K, V, reified L> KoneMap<out K, V>.mapKeysReified(
    keyEquality: Equality<L> = Equality.defaultFor(),
    keyHashing: Hashing<L>? = null,
    keyOrder: Order<L>? = null,
    transform: (KoneMapEntry<K, V>) -> L,
    resolve: (key: L, currentValue: V, newValue: V) -> V,
): KoneReifiedMap<L, V> =
    mapKeysReified(
        keyReification = Reification.defaultFor(),
        keyEquality = keyEquality,
        keyHashing = keyHashing,
        keyOrder = keyOrder,
        transform,
        resolve
    )

public inline fun <K, V, R> KoneMap<out K, V>.fold(initial: R, operation: (acc: R, KoneMapEntry<K, V>) -> R): R {
    var accumulator = initial
    for (element in this) accumulator = operation(accumulator, element)
    return accumulator
}

public inline fun <K, V, T: R, R> KoneMap<out K, V>.mapReduce(transform: (KoneMapEntry<K, V>) -> T, operation: (acc: R, T) -> R): R {
    val iterator = this.iterator()
    if (!iterator.hasNext()) throw UnsupportedOperationException("Empty collection can't be reduced.")
    var accumulator: R = transform(iterator.next())
    for (element in iterator) accumulator = operation(accumulator, transform(element))
    return accumulator
}

public inline fun <K, V, T: R, R> KoneMap<out K, V>.mapReduceOrNull(transform: (KoneMapEntry<K, V>) -> T, operation: (acc: R, T) -> R): R? {
    val iterator = this.iterator()
    if (!iterator.hasNext()) return null
    var accumulator: R = transform(iterator.next())
    for (element in iterator) accumulator = operation(accumulator, transform(element))
    return accumulator
}

public inline fun <K, V, T: R, R> KoneMap<out K, V>.mapReduceMaybe(transform: (KoneMapEntry<K, V>) -> T, operation: (acc: R, T) -> R): Maybe<R> {
    val iterator = this.iterator()
    if (!iterator.hasNext()) return None
    var accumulator: R = transform(iterator.next())
    for (element in iterator) accumulator = operation(accumulator, transform(element))
    return Some(accumulator)
}

public inline fun <K, V1, V2, R> mergingFold(
    map1: KoneMap<K, V1>,
    map2: KoneMap<K, V2>,
    initial: R,
    operation1: (acc: R, KoneMapEntry<K, V1>) -> R,
    operation2: (acc: R, KoneMapEntry<K, V2>) -> R,
    operationMerge: (acc: R, key: K, value1: V1, value2: V2) -> R
): R {
    var accumulator = initial
    for (element in map2) if (element.key !in map1) accumulator = operation2(accumulator, element)
    for (element in map1) accumulator =
        if (element.key !in map2) operation1(accumulator, element)
        else operationMerge(accumulator, element.key, element.value, map2[element.key]!!)
    return accumulator
}

public inline fun <K, V1, V2> mergingAny(
    map1: KoneMap<K, V1>,
    map2: KoneMap<K, V2>,
    operation1: (KoneMapEntry<K, V1>) -> Boolean,
    operation2: (KoneMapEntry<K, V2>) -> Boolean,
    operationMerge: (key: K, value1: V1, value2: V2) -> Boolean
): Boolean {
    for (element in map2) if (element.key !in map1 && operation2(element)) return true
    for (element in map1)
        if (element.key !in map2) { if(operation1(element)) return true }
        else if(operationMerge(element.key, element.value, map2[element.key]!!)) return true
    return false
}

public inline fun <K, V1, V2> mergingAll(
    map1: KoneMap<K, V1>,
    map2: KoneMap<K, V2>,
    operation1: (KoneMapEntry<K, V1>) -> Boolean,
    operation2: (KoneMapEntry<K, V2>) -> Boolean,
    operationMerge: (key: K, value1: V1, value2: V2) -> Boolean
): Boolean {
    for (element in map2) if (element.key !in map1 && !operation2(element)) return false
    for (element in map1)
        if (element.key !in map2) { if (!operation1(element)) return false }
        else if(!operationMerge(element.key, element.value, map2[element.key]!!)) return false
    return true
}

public inline fun <K, V1, V2> mergingNone(
    map1: KoneMap<K, V1>,
    map2: KoneMap<K, V2>,
    operation1: (KoneMapEntry<K, V1>) -> Boolean,
    operation2: (KoneMapEntry<K, V2>) -> Boolean,
    operationMerge: (key: K, value1: V1, value2: V2) -> Boolean
): Boolean {
    for (element in map2) if (element.key !in map1 && operation2(element)) return false
    for (element in map1)
        if (element.key !in map2) { if(operation1(element)) return false }
        else if(operationMerge(element.key, element.value, map2[element.key]!!)) return false
    return true
}