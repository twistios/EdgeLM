pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
    versionCatalogs {
        val libs by creating {
            version("agp", "8.9.2")
            version("kotlin-android", "2.2.21")
            version("kotlinx-coroutines-android", "1.8.1")
            version("nanohttpd", "2.3.1")
            version("androidx-activity-ktx", "1.9.0")
            version("androidx-core-splashscreen", "1.0.1")
            version("androidx-work-runtime-ktx", "2.9.1")
            version("androidx-lifecycle-runtime-ktx", "2.8.3")
            version("litertlm-android", "0.16.1")
            version("junit", "4.13.2")

            library("kotlinx-coroutines-android", "org.jetbrains.kotlinx", "kotlinx-coroutines-android")
                .version("1.8.1")
            library("nanohttpd", "org.nanohttpd", "nanohttpd")
                .version("2.3.1")
            library("androidx-activity-ktx", "androidx.activity", "activity-ktx")
                .version("1.9.0")
            library("androidx-core-splashscreen", "androidx.core", "core-splashscreen")
                .version("1.0.1")
            library("androidx-work-runtime-ktx", "androidx.work", "work-runtime-ktx")
                .version("2.9.1")
            library("androidx-lifecycle-runtime-ktx", "androidx.lifecycle", "lifecycle-runtime-ktx")
                .version("2.8.3")
            library("litertlm-android", "com.google.ai.edge.litertlm", "litertlm-android")
                .version("0.16.1")
            library("junit", "junit", "junit")
                .version("4.13.2")

            plugin("com-android-application", "com.android.application")
                .version("8.9.2")
            plugin("com-android-library", "com.android.library")
                .version("8.9.2")
            plugin("org-jetbrains-kotlin-android", "org.jetbrains.kotlin.android")
                .version("2.2.21")
        }
    }
}

rootProject.name = "EdgeLM"

// Phase 0 spike modules
include(":contract")        // shared AIDL Binder contract
include(":runtime-service") // the shared, out-of-process inference service (hosts llama.cpp via JNI)
include(":sdk")             // thin client: EdgeLM.chat() — hides Binder from apps
include(":demo-app-a")      // first consumer app
include(":demo-app-b")      // second consumer app (proves shared-memory across UIDs)
