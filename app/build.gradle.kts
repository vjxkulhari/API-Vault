plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "com.apikeyvault.app"
  compileSdk = 36
  val releaseVersionCode = providers.gradleProperty("appVersionCode").orNull?.toIntOrNull()
  val releaseVersionName = providers.gradleProperty("appVersionName").orNull?.takeIf { it.isNotBlank() }

  defaultConfig {
    applicationId = "com.apikeyvault.app"
    minSdk = 26
    targetSdk = 36
    versionCode = releaseVersionCode ?: 4
    versionName = releaseVersionName ?: "1.0.3"
  }

  signingConfigs {
    create("release") {
      val storeFilePath = providers.gradleProperty("android.injected.signing.store.file").orNull
        ?: System.getenv("ANDROID_KEYSTORE_FILE")
      val storePass = providers.gradleProperty("android.injected.signing.store.password").orNull
        ?: System.getenv("ANDROID_KEYSTORE_PASSWORD")
      val alias = providers.gradleProperty("android.injected.signing.key.alias").orNull
        ?: System.getenv("ANDROID_KEY_ALIAS")
      val keyPass = providers.gradleProperty("android.injected.signing.key.password").orNull
        ?: System.getenv("ANDROID_KEY_PASSWORD")

      if (!storeFilePath.isNullOrBlank() && !storePass.isNullOrBlank() && !alias.isNullOrBlank() && !keyPass.isNullOrBlank()) {
        storeFile = file(storeFilePath)
        storePassword = storePass
        keyAlias = alias
        keyPassword = keyPass
      }
    }
  }

  buildTypes {
    release {
      signingConfig = signingConfigs.getByName("release")
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = false
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  // Security & Serialization
  implementation(libs.androidx.biometric)
  implementation(libs.kotlinx.serialization.json)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)
}
