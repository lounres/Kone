/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.set

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI


/**
 * Represents a reified version of [KoneSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneReifiedSet<out Element> : KoneSet<@UnsafeVariance Element> {
    /**
     * Companion object for [KoneReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneRemovableReifiedSet<out Element> : KoneRemovableSet<@UnsafeVariance Element>, KoneReifiedSet<Element> {
    /**
     * Companion object for [KoneRemovableReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneMutableSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneMutableReifiedSet<Element> : KoneMutableSet<Element>, KoneRemovableReifiedSet<Element> {
    /**
     * Companion object for [KoneMutableReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneNoddedReifiedSet<out Element> : KoneNoddedSet<@UnsafeVariance Element>, KoneReifiedSet<Element> {
    /**
     * Companion object for [KoneNoddedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneRemovableNoddedReifiedSet<out Element> : KoneRemovableNoddedSet<@UnsafeVariance Element>, KoneRemovableReifiedSet<Element>, KoneNoddedReifiedSet<Element> {
    /**
     * Companion object for [KoneRemovableNoddedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneMutableNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneMutableNoddedReifiedSet<Element> : KoneMutableNoddedSet<Element>, KoneMutableReifiedSet<Element>, KoneRemovableNoddedReifiedSet<Element> {
    /**
     * Companion object for [KoneMutableNoddedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneLinkedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneLinkedReifiedSet<out Element> : KoneReifiedSet<Element>, KoneLinkedSet<@UnsafeVariance Element> {
    /**
     * Companion object for [KoneLinkedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneRemovableLinkedReifiedSet<out Element> : KoneLinkedReifiedSet<Element>, KoneRemovableReifiedSet<Element>, KoneRemovableLinkedSet<@UnsafeVariance Element> {
    /**
     * Companion object for [KoneRemovableLinkedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneMutableLinkedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneMutableLinkedReifiedSet<Element> : KoneRemovableLinkedReifiedSet<Element>, KoneMutableReifiedSet<Element>, KoneMutableLinkedSet<Element> {
    /**
     * Companion object for [KoneMutableLinkedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneLinkedNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneLinkedNoddedReifiedSet<out Element> : KoneNoddedReifiedSet<Element>, KoneLinkedReifiedSet<Element>, KoneLinkedNoddedSet<@UnsafeVariance Element> {
    /**
     * Companion object for [KoneLinkedNoddedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneRemovableLinkedNoddedReifiedSet<out Element> : KoneLinkedNoddedReifiedSet<Element>, KoneRemovableLinkedReifiedSet<Element>, KoneRemovableNoddedReifiedSet<Element>, KoneRemovableLinkedNoddedSet<@UnsafeVariance Element> {
    /**
     * Companion object for [KoneRemovableLinkedNoddedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}

/**
 * Represents a reified version of [KoneMutableLinkedNoddedSet].
 */
@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneMutableLinkedNoddedReifiedSet<Element> : KoneRemovableLinkedNoddedReifiedSet<Element>, KoneMutableLinkedReifiedSet<Element>, KoneMutableNoddedReifiedSet<Element>, KoneMutableLinkedNoddedSet<Element> {
    
    /**
     * Companion object for [KoneMutableLinkedNoddedReifiedSet] interface providing interface-associated functionality.
     */
    public companion object
}