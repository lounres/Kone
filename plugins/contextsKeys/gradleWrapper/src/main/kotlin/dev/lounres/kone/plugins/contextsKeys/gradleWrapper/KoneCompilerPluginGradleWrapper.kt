/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.contextsKeys.gradleWrapper

import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitSupportPlugin


/**
 * Gradle wrapper plugin for contexts keys Kotlin compiler plugin.
 *
 * Applies the compiler plugin and its runtime to all compilations.
 * Has no configuration.
 */
public class KoneCompilerPluginGradleWrapper : DevKitSupportPlugin(KonePluginInfo.PLUGIN_INFO)