import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

val keystoreProperties = Properties().apply {
    val f = rootProject.file("key.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

android {
    namespace = "com.wishnewjam.dubstepfm"
    // Pinned ahead of flutter.compileSdkVersion (still 36 on Flutter 3.44.9) so
    // we compile against Android 17 / API 37, the latest stable platform.
    compileSdk = 37
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        // TODO: Specify your own unique Application ID (https://developer.android.com/studio/build/application-id.html).
        applicationId = "com.wishnewjam.dubstepfm"
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        minSdk = flutter.minSdkVersion
        // Pinned ahead of flutter.targetSdkVersion (still 36) to satisfy Play's
        // latest target-API requirement.
        targetSdk = 37
        versionCode = flutter.versionCode
        versionName = flutter.versionName

        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
    }

    packaging {
        jniLibs {
            // Extract native libs (libflutter.so, libapp.so, …) onto the
            // filesystem at install time instead of leaving them compressed in
            // the APK. AGP defaults this to false (extractNativeLibs="false"),
            // but ReLinker — used by the Flutter loader — throws
            // MissingLibraryException ("only found: []") on some devices and
            // sideload / split-install paths when the libs stay in-APK.
            useLegacyPackaging = true
            excludes += setOf("lib/x86/**", "lib/x86_64/**")
        }
    }

    signingConfigs {
        create("release") {
            keyAlias = keystoreProperties["keyAlias"] as String?
            keyPassword = keystoreProperties["keyPassword"] as String?
            storeFile = (keystoreProperties["storeFile"] as String?)
                ?.replaceFirst("^~".toRegex(), System.getProperty("user.home"))
                ?.let { file(it) }
            storePassword = keystoreProperties["storePassword"] as String?
        }
    }

    buildTypes {
        release {
            signingConfig = if (keystoreProperties.isEmpty)
                signingConfigs.getByName("debug")
            else
                signingConfigs.getByName("release")
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:34.14.1"))
    implementation("com.google.firebase:firebase-crashlytics-ndk")
}
