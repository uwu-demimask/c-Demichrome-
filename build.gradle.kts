// Root build file. AGP 9's built-in Kotlin support means there is
// deliberately no `org.jetbrains.kotlin.android` plugin declared anywhere
// in this project — see app/build.gradle.kts for the full explanation.
plugins {
    id("com.android.application") version "9.1.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.20" apply false
    id("com.google.devtools.ksp") version "2.3.20-2.0.4" apply false
}
