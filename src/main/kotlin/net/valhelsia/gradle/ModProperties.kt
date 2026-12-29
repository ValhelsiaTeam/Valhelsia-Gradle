package net.valhelsia.gradle

import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.io.File

internal object SharedDependencies {
    const val ERROR_PRONE_ANNOTATIONS = "com.google.errorprone:error_prone_annotations:2.11.0"
    const val MIXIN = "org.spongepowered:mixin:0.8.5"
    const val MIXIN_EXTRAS_COMMON = "io.github.llamalad7:mixinextras-common:0.3.5"
    const val JUNIT_JUPITER = "org.junit.jupiter:junit-jupiter:5.7.1"
    const val JUNIT_PLATFORM_LAUNCHER = "org.junit.platform:junit-platform-launcher"
}

internal fun Project.trimmedProperty(name: String): Provider<String> =
    providers.gradleProperty(name)
        .map(String::trim)
        .filter(String::isNotEmpty)

val Project.modProperties: ModProperties
    get() = ModProperties(this)

/**
 * Typed accessors for standard Valhelsia `gradle.properties` values.
 */
class ModProperties(private val project: Project) {
    val id: String get() = required("mod_id")
    val name: String get() = required("mod_name")
    val version: String get() = required("mod_version")
    val groupId: String get() = required("mod_group_id")
    val license: String get() = required("mod_license")
    val authors: String get() = orEmpty("mod_authors")
    val description: String get() = orEmpty("mod_description")

    val minecraftVersion: String get() = required("minecraft_version")
    val minecraftVersionRange: String get() = required("minecraft_version_range")

    val fabricLoaderVersion: String get() = required("fabric_loader_version")
    val fabricApiVersion: String get() = required("fabric_api_version")

    val neoVersion: String get() = required("neo_version")
    val neoVersionRange: String get() = required("neo_version_range")
    val neoFormVersion: String get() = required("neo_form_version")
    val loaderVersionRange: String get() = required("loader_version_range")

    val valhelsiaCoreVersion: String? get() = optional("valhelsia_core_version")
    val valhelsiaCoreModVersion: String? get() = valhelsiaCoreVersion?.substringAfter('-')
    val valhelsiaCoreVersionRange: String?
        get() = optional("valhelsia_core_version_range") ?: valhelsiaCoreModVersion?.let { "[$it,)" }

    val jeiVersion: String? get() = optional("jei_version")
    val dataforgeVersion: String? get() = optional("dataforge_version")

    val fullVersion: String get() = "$minecraftVersion-$version"

    fun baseResourceProperties(): Map<String, Any> = mapOf(
        "mod_id" to id,
        "mod_name" to name,
        "mod_license" to license,
        "mod_version" to version,
        "mod_authors" to authors,
        "mod_description" to description,
        "minecraft_version" to minecraftVersion,
    )

    fun commonAccessTransformer(): File? =
        project.findProject(":common")
            ?.file("src/main/resources/META-INF/accesstransformer.cfg")
            ?.takeIf(File::exists)

    private fun required(name: String): String =
        optional(name) ?: error("Missing required Gradle property '$name' in ${project.rootProject.name}")

    private fun optional(name: String): String? =
        project.trimmedProperty(name).orNull

    private fun orEmpty(name: String): String =
        project.providers.gradleProperty(name).orElse("").get()
}
