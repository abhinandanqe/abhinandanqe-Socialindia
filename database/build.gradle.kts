plugins {
  alias(libs.plugins.android.library)
  alias(libs.plugins.google.devtools.ksp)
}

android {
  namespace = "com.example.database"
  compileSdk = 35

  defaultConfig {
    minSdk = 26
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
}

dependencies {
  api(libs.androidx.room.ktx)
  api(libs.androidx.room.runtime)
  "ksp"(libs.androidx.room.compiler)
}

ksp {
  arg("room.generateKotlin", "false")
}
