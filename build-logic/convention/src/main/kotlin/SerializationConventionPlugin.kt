import org.gradle.api.Plugin
import org.gradle.api.Project

class SerializationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            applyPlugins("org.jetbrains.kotlin.plugin.serialization")
            addDependencies("implementation", "kotlinx-serialization-json")
        }
}
