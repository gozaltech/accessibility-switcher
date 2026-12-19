import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

private const val COMPILE_SDK = 37
private const val COMPILE_SDK_MINOR = 2
private const val MIN_SDK = 30
internal const val TARGET_SDK = 37

internal fun Project.configureAndroid(android: CommonExtension) {
    applyPlugins("a11y.kotlin.quality")
    android.apply {
        compileSdk {
            version = release(COMPILE_SDK) { minorApiLevel = COMPILE_SDK_MINOR }
        }
        defaultConfig.minSdk = MIN_SDK
        compileOptions.sourceCompatibility = JAVA_VERSION
        compileOptions.targetCompatibility = JAVA_VERSION
        lint.warningsAsErrors = true
        lint.lintConfig = rootProject.file("config/lint.xml")
        testOptions.unitTests.isIncludeAndroidResources = true
    }
    addDependencies("testImplementation", "junit", "robolectric")
}
