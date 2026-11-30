plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
<<<<<<< Updated upstream
    alias(libs.plugins.ksp)
=======
>>>>>>> Stashed changes
}

android {
    namespace = "com.goksongitty.trackx"
    compileSdk {
<<<<<<< Updated upstream
        version = release(36)
=======
        version = release(37)
>>>>>>> Stashed changes
    }

    defaultConfig {
        applicationId = "com.goksongitty.trackx"
<<<<<<< Updated upstream
        minSdk = 26
        targetSdk = 36
=======
        minSdk = 24
        targetSdk = 37
>>>>>>> Stashed changes
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

<<<<<<< Updated upstream
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

=======
>>>>>>> Stashed changes
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
<<<<<<< Updated upstream
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
=======
    testImplementation(libs.junit)
>>>>>>> Stashed changes
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
<<<<<<< Updated upstream
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
=======
>>>>>>> Stashed changes
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}