plugins { id("org.jetbrains.kotlin.plugin.serialization"); id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace = "com.capeops"
 compileSdk = 36
 defaultConfig { applicationId = "com.capeops"; minSdk = 26; targetSdk = 36; versionCode = 30; versionName = "2.5.2"; testInstrumentationRunner = "com.capeops.DebugGestureInstrumentation" }
 buildFeatures { compose = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies {
 implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
 implementation("androidx.activity:activity-compose:1.10.1")
 implementation(platform("androidx.compose:compose-bom:2025.04.01"))
 implementation("androidx.compose.material3:material3")
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
 testImplementation("junit:junit:4.13.2")
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

android { packaging { jniLibs { keepDebugSymbols += "**/libandroidx.graphics.path.so" } } }
