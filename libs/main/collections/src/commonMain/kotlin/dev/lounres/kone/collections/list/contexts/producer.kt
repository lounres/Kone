/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.collections.list.contexts

import dev.lounres.kone.collections.DelicateCollectionsInheritanceAPI
import dev.lounres.kone.collections.list.*


@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneListFactory {
    public fun <Element> empty(): KoneList<Element>
    public fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> {
        public val elementsNumber: UInt
        public fun accept(element: Element)
        public fun submit(): KoneList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneSettableListFactory : KoneListFactory {
    override fun <Element> empty(): KoneSettableList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneSettableList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneResizableMutableListFactory : KoneSettableListFactory {
    override fun <Element> empty(): KoneMutableList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneSettableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneMutableList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneGrowableMutableListFactory : KoneSettableListFactory {
    override fun <Element> empty(): KoneGrowableMutableList<Element>
    public fun <Element> empty(initialCapacity: UInt): KoneGrowableMutableList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>
    public fun <Element> prepareFor(initialCapacity: UInt, size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneSettableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneGrowableMutableList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneFixedCapacityMutableListFactory : KoneSettableListFactory {
    override fun <Element> empty(): KoneMutableList<Element>
    public fun <Element> empty(initialCapacity: UInt): KoneMutableList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>
    public fun <Element> prepareFor(initialCapacity: UInt, size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneSettableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneMutableList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneNoddedListFactory : KoneListFactory {
    override fun <Element> empty(): KoneNoddedList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneNoddedList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneSettableNoddedListFactory : KoneNoddedListFactory, KoneSettableListFactory {
    override fun <Element> empty(): KoneSettableNoddedList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneNoddedListFactory.ElementsAcceptor<Element>, KoneSettableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneSettableNoddedList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneResizableMutableNoddedListFactory : KoneSettableNoddedListFactory, KoneResizableMutableListFactory {
    override fun <Element> empty(): KoneMutableNoddedList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneSettableNoddedListFactory.ElementsAcceptor<Element>, KoneResizableMutableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneMutableNoddedList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneGrowableMutableNoddedListFactory : KoneSettableNoddedListFactory, KoneGrowableMutableListFactory {
    override fun <Element> empty(): KoneGrowableMutableNoddedList<Element>
    override fun <Element> empty(initialCapacity: UInt): KoneGrowableMutableNoddedList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>
    override fun <Element> prepareFor(initialCapacity: UInt, size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneSettableNoddedListFactory.ElementsAcceptor<Element>, KoneGrowableMutableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneGrowableMutableNoddedList<Element>
    }
}

@SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
public interface KoneFixedCapacityMutableNoddedListFactory : KoneSettableNoddedListFactory, KoneFixedCapacityMutableListFactory {
    override fun <Element> empty(): KoneMutableNoddedList<Element>
    override fun <Element> empty(initialCapacity: UInt): KoneMutableNoddedList<Element>
    override fun <Element> prepareFor(size: UInt): ElementsAcceptor<Element>
    override fun <Element> prepareFor(initialCapacity: UInt, size: UInt): ElementsAcceptor<Element>

    @SubclassOptInRequired(DelicateCollectionsInheritanceAPI::class)
    public interface ElementsAcceptor<Element> : KoneSettableNoddedListFactory.ElementsAcceptor<Element>, KoneFixedCapacityMutableListFactory.ElementsAcceptor<Element> {
        override val elementsNumber: UInt
        override fun accept(element: Element)
        override fun submit(): KoneMutableNoddedList<Element>
    }
}