plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.android.gradle.plugin)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.compose.gradle.plugin)
    implementation(libs.serialization.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.hilt.gradle.plugin)
    implementation(libs.ksp.gradle.plugin)
}

gradlePlugin {
    mapOf(
        "kotlin.quality" to "KotlinQualityConventionPlugin",
        "jvm.library" to "JvmLibraryConventionPlugin",
        "android.application" to "AndroidApplicationConventionPlugin",
        "android.library" to "AndroidLibraryConventionPlugin",
        "serialization" to "SerializationConventionPlugin",
        "hilt" to "HiltConventionPlugin",
    ).forEach { (name, implementation) ->
        plugins.register(name) {
            id = "a11y.$name"
            implementationClass = implementation
        }
    }
}
