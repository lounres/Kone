/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.testUtils.runners

import kotlinx.library.watchdog.ExemptionReason.EXTERNAL_CONTRACT
import kotlinx.library.watchdog.IntentionallyOpen
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString
import org.jetbrains.kotlin.test.Constructor
import org.jetbrains.kotlin.test.builders.TestConfigurationBuilder
import org.jetbrains.kotlin.test.services.EnvironmentConfigurator
import org.jetbrains.kotlin.test.services.TestPhase


/**
 * Base class for all Kotlin compiler plugins frontend JVM test runners.
 */
@IntentionallyOpen(reason = EXTERNAL_CONTRACT, description = "Kotlin testing framework uses runners as open classes to inherit them in tests.")
@IntentionallyWithoutEqualsHashCodeOrToString(reason = EXTERNAL_CONTRACT, description = "Kotlin testing framework does not use 'equals', 'hashCode', or 'toString' methods. It's fine to live without them.")
public open class KoneFrontendJvmTestRunner(private val pluginConfigurator: Constructor<EnvironmentConfigurator>) : KoneJvmTestRunner() {
    final override val runPipelineTillPhase: TestPhase = TestPhase.FRONTEND
    final override fun configure(builder: TestConfigurationBuilder) {
        builder.useConfigurators(pluginConfigurator)
    }
}