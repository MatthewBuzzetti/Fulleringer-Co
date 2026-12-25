// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // 8.5.1+ packages uncompressed native libraries 16 KB zip-aligned, for 16 KB page size devices.
    id("com.android.application") version "8.5.1" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    id("org.jetbrains.kotlin.multiplatform") version "2.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
    id("org.jetbrains.compose") version "1.7.3" apply false
    id("org.jlleitschuh.gradle.ktlint") version "11.6.1" apply false
}
