// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}

// Fix the bogus 1.8.1 coroutines transitive dependency
        allprojects {
            configurations.all {
                resolutionStrategy {
                    dependencySubstitution {
                        substitute(module("org.jetbrains.kotlin:kotlin-coroutines-core:1.8.1"))
                            .using(module("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0"))
                            .because("1.8.1 does not exist; use stable 1.8.0")
                    }
                }
            }
        }