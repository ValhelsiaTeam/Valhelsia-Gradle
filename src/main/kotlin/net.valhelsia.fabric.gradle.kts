import net.valhelsia.gradle.ModLoader
import net.valhelsia.gradle.SharedDependencies
import net.valhelsia.gradle.ValhelsiaExtension
import net.valhelsia.gradle.configureLoaderProject
import net.valhelsia.gradle.modProperties

plugins {
    id("net.valhelsia.base")
    id("net.fabricmc.fabric-loom")
    id("me.modmuss50.mod-publish-plugin")
}

val valhelsia = extensions.getByType<ValhelsiaExtension>()
val props = modProperties

loom {
    val accessWidener = file("src/main/resources/${props.id}.accesswidener")
    if (accessWidener.exists()) {
        accessWidenerPath.set(accessWidener)
    }

    mods {
        register(props.id) {
            sourceSet(sourceSets.getByName("main"))
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${props.minecraftVersion}")
    implementation("net.fabricmc:fabric-loader:${props.fabricLoaderVersion}")
    implementation("net.fabricmc.fabric-api:fabric-api:${props.fabricApiVersion}")
    compileOnly(SharedDependencies.ERROR_PRONE_ANNOTATIONS)
}

configureLoaderProject(
    loader = ModLoader.FABRIC,
    valhelsia = valhelsia,
    metadataFile = "fabric.mod.json",
    excludedCommonResources = listOf(
        "META-INF/accesstransformer.cfg",
        "data/${props.id}/neoforge/**",
    ),
) {
    buildMap {
        put("version", props.version)
        put("fabric_loader_version", props.fabricLoaderVersion)
        put("fabric_api_version", props.fabricApiVersion)
        props.valhelsiaCoreModVersion?.let { put("valhelsia_core_version", it) }
    }
}
