import java.util.zip.*
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "br.com.cubesoftware.cubelist"
    compileSdk = 35
    buildToolsVersion = "35.0.0"
    defaultConfig {
        applicationId = "br.com.cubesoftware.cubelist.alpha3"
        minSdk = 26
        targetSdk = 35
        versionCode = 11
        if (project.hasProperty("arm64Only")) ndk { abiFilters.add("arm64-v8a") }
        versionName = "0.1 beta 1"
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources.excludes += setOf("META-INF/AL2.0","META-INF/LGPL2.1") }
}
val iconsAar by configurations.creating { isTransitive = false }
val tinyIcons = layout.buildDirectory.file("generated/cubelist/outlined.jar")
val selectIcons = tasks.register("selectIcons") {
    inputs.files(iconsAar)
    inputs.files(fileTree("src/main/java") { include("**/*.kt") })
    outputs.file(tinyIcons)
    doLast {
        val wanted = fileTree("src/main/java") { include("**/*.kt") }.files.flatMap {
            Regex("""Icons\.Outlined\.([A-Za-z0-9]+)""").findAll(it.readText()).map { m ->
                "androidx/compose/material/icons/outlined/${m.groupValues[1]}Kt.class"
            }
        }.toSet()
        val dest = tinyIcons.get().asFile
        dest.parentFile.mkdirs()
        ZipFile(iconsAar.singleFile).use { aar ->
            ZipInputStream(aar.getInputStream(aar.getEntry("classes.jar"))).use { src ->
                ZipOutputStream(dest.outputStream().buffered()).use { output ->
                    while (true) {
                        val entry = src.nextEntry ?: break
                        if (entry.name in wanted || entry.name.endsWith(".kotlin_module")) {
                            output.putNextEntry(ZipEntry(entry.name))
                            src.copyTo(output)
                            output.closeEntry()
                        }
                    }
                }
            }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    iconsAar("androidx.compose.material:material-icons-extended-android:1.7.6@aar")
    implementation(files(tinyIcons).builtBy(selectIcons))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("com.google.mlkit:translate:17.0.3")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("org.jsoup:jsoup:1.18.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
