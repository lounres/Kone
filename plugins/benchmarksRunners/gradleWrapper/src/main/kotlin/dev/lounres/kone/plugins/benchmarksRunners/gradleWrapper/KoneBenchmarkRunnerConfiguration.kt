/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.plugins.benchmarksRunners.gradleWrapper

import org.gradle.api.Named
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property


public interface KoneBenchmarkRunnerConfiguration : Named {
    public val runnerName: Property<String>
    
    public val rawArguments: MapProperty<String, String>
    
    public fun finalize()
}