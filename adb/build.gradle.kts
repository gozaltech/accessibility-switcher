plugins {
    id("a11y.jvm.library")
}

dependencies {
    implementation(libs.spake2)
    implementation(libs.bouncycastle.pkix)
    implementation(libs.bouncycastle.tls)
}
