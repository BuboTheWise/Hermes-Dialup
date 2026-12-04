plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "io.hermes.dialup"
    compileSdk = 35

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }

    defaultConfig {
        applicationId = "io.hermes.dialup"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-poc"
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("DIALUP_KEYSTORE") ?: "keystore/release.keystore")
            storePassword = System.getenv("DIALUP_STORE_PW")
            keyAlias = System.getenv("DIALUP_KEY_ALIAS") ?: "dialup"
            keyPassword = System.getenv("DIALUP_KEY_PW")
        }
    }

    buildTypes {
        debug {}
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE.md"
            excludes += "/META-INF/LICENSE-notice.md"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("com.google.dagger:hilt-android:2.51")
    ksp("com.google.dagger:hilt-compiler:2.51")

    implementation("androidx.datastore:datastore-preferences:1.1.4")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:okhttp-dnsoverhttps:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.1")

    // Force Kotlin stdlib to 1.9.x to avoid 2.1.x transitive pulls
    configurations.all {
        resolutionStrategy.eachDependency {
            if (requested.name.contains("kotlin-stdlib")) {
                useVersion("1.9.23")
            }
            // KSP/app classpath: Hilt 2.51's hilt-processor expects a javapoet
            // that still has ClassName.canonicalName() (added in 1.12).
            // 1.12.0/1.13.0 both provide it; pin 1.12.0.
            if (requested.group == "com.squareup" && requested.name == "javapoet") {
                useVersion("1.12.0")
            }
        }
    }
}
