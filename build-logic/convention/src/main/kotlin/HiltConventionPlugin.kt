import org.gradle.api.Plugin
import org.gradle.api.Project

class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            applyPlugins("com.google.dagger.hilt.android", "com.google.devtools.ksp")
            addDependencies("implementation", "hilt-android")
            addDependencies("ksp", "hilt-compiler", "kotlin-metadata-jvm")
            addDependencies("testImplementation", "hilt-android-testing")
            addDependencies("kspTest", "hilt-compiler", "kotlin-metadata-jvm")
        }
}
