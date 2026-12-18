// Transit Room
//
// Today only :transit-core is built. It is pure Kotlin/JVM with no Android or PICO
// dependency, so it builds and tests anywhere a JDK is available.
//
// The PICO Spatial SDK scene module (:app) is NOT in the build yet: the PICO CLI,
// Spatial SDK, Android Studio plugin and emulator were not installed when this
// project was started. See SETUP_CHECKLIST.md and app/README.md. Once the official
// template has been generated with the PICO tooling, add `include(":app")` here and
// let :app depend on project(":transit-core").

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}

rootProject.name = "TransitRoom"

include(":transit-core")
