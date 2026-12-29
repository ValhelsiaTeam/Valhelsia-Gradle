import net.valhelsia.gradle.ValhelsiaExtension
import net.valhelsia.gradle.addValhelsiaGitHubPackage
import net.valhelsia.gradle.modProperties
import org.slf4j.event.Level

plugins {
    id("net.valhelsia.base")
    id("org.jetbrains.kotlin.jvm")
    id("net.neoforged.moddev")
}

val valhelsia = extensions.getByType<ValhelsiaExtension>()
valhelsia.publishToMaven.convention(false)

val props = modProperties
val commonProject = findProject(":common")
val neoforgeProject = project(":neoforge")

if (commonProject != null) {
    evaluationDependsOn(commonProject.path)
}
evaluationDependsOn(neoforgeProject.path)

repositories {
    addValhelsiaGitHubPackage(project, name = "DataForge", repo = "ValhelsiaTeam/DataForge")
}

kotlin {
    jvmToolchain {
        languageVersion.set(valhelsia.javaVersion.map(JavaLanguageVersion::of))
    }
}

neoForge {
    version = props.neoVersion

    props.commonAccessTransformer()?.let { atFile ->
        accessTransformers.from(atFile)
    }

    mods {
        register(props.id) {
            sourceSet(sourceSets.getByName("main"))
            if (commonProject != null) {
                sourceSet(commonProject.extensions.getByType<SourceSetContainer>().getByName("main"))
            }
            sourceSet(neoforgeProject.extensions.getByType<SourceSetContainer>().getByName("main"))
        }
    }

    runs {
        register("data") {
            clientData()

            val outputProject = commonProject ?: neoforgeProject
            val args = buildList {
                addAll(listOf("--mod", props.id, "--all"))
                addAll(listOf("--output", outputProject.file("src/generated/resources/").absolutePath))
                if (commonProject != null) {
                    addAll(listOf("--existing", commonProject.file("src/main/resources/").absolutePath))
                }
                addAll(listOf("--existing", neoforgeProject.file("src/main/resources/").absolutePath))
            }
            programArguments.addAll(args)
        }

        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = Level.DEBUG
        }
    }
}

dependencies {
    if (commonProject != null) {
        compileOnly(commonProject)
    }
    compileOnly(neoforgeProject)

    props.valhelsiaCoreVersion?.let { coreVersion ->
        implementation("net.valhelsia:valhelsia_core-neoforge:$coreVersion")
    }

    props.dataforgeVersion?.let { dataforgeVersion ->
        val dataforgeDep = "net.valhelsia:dataforge:$dataforgeVersion"
        implementation(dataforgeDep)
        "interfaceInjectionData"(dataforgeDep)
        "accessTransformers"(dataforgeDep)
    }
}
