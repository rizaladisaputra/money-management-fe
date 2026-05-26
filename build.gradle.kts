// Top-level build file — configure plugins shared by all submodules here.
plugins {
    id("com.android.application")    version "9.2.1" apply false
    id("com.android.library")        version "9.2.1" apply false
    id("org.jetbrains.kotlin.android") version "2.2.10" apply false
    id("com.google.dagger.hilt.android") version "2.59.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
