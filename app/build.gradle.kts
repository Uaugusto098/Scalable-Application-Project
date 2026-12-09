import org.jetbrains.kotlin.gradle.dsl.JvmTarget
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

android {
    namespace = "com.example.skeletonapp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.skeletonapp"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources=true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }


    flavorDimensions+="clientes"
    productFlavors {
        create("althea"){
            dimension="clientes"
            applicationIdSuffix=".Althea"
            resValue("string","app_name","AltheaApp")
            buildConfigField("String", "CONFIG_BASE_URL",
                "\"https://raw.githubusercontent.com/Uaugusto098/plexus-configs/main/\"")
            buildConfigField("String", "CONFIG_ARQUIVO", "\"althea.json\"")
        }

        create("mitre"){
            dimension="clientes"
            applicationIdSuffix=".mitrecasa"
            resValue("string","app_name","MitreApp")
            buildConfigField("String", "CONFIG_BASE_URL",
                "\"https://raw.githubusercontent.com/Uaugusto098/plexus-configs/main/\"")
            buildConfigField("String", "CONFIG_ARQUIVO", "\"mitre.json\"")
        }
        create("naeem"){
            dimension="clientes"
            applicationIdSuffix=".naeem"
            resValue("string","app_name","NaeemApp")
            buildConfigField("String", "CONFIG_BASE_URL",
                "\"https://raw.githubusercontent.com/Uaugusto098/plexus-configs/main/\"")
            buildConfigField("String", "CONFIG_ARQUIVO", "\"naeem.json\"")
        }

        create("plexus"){
            dimension="clientes"
            applicationIdSuffix=".plexus"
            resValue("string","app_name","PlexusApp")
            buildConfigField("String","CONFIG_BASE_URL",
                "\"https://raw.githubusercontent.com/Uaugusto098/plexus-configs/main/\"")
            buildConfigField("String","CONFIG_ARQUIVO","\"plexus.json\"")
        }

        create("noelandia"){
            dimension="clientes"
            applicationIdSuffix=".noelandia"
            resValue("string","app_name","NoelandiaApp")
            buildConfigField("String","CONFIG_BASE_URL",
                "\"https://raw.githubusercontent.com/Uaugusto098/plexus-configs/main/\"")
            buildConfigField("String","CONFIG_ARQUIVO","\"noelandia.json\"")
        }
    }


    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.compose.remote.creation.core)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.material3.adaptive.navigation3)
    implementation(libs.kotlinx.serialization.core)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)



}