plugins { id("org.jetbrains.kotlin.plugin.serialization"); id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
val demoEnabled = providers.gradleProperty("demo").map { it.toBooleanStrict() }.orElse(false)
val cheatsEnabled = providers.gradleProperty("enableCheats").map { it.toBooleanStrict() }.orElse(!demoEnabled.get())
android {
 namespace = "com.capeops"
 compileSdk = 36
 defaultConfig { applicationId = "com.capeops"; minSdk = 26; targetSdk = 36; versionCode = 38; versionName = if(demoEnabled.get())"0.8-demo" else "2.8.0"; if(demoEnabled.get())applicationIdSuffix = ".demo"; resValue("string", "app_name", if(demoEnabled.get())"CAPE OPS Demo" else "CAPE OPS"); buildConfigField("boolean", "IS_DEMO", demoEnabled.get().toString()); buildConfigField("boolean", "ENABLE_CHEATS", cheatsEnabled.get().toString()); testInstrumentationRunner = "com.capeops.DebugGestureInstrumentation" }
 buildFeatures { compose = true; buildConfig = true }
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

val generatedArt = layout.buildDirectory.dir("generated/art")
val packArt by tasks.registering(Exec::class) {
 inputs.dir(rootProject.file("art/source"))
 inputs.file(rootProject.file("tools/art_pack.py"))
 outputs.dir(generatedArt)
 commandLine("python3",rootProject.file("tools/art_pack.py").absolutePath,"--output",generatedArt.get().asFile.absolutePath)
}
android.sourceSets.getByName("main").apply {
 assets.srcDir(generatedArt.map { it.dir("assets") })
 res.srcDir(generatedArt.map { it.dir("res") })
}
tasks.named("preBuild").configure { dependsOn(packArt) }
