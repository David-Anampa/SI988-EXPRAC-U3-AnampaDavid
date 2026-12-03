import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("kotlin-android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.reader(Charsets.UTF_8).use { reader ->
        keystoreProperties.load(reader)
    }
}

android {
    namespace = "ap.sitra.luz.clinica"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    defaultConfig {
        applicationId = "ap.sitra.luz.clinica"
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        versionCode = flutter.versionCode
        versionName = flutter.versionName
        multiDexEnabled = true
    }

    signingConfigs {
        create("release") {
            val envStorePath = System.getenv("KEYSTORE_PATH")
            val envStorePass = System.getenv("KEYSTORE_PASSWORD")
            val envKeyAlias = System.getenv("KEY_ALIAS")
            val envKeyPass = System.getenv("KEY_PASSWORD")

            val resolvedStorePath = envStorePath ?: keystoreProperties.getProperty("storeFile")
            if (!resolvedStorePath.isNullOrBlank()) {
                storeFile = file(resolvedStorePath)
            }
            storePassword = envStorePass ?: keystoreProperties.getProperty("storePassword")
            keyAlias = envKeyAlias ?: keystoreProperties.getProperty("keyAlias")
            keyPassword = envKeyPass ?: keystoreProperties.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            val hasEnvSigning = !System.getenv("KEYSTORE_PATH").isNullOrBlank() &&
                !System.getenv("KEYSTORE_PASSWORD").isNullOrBlank() &&
                !System.getenv("KEY_ALIAS").isNullOrBlank() &&
                !System.getenv("KEY_PASSWORD").isNullOrBlank()
            val hasFileSigning = keystorePropertiesFile.exists() &&
                !keystoreProperties.getProperty("storePassword").isNullOrBlank()
            signingConfig = if (hasEnvSigning || hasFileSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
}

flutter {
    source = "../.."
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}
