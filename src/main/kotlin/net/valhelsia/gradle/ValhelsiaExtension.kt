package net.valhelsia.gradle

import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Nested
import javax.inject.Inject

/**
 * Configuration for CurseForge and Modrinth publishing via `me.modmuss50.mod-publish-plugin`.
 *
 * Defaults are populated from `gradle.properties` (`curseforge_project_id`, `modrinth_project_id`,
 * `release_type`, `changelog`, `dryRun`) and can be overridden in `fabric/build.gradle` or
 * `neoforge/build.gradle`.
 */
abstract class ModPublishingExtension {
    abstract val enabled: Property<Boolean>
    abstract val curseforgeProjectId: Property<String>
    abstract val modrinthProjectId: Property<String>
    abstract val releaseType: Property<String>
    abstract val changelog: Property<String>
    abstract val changelogFile: RegularFileProperty
    abstract val dryRun: Property<Boolean>
    abstract val autoRequireValhelsiaCore: Property<Boolean>
    abstract val autoRequireFabricApi: Property<Boolean>
    abstract val additionalMinecraftVersions: ListProperty<String>
    abstract val curseforgeRequired: ListProperty<String>
    abstract val curseforgeOptional: ListProperty<String>
    abstract val curseforgeIncompatible: ListProperty<String>
    abstract val modrinthRequired: ListProperty<String>
    abstract val modrinthOptional: ListProperty<String>
    abstract val modrinthIncompatible: ListProperty<String>

    @JvmOverloads
    fun requires(curseforgeSlug: String, modrinthSlug: String = curseforgeSlug) {
        curseforgeRequired.add(curseforgeSlug)
        modrinthRequired.add(modrinthSlug)
    }

    @JvmOverloads
    fun optional(curseforgeSlug: String, modrinthSlug: String = curseforgeSlug) {
        curseforgeOptional.add(curseforgeSlug)
        modrinthOptional.add(modrinthSlug)
    }

    @JvmOverloads
    fun incompatible(curseforgeSlug: String, modrinthSlug: String = curseforgeSlug) {
        curseforgeIncompatible.add(curseforgeSlug)
        modrinthIncompatible.add(modrinthSlug)
    }
}

/**
 * Shared `valhelsia { ... }` DSL extension registered on every module applying a Valhelsia plugin.
 */
abstract class ValhelsiaExtension @Inject constructor(project: Project) {
    abstract val javaVersion: Property<Int>
    abstract val publishToMaven: Property<Boolean>
    abstract val githubRepo: Property<String>
    abstract val extraResourceProperties: MapProperty<String, Any>

    @get:Nested
    abstract val modPublishing: ModPublishingExtension

    init {
        javaVersion.convention(project.trimmedProperty("java_version").map(String::toInt).orElse(25))
        publishToMaven.convention(true)
        githubRepo.convention(
            project.trimmedProperty("github_repo").orElse("ValhelsiaTeam/${project.rootProject.name}")
        )
        extraResourceProperties.convention(emptyMap())

        with(modPublishing) {
            enabled.convention(true)
            curseforgeProjectId.convention(project.trimmedProperty("curseforge_project_id"))
            modrinthProjectId.convention(project.trimmedProperty("modrinth_project_id"))
            releaseType.convention(project.trimmedProperty("release_type").map(String::uppercase).orElse("STABLE"))
            changelog.convention(project.providers.gradleProperty("changelog").orElse(""))
            dryRun.convention(project.trimmedProperty("dryRun").map(String::toBoolean).orElse(false))
            autoRequireValhelsiaCore.convention(true)
            autoRequireFabricApi.convention(true)
            additionalMinecraftVersions.convention(emptyList())
            curseforgeRequired.convention(emptyList())
            curseforgeOptional.convention(emptyList())
            curseforgeIncompatible.convention(emptyList())
            modrinthRequired.convention(emptyList())
            modrinthOptional.convention(emptyList())
            modrinthIncompatible.convention(emptyList())
        }
    }

    fun modPublishing(action: Action<in ModPublishingExtension>) {
        action.execute(modPublishing)
    }
}
