/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.testUtils.runners

import kotlinx.library.watchdog.IntentionallyOpen
import org.jetbrains.kotlin.test.initIdeaConfiguration
import org.jetbrains.kotlin.test.runners.AbstractKotlinCompilerTest
import org.jetbrains.kotlin.test.services.EnvironmentBasedStandardLibrariesPathProvider
import org.jetbrains.kotlin.test.services.KotlinStandardLibrariesPathProvider
import org.junit.jupiter.api.BeforeAll


/**
 * Base class for all Kotlin compiler plugins test runners.
 */
@IntentionallyOpen(reason = EXTERNAL_CONTRACT, description = "Kotlin testing framework uses runners as open classes to inherit them in tests.")
public abstract class KoneTestRunner : AbstractKotlinCompilerTest() {
    /**
     * Companion object for [KoneTestRunner] class providing class-associated functionality.
     */
    public companion object {
        /**
         * Sets up IntelliJ IDEA configuration for compiler tests.
         */
        @BeforeAll
        @JvmStatic
        public fun setUp() {
            initIdeaConfiguration()
        }
    }

    final override fun createKotlinStandardLibrariesPathProvider(): KotlinStandardLibrariesPathProvider =
        EnvironmentBasedStandardLibrariesPathProvider
}