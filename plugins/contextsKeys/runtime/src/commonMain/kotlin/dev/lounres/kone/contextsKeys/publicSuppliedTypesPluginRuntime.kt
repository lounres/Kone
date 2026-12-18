/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.contextsKeys

import dev.lounres.kone.contexts.KoneContext
import dev.lounres.kone.registry.SuppliedTypeRegistryKey


/**
 * Marks classes/interfaces/etc. which inherit [KoneContext]
 * to generate for them nested classes `Key`
 * which is a simple implementation of [SuppliedTypeRegistryKey].
 *
 * The annotation (and the whole plugin) is made only to replace typical boilerplate
 * ```
 * public interface NewContext<TypeParameter1, TypeParameter2, ...> : KoneContext, OldContext1<...>, OldContext2<...>, ... {
 *     // The interface declarations here...
 *
 *     @Suppliable
 *     public class Key<@Supply TypeParameter1, @Supply TypeParameter2, ...> : SuppliedTypeRegistryKey<NewContext<TypeParameter1, TypeParameter2, ...>>() {
 *         override fun toString(): String = SuppliedType.of<Key<TypeParameter1, TypeParameter2, ...>>().toString()
 *
 *         override val impliedKeys: ImpliedKeysRegistry<NewContext<TypeParameter1, TypeParameter2, ...>> by lazy {
 *             ImpliedKeysRegistry {
 *                 OldContext1.Key<...>().impliesSame()
 *                 OldContext2.Key<...>().impliesSame()
 *                 // ...
 *             }
 *         }
 *     }
 * }
 * ```
 * with just
 * ```
 * @GenerateKoneContextKey
 * public interface NewContext<TypeParameter1, TypeParameter2, ...> : KoneContext, OldContext1<...>, OldContext2<...>, ... {
 *     // The interface declarations here...
 * }
 * ```
 */
@Target(AnnotationTarget.CLASS)
public annotation class GenerateKoneContextKey