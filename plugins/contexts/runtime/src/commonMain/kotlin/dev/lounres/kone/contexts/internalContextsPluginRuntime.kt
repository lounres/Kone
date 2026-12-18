/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

@file:Suppress("FunctionName", "ObjectPropertyName")

package dev.lounres.kone.contexts

import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyUndocumented


private class ContextsPluginException(message: String? = null, reason: Throwable? = null) : IllegalStateException(message, reason)

@PublishedApi
internal fun contextsPluginExceptionForRuntimeDeclarations(): Nothing = throw ContextsPluginException(contextsPluginExceptionForRuntimeDeclarationsMessage)

@IntentionallyUndocumented(reason = ExemptionReason.TODO, description = "This is a helper for 'receivers { ... }', 'contexts { ... }', and 'KoneContext.unwrap { ... }' functions which are very unstable.")
public fun <T> _koneContextsPluginScopeArgumentStub(): T = contextsPluginExceptionForRuntimeDeclarations()