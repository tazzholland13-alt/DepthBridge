plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.depthbridge"
    compileSdk = 35
    defaultConfig {
        applicationId = "dev.depthbridge"
        minSdk = 26
        targetSdk = 35
        versionCode = 3
        versionName = "0.2.1"
        manifestPlaceholders["appLabel"] = "DepthBridge"
    }
    // Optional private CI signing. No signing material is stored in this repo.
    val privateKeyPath = System.getenv("DEPTHBRIDGE_KEYSTORE_PATH")
    if (!privateKeyPath.isNullOrBlank()) {
        signingConfigs.getByName("debug").apply {
            storeFile = file(privateKeyPath)
            storePassword = requireNotNull(System.getenv("DEPTHBRIDGE_STORE_PASSWORD"))
            keyAlias = requireNotNull(System.getenv("DEPTHBRIDGE_KEY_ALIAS"))
            keyPassword = requireNotNull(System.getenv("DEPTHBRIDGE_KEY_PASSWORD"))
        }
    }
    buildTypes {
        release { isMinifyEnabled = false }
        create("diagnostic") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".diagnostic"
            versionNameSuffix = "-diagnostic"
            manifestPlaceholders["appLabel"] = "DepthBridge Diagnostic"
            matchingFallbacks += listOf("debug")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
