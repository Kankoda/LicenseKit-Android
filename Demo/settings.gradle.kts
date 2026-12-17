pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
    }
    plugins {
        id("com.android.application") version "9.2.1"
        id("com.android.library") version "9.2.1"
        kotlin("plugin.compose") version "2.3.21"
    }
}

rootProject.name = "LicenseKitDemo"

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        // LicenseKit is attached to the LicenseKit-Android releases. See the README for more info.
        exclusiveContent {
            forRepository {
                ivy("https://github.com/Kankoda/LicenseKit-Android/releases/download") {
                    patternLayout { artifact("[revision]/[artifact].[ext]") }
                    metadataSources { gradleMetadata() }
                }
            }
            filter { includeGroup("com.kankoda") }
        }
    }
}

// The demo package is a library that uses LicenseKit to protect its features with a license.
include(":DemoPackage")
