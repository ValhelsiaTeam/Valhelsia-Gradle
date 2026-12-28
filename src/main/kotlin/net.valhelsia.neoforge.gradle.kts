import net.valhelsia.gradle.ModLoader
import net.valhelsia.gradle.SharedDependencies
import net.valhelsia.gradle.ValhelsiaExtension
import net.valhelsia.gradle.configureLoaderProject
import net.valhelsia.gradle.modProperties
import org.slf4j.event.Level

plugins {
    id("net.valhelsia.base")
    id("net.neoforged.moddev")
    id("me.modmuss50.mod-publish-plugin")
}

val valhelsia = extensions.getByType<ValhelsiaExtension>()
val props = modProperties

neoForge {
    version = props.neoVersion

    props.commonAccessTransformer()?.let { atFile ->
        accessTransformers.from(atFile)
    }

    runs {
        register("client") {
            client()
            systemProperty("neoforge.enabledGameTestNamespaces", props.id)
        }

        register("server") {
            server()
            programArgument("--nogui")
            systemProperty("neoforge.enabledGameTestNamespaces", props.id)
        }

        register("gameTestServer") {
            type = "gameTestServer"
            systemProperty("neoforge.enabledGameTestNamespaces", props.id)
        }

        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = Level.DEBUG
        }
    }

    mods {
        register(props.id) {
            sourceSet(sourceSets.getByName("main"))
        }
    }
}

sourceSets.named("main") {
    resources.srcDir("src/generated/resources")
}

dependencies {
    testImplementation(SharedDependencies.JUNIT_JUPITER)
    testRuntimeOnly(SharedDependencies.JUNIT_PLATFORM_LAUNCHER)
    testImplementation("net.neoforged:testframework:${props.neoVersion}")
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

configureLoaderProject(
    loader = ModLoader.NEOFORGE,
    valhelsia = valhelsia,
    metadataFile = "META-INF/neoforge.mods.toml",
) {
    buildMap {
        put("minecraft_version_range", props.minecraftVersionRange)
        put("neo_version", props.neoVersion)
        put("neo_version_range", props.neoVersionRange)
        put("loader_version_range", props.loaderVersionRange)
        props.valhelsiaCoreVersionRange?.let { put("valhelsia_core_version_range", it) }
    }
}
