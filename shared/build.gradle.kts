// Makara'nın tamamı burada: Android ve iPhone aynı Kotlin/Compose kodunu kullanır.
plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.kotlin.multiplatform.library)
  alias(libs.plugins.compose.multiplatform)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
}

kotlin {
  androidLibrary {
    namespace = "akin.makara.shared"
    compileSdk = 36
    minSdk = 24
    experimentalProperties["android.experimental.kmp.enableAndroidResources"] = true
  }

  // iosX64 yalnızca GitHub'ın Intel Mac simülatörü için
  listOf(iosArm64(), iosSimulatorArm64(), iosX64()).forEach { target ->
    target.binaries.framework {
      baseName = "Shared"
      isStatic = true
    }
  }

  sourceSets {
    commonMain.dependencies {
      api(compose.runtime)
      api(compose.foundation)
      api(compose.material3)
      api(compose.components.resources)
      implementation(libs.compose.ui.backhandler)
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.serialization.json)
      implementation(libs.kotlinx.datetime)
      implementation(libs.ktor.client.core)
      implementation(libs.coil.compose)
      implementation(libs.coil.network.ktor3)
    }
    androidMain.dependencies {
      implementation(libs.androidx.core.ktx)
      implementation(libs.androidx.activity.compose)
      implementation(libs.ktor.client.okhttp)
      implementation(libs.kotlinx.coroutines.android)
    }
    iosMain.dependencies {
      implementation(libs.ktor.client.darwin)
    }
  }
}

compose.resources {
  publicResClass = true
  packageOfResClass = "akin.makara.resources"
  generateResClass = always
}
