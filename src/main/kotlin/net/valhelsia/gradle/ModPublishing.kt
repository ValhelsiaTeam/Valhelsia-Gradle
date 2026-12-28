package net.valhelsia.gradle

import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.ReleaseType
import org.gradle.api.Project
import org.gradle.api.tasks.bundling.Jar
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.named

internal fun Project.configureModPublishing(
    loader: ModLoader,
    valhelsia: ValhelsiaExtension,
) {
    afterEvaluate {
        val config = valhelsia.modPublishing
        if (!config.enabled.get()) return@afterEvaluate

        val curseforgeId = config.curseforgeProjectId.orNull?.takeIf(String::isNotBlank)
        val modrinthId = config.modrinthProjectId.orNull?.takeIf(String::isNotBlank)
        if (curseforgeId == null && modrinthId == null) return@afterEvaluate

        val props = modProperties
        val autoRequiredDeps = buildList {
            if (config.autoRequireValhelsiaCore.get() && props.valhelsiaCoreVersion != null && props.id != "valhelsia_core") {
                add("valhelsia-core")
            }
            if (loader == ModLoader.FABRIC && config.autoRequireFabricApi.get()) {
                add("fabric-api")
            }
        }

        val mcVersions = listOf(props.minecraftVersion) + config.additionalMinecraftVersions.get()
        val releaseType = when (config.releaseType.get().uppercase()) {
            "ALPHA" -> ReleaseType.ALPHA
            "BETA" -> ReleaseType.BETA
            else -> ReleaseType.STABLE
        }
        val changelogProvider = if (config.changelogFile.isPresent) {
            config.changelogFile.map { it.asFile.readText() }
        } else {
            config.changelog
        }

        extensions.configure<ModPublishExtension> {
            file.convention(tasks.named<Jar>("jar").flatMap { it.archiveFile })
            changelog.convention(changelogProvider)
            type.convention(releaseType)
            displayName.convention("[${loader.displayName}] ${props.name} - ${props.version}")
            modLoaders.add(loader.id)
            dryRun.convention(config.dryRun)

            if (curseforgeId != null) {
                curseforge {
                    projectId.set(curseforgeId)
                    accessToken.set(tokenProvider("curseforge.token", "CURSEFORGE_TOKEN"))
                    minecraftVersions.addAll(mcVersions)
                    client.set(true)
                    server.set(true)
                    (autoRequiredDeps + config.curseforgeRequired.get()).forEach { requires(it) }
                    config.curseforgeOptional.get().forEach { optional(it) }
                    config.curseforgeIncompatible.get().forEach { incompatible(it) }
                }
            }

            if (modrinthId != null) {
                modrinth {
                    projectId.set(modrinthId)
                    accessToken.set(tokenProvider("modrinth.token", "MODRINTH_TOKEN"))
                    minecraftVersions.addAll(mcVersions)
                    (autoRequiredDeps + config.modrinthRequired.get()).forEach { requires(it) }
                    config.modrinthOptional.get().forEach { optional(it) }
                    config.modrinthIncompatible.get().forEach { incompatible(it) }
                }
            }
        }
    }
}

private fun Project.tokenProvider(gradleProperty: String, envVar: String) =
    providers.gradleProperty(gradleProperty)
        .orElse(providers.environmentVariable(envVar))
