# Digified SDK Dependencies

## 1. Maven repositories

Add to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") } // transitive SDK dependencies (com.github.*)
        maven { url = uri("https://git.digified.io/api/v4/projects/224/packages/maven") } // Digified SDK
        maven { url = uri("https://europe-west3-maven.pkg.dev/talsec-artifact-repository/freerasp") } // freeRASP
    }
}
```

## 2. Dependencies

```kotlin
dependencies {
    implementation("io.digified:digified-ekyc:0.0.43-test")
    implementation("io.digified:digified-econtract:0.0.43-test")

    // Hilt (version must match the one the SDK was built with)
    implementation("com.google.dagger:hilt-android:2.57.1")
    ksp("com.google.dagger:hilt-compiler:2.57.1")
}
```

## 3. Plugins

```kotlin
plugins {
    id("com.google.devtools.ksp") version "2.2.10-2.0.2"
    id("com.google.dagger.hilt.android") version "2.60.1"
}
```

## 4. Configuration notes

- The Digified SDK is built with Hilt **2.57.1**. The Hilt runtime and compiler must use the same version so the SDK's precompiled `@AndroidEntryPoint` classes work.
- The Hilt Gradle plugin is `2.60.1` because 2.57.1's plugin is not compatible with AGP 9.
- The `Application` class must be annotated with `@HiltAndroidApp`.
- Required manifest permissions: `INTERNET`, `ACCESS_NETWORK_STATE`, `CAMERA`.
- `minSdk` 24, Java 11.
