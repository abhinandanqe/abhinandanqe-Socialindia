plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "com.example.core"
  compileSdk = 35

  defaultConfig {
    minSdk = 26
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }

  buildFeatures {
    compose = true
  }
}

configurations.all {
  resolutionStrategy {
    force("com.github.ZEGOCLOUD:zego_uikit_plugin_adapter_android:3.0.6")
    eachDependency {
      if (requested.group == "com.github.ZEGOCLOUD" && requested.name == "zego_uikit_plugin_adapter_android") {
        useVersion("3.0.6")
        because("Force exact version to avoid JitPack 401 on dynamic range [3.0.0,)")
      }
    }
  }
}

dependencies {
  api(project(":database"))
  api("androidx.appcompat:appcompat:1.6.1")
  api("com.google.android.material:material:1.10.0")
  api("com.github.ZEGOCLOUD:zego_uikit_plugin_adapter_android:3.0.6")
  api("com.github.ZEGOCLOUD:zego_uikit_prebuilt_live_streaming_android:3.4.1")

  api(platform(libs.androidx.compose.bom))
  api(platform("com.google.firebase:firebase-bom:34.17.0"))
  api(libs.firebase.auth)
  api(libs.firebase.firestore)
  api(libs.firebase.storage)
  api(libs.firebase.functions)
  api(libs.firebase.messaging)
  api("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.6.4")

  api(libs.accompanist.permissions)
  api(libs.androidx.activity.compose)
  api(libs.androidx.camera.camera2)
  api(libs.androidx.camera.core)
  api(libs.androidx.camera.lifecycle)
  api(libs.androidx.camera.view)
  api("androidx.camera:camera-video:1.5.0")
  api("com.google.mlkit:face-detection:16.1.7")
  api("com.google.mlkit:face-mesh-detection:16.0.0-beta3")
  api(libs.androidx.compose.material.icons.core)
  api(libs.androidx.compose.material.icons.extended)
  api(libs.androidx.compose.material3)
  api(libs.androidx.compose.ui)
  api(libs.androidx.compose.ui.graphics)
  api(libs.androidx.compose.ui.tooling.preview)
  api(libs.kotlinx.serialization.json)
  api("com.google.android.gms:play-services-auth:21.0.0")
  api("androidx.credentials:credentials:1.3.0")
  api("androidx.biometric:biometric:1.1.0")
  api("androidx.credentials:credentials-play-services-auth:1.3.0")
  api("com.google.android.libraries.identity.googleid:googleid:1.1.1")
  api(libs.androidx.core.ktx)
  api(libs.androidx.lifecycle.runtime.compose)
  api(libs.androidx.lifecycle.runtime.ktx)
  api("androidx.work:work-runtime-ktx:2.10.0")
  api(libs.androidx.lifecycle.viewmodel.compose)
  api(libs.androidx.navigation.compose)
  api(libs.coil.compose)
  api(libs.coil.video)
  api(libs.coil.gif)
  api(libs.kotlinx.coroutines.android)
  api(libs.kotlinx.coroutines.core)
  api(libs.okhttp)
  api(libs.zxing.core)
  api(libs.play.services.location)
  api(libs.retrofit)
  api(libs.converter.kotlinx.serialization)
  api(libs.androidx.media3.exoplayer)
  api(libs.androidx.media3.ui)
  api(libs.androidx.media3.common)
  api(libs.androidx.media3.transformer)
  api(libs.androidx.media3.effect)
  api(libs.androidx.media3.datasource.okhttp)
}

composeCompiler {
  includeSourceInformation = false
  includeTraceMarkers = false
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
  compilerOptions {
    freeCompilerArgs.add("-opt-in=androidx.compose.material3.ExperimentalMaterial3Api")
    freeCompilerArgs.add("-opt-in=androidx.compose.foundation.ExperimentalFoundationApi")
    freeCompilerArgs.add("-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi")
  }
}
