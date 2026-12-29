package net.valhelsia.gradle

import org.gradle.api.Project
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.project
import org.gradle.language.jvm.tasks.ProcessResources

internal enum class ModLoader(val id: String, val displayName: String) {
    FABRIC("fabric", "Fabric"),
    NEOFORGE("neoforge", "NeoForge"),
}

/**
 * Shared setup for loader subprojects (`fabric` and `neoforge`):
 * - Consumes `:common`'s Java sources and resources into `compileJava`, `processResources`, and `sourcesJar` (when `:common` exists)
 * - Wires optional `valhelsia_core` and JEI dependencies
 * - Expands mod metadata files (`fabric.mod.json` / `META-INF/neoforge.mods.toml`)
 * - Configures CurseForge and Modrinth publishing
 */
internal fun Project.configureLoaderProject(
    loader: ModLoader,
    valhelsia: ValhelsiaExtension,
    metadataFile: String,
    excludedCommonResources: List<String> = emptyList(),
    loaderResourceProperties: () -> Map<String, Any>,
) {
    val props = modProperties
    val hasCommon = findProject(":common") != null
    val allExcludes = excludedCommonResources + ".cache/**"

    if (props.jeiVersion != null) {
        repositories.addJeiRepositories(this)
    }

    if (hasCommon) {
        val commonJava = configurations.create("commonJava") {
            isCanBeResolved = true
            isCanBeConsumed = false
        }
        val commonResources = configurations.create("commonResources") {
            isCanBeResolved = true
            isCanBeConsumed = false
        }

        dependencies {
            add("compileOnly", project(":common"))
            add("commonJava", project(path = ":common", configuration = "commonJava"))
            add("commonResources", project(path = ":common", configuration = "commonResources"))
        }

        tasks.named<JavaCompile>("compileJava") {
            dependsOn(commonJava)
            source(commonJava)
        }

        tasks.named<ProcessResources>("processResources") {
            dependsOn(commonResources)
            from(commonResources) {
                exclude(allExcludes)
            }
        }

        tasks.named<Jar>("sourcesJar") {
            dependsOn(commonJava)
            from(commonJava)
            dependsOn(commonResources)
            from(commonResources) {
                exclude(allExcludes)
            }
        }
    }

    dependencies {
        props.valhelsiaCoreVersion?.let { coreVersion ->
            add("implementation", "net.valhelsia:valhelsia_core-${loader.id}:$coreVersion")
        }

        props.jeiVersion?.let { jeiVersion ->
            add("compileOnly", "mezz.jei:jei-${props.minecraftVersion}-common-api:$jeiVersion")
            add("runtimeOnly", "mezz.jei:jei-${props.minecraftVersion}-${loader.id}:$jeiVersion")
        }
    }

    tasks.named<ProcessResources>("processResources") {
        exclude(".cache/**")
    }

    tasks.named<Jar>("sourcesJar") {
        exclude(".cache/**")
    }

    afterEvaluate {
        val replaceProperties = buildMap {
            putAll(props.baseResourceProperties())
            putAll(loaderResourceProperties())
            putAll(valhelsia.extraResourceProperties.get())
        }

        tasks.named<ProcessResources>("processResources") {
            inputs.properties(replaceProperties)
            filesMatching(metadataFile) {
                expand(replaceProperties)
            }
        }
    }

    configureModPublishing(loader, valhelsia)
}
