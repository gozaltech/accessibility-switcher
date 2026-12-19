import com.android.build.api.artifact.SingleArtifact
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Properties

plugins {
    id("a11y.android.application")
    id("a11y.hilt")
    id("a11y.serialization")
}

val keystoreProperties =
    Properties().apply {
        rootProject
            .file("keystore.properties")
            .takeIf { it.exists() }
            ?.inputStream()
            ?.use(::load)
    }

val versionTag =
    providers
        .exec {
            commandLine("git", "describe", "--tags", "--abbrev=0", "--match", "v[0-9]*")
            isIgnoreExitValue = true
        }.standardOutput.asText
        .get()
        .trim()

val appVersion = versionTag.removePrefix("v").ifEmpty { "0.1.0" }

fun versionCodeOf(version: String): Int =
    version
        .split(".")
        .also { require(it.size == 3) { "Version tag must be v<major>.<minor>.<patch>, got $version" } }
        .fold(0) { code, part -> code * 100 + part.toInt().also { require(it in 0..99) } }

fun signingValue(key: String): String? =
    System.getenv("SIGNING_" + key.replace(Regex("([A-Z])"), "_$1").uppercase())
        ?: keystoreProperties.getProperty(key)

android {
    namespace = "org.gozaltech.a11yswitcher"

    defaultConfig {
        applicationId = "org.gozaltech.a11yswitcher"
        versionCode = versionCodeOf(appVersion)
        versionName = appVersion
    }

    androidResources {
        localeFilters += listOf("en", "ru")
        generateLocaleConfig = true
    }

    packaging {
        dex.useLegacyPackaging = true
        jniLibs.useLegacyPackaging = true
        resources.excludes +=
            listOf(
                "DebugProbesKt.bin",
                "kotlin/**",
                "META-INF/*.version",
                "META-INF/**/LICENSE.txt",
                "org/bouncycastle/**/*.properties",
            )
    }

    signingConfigs {
        signingValue("storeFile")?.let { path ->
            create("release") {
                storeFile = rootProject.file(path)
                storePassword = signingValue("storePassword")
                keyAlias = signingValue("keyAlias")
                keyPassword = signingValue("keyPassword")
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        buildConfig = true
        aidl = true
    }
}

@UntrackedTask(because = "Moves the bundle that the Android plugin produced")
abstract class NameBundle : DefaultTask() {
    @get:InputFile
    abstract val bundle: RegularFileProperty

    @get:OutputFile
    abstract val output: RegularFileProperty

    @TaskAction
    fun move() {
        Files.move(bundle.get().asFile.toPath(), output.get().asFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }
}

androidComponents {
    onVariants { variant ->
        val name = "accessibility-switcher-$appVersion"
        val suffix = if (variant.buildType == "release") "" else "-${variant.name}"
        val taskSuffix = variant.name.replaceFirstChar(Char::uppercase)
        val bundleFile = variant.artifacts.get(SingleArtifact.BUNDLE)
        variant.outputs.forEach { it.outputFileName.set("$name$suffix.apk") }
        val nameBundle =
            tasks.register<NameBundle>("name${taskSuffix}Bundle") {
                bundle.set(bundleFile)
                output.set(layout.buildDirectory.file("outputs/bundle/${variant.name}/$name$suffix.aab"))
            }
        tasks.matching { it.name == "sign${taskSuffix}Bundle" }.configureEach {
            outputs.upToDateWhen { bundleFile.get().asFile.exists() }
        }
        tasks.matching { it.name == "bundle$taskSuffix" }.configureEach { finalizedBy(nameBundle) }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.coroutines.android)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(projects.core)
    implementation(projects.adb)
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)
    implementation(libs.timber)
    implementation(libs.androidx.hilt.viewmodel.compose)
    testImplementation(testFixtures(projects.core))
}
