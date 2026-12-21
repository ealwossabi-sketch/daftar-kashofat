import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val signingProps = Properties()
val signingPropsFile = rootProject.file("keystore.properties")
if (signingPropsFile.exists()) signingPropsFile.inputStream().use { signingProps.load(it) }

android {
    namespace = "com.daftar.kashofat"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.daftar.kashofat"
        minSdk = 24
        targetSdk = 35
        versionCode = 5
        versionName = "5.0"
    }

    signingConfigs {
        create("release") {
            val path = signingProps.getProperty("storeFile")
            if (!path.isNullOrBlank()) {
                storeFile = file(path)
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Debug is for local testing only; never used for the published APK.
        }
        release {
            isMinifyEnabled = false // Keep WebView JavaScript bridge methods intact for this first stable release.
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

tasks.register("validateReleaseSigning") {
    doLast {
        val props = Properties()
        val propsFile = rootProject.file("keystore.properties")
        require(propsFile.exists()) { "Missing keystore.properties; release builds must be signed." }
        propsFile.inputStream().use { props.load(it) }
        val keyPath = props.getProperty("storeFile") ?: error("Missing storeFile")
        require(file(keyPath).exists()) { "Release keystore file not found: $keyPath" }
        require(!props.getProperty("storePassword").isNullOrBlank()) { "Missing storePassword" }
        require(!props.getProperty("keyAlias").isNullOrBlank()) { "Missing keyAlias" }
        require(!props.getProperty("keyPassword").isNullOrBlank()) { "Missing keyPassword" }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn("validateReleaseSigning") }

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.biometric:biometric:1.1.0")
}
