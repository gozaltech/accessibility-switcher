import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

class KotlinQualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            applyPlugins("dev.detekt")
            extensions.configure<DetektExtension> {
                buildUponDefaultConfig.set(true)
                config.setFrom(rootProject.file("config/detekt/detekt.yml"))
                parallel.set(true)
            }
            tasks.withType<KotlinCompilationTask<*>>().configureEach {
                compilerOptions {
                    allWarningsAsErrors.set(true)
                    progressiveMode.set(true)
                }
            }
        }
}
