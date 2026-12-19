plugins {
    id("a11y.android.library")
    id("a11y.hilt")
    id("a11y.serialization")
}

android {
    namespace = "org.gozaltech.a11yswitcher.core"
    testFixtures.enable = true
}

dependencies {
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.datastore)
    implementation(libs.timber)
}
