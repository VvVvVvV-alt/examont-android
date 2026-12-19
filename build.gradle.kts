buildscript {
    ext {
        composeBom = "2024.10.00"
        navigationCompose = "2.8.0"
        hilt = "2.51.1"
        retrofit = "2.11.0"
        okhttp = "5.0.0-alpha.12"
        work = "2.10.0"
        securityCrypto = "1.1.0-alpha06"
        lifecycle = "2.8.2"
        koinTest = "4.0.1"
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.5.0")
        classpath("com.google.dagger:hilt-android-gradle-plugin:$hilt")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.21")
    }
}

allprojects {
    configurations.withType<org.gradle.api.artifacts.dsl.dependencies.ComponentMetadataRepository>() {
        // intentionally left empty
    }
}

tasks.register("clean", Delete) {
    delete(rootProject.buildDir)
}
