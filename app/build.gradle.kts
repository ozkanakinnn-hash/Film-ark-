plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
}

fun prop(name: String) = providers.gradleProperty(name).orNull.orEmpty().trim()
val keystorePath: String? = System.getenv("KEYSTORE_PATH")

android {
  namespace = "akin.makara"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "akin.ai5" // yayından sonra değişmez
    minSdk = 24
    targetSdk = 36
    versionCode = prop("APP_VERSION_CODE").toInt()
    versionName = prop("APP_VERSION_NAME")
  }

  // clean = reklam SDK'sı hiç yok (şu anki yayın). ads = banner + yerel + geçiş reklamı (ileride).
  flavorDimensions += "monetization"
  productFlavors {
    create("clean") { dimension = "monetization"; isDefault = true }
    create("ads") { dimension = "monetization" }
  }

  signingConfigs {
    if (keystorePath != null) create("release") {
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = System.getenv("KEY_ALIAS") ?: "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
  }
  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (keystorePath != null) signingConfig = signingConfigs.getByName("release")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures { compose = true; buildConfig = true }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  lint { disable += "GradleDependency"; disable += "AndroidGradlePluginVersion" }
}

// Reklam kimlikleri: hata ayıklamada her zaman Google'ın test birimleri, yayında gradle.properties
androidComponents {
  onVariants(selector().withFlavor("monetization" to "ads")) { variant ->
    val release = variant.buildType == "release"
    val ids = listOf(
      Triple("ADMOB_APP_ID", "ca-app-pub-3940256099942544~3347511713", "admobAppId"),
      Triple("ADMOB_BANNER_ID", "ca-app-pub-3940256099942544/9214589741", null),
      Triple("ADMOB_NATIVE_ID", "ca-app-pub-3940256099942544/2247696110", null),
      Triple("ADMOB_INTERSTITIAL_ID", "ca-app-pub-3940256099942544/1033173712", null),
    )
    ids.forEach { (key, test, placeholder) ->
      val value = if (release) prop(key) else test
      if (placeholder != null) variant.manifestPlaceholders.put(placeholder, value)
      variant.buildConfigFields!!.put(key, com.android.build.api.variant.BuildConfigField("String", "\"$value\"", null))
    }
  }
}
tasks.matching { it.name == "preAdsReleaseBuild" }.configureEach {
  val missing = listOf("ADMOB_APP_ID", "ADMOB_BANNER_ID", "ADMOB_NATIVE_ID", "ADMOB_INTERSTITIAL_ID").filter { prop(it).isEmpty() }
  doFirst { check(missing.isEmpty()) { "Reklamlı yayın için gradle.properties içinde eksik: $missing" } }
}

dependencies {
  implementation(project(":shared"))
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.core.ktx)
  "adsImplementation"(libs.play.services.ads)
  "adsImplementation"(libs.ump)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.ktor.client.core)
  testImplementation(libs.junit)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.test.core)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.kotlinx.serialization.json)
  testImplementation(libs.ktor.client.mock)
  testImplementation(libs.coil.compose)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
}
