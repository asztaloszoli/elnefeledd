plugins {
    id("com.android.application") version "<agp_version>" apply false
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("kotlin-kapt") apply false
    id("org.jetbrains.kotlin.plugin.compose") version "1.4.7" apply false // Javított plugin
}

android {
    namespace = "com.example.elnefeledd6"
    compileSdk = 34  // Frissítve a legújabb Android verzióra

    defaultConfig {
        applicationId = "com.example.elnefeledd6"
        minSdk = 26
        targetSdk = 34  // Frissítve a legújabb Android verzióra
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17  // Frissítve Java 17-re
        targetCompatibility = JavaVersion.VERSION_17  // Frissítve Java 17-re
    }

    kotlinOptions {
        jvmTarget = "17"  // Frissítve Java 17-re
    }

    buildFeatures {
        viewBinding = true
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.4.7"  // Frissítve a Kotlin 1.9.0-nak megfelelően
    }
}

    pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
    dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories{
        google()
        mavenCentral()
    }
}

dependencies {
    implementation(libs.kotlin.stdlib)  // Frissítve 1.9.0-ra
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.room.runtime)  // Frissítve 2.5.2-re
    implementation(libs.androidx.room.ktx)  // Frissítve 2.5.2-re
    kapt(libs.androidx.room.compiler)  // Frissítve 2.5.2-re
    implementation(libs.kotlinx.coroutines.android)  // Frissítve 1.7.3-ra

    // Compose dependencies
    val composeBom = platform("androidx.compose:compose-bom:2023.08.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.ui)
    implementation(libs.ui.graphics)
    implementation(libs.ui.tooling.preview)
    implementation(libs.material3)
    debugImplementation(libs.ui.tooling)
    debugImplementation(libs.ui.test.manifest)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}



