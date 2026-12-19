import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_17

internal val Project.libs: VersionCatalog get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun Project.library(alias: String): Provider<MinimalExternalModuleDependency> = libs.findLibrary(alias).get()

internal fun Project.applyPlugins(vararg ids: String) = ids.forEach(pluginManager::apply)

internal fun Project.addDependencies(
    configuration: String,
    vararg aliases: String,
) = aliases.forEach { dependencies.add(configuration, library(it)) }
