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
val commonProject = project(":common")
val neoforgeProject = project(":neoforge")

evaluationDependsOn(commonProject.path)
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
            sourceSet(commonProject.extensions.getByType<SourceSetContainer>().getByName("main"))
            sourceSet(neoforgeProject.extensions.getByType<SourceSetContainer>().getByName("main"))
        }
    }

    runs {
        register("data") {
            clientData()

            programArguments.addAll(
                "--mod", props.id,
                "--all",
                "--output", commonProject.file("src/generated/resources/").absolutePath,
                "--existing", commonProject.file("src/main/resources/").absolutePath,
                "--existing", neoforgeProject.file("src/main/resources/").absolutePath,
            )
        }

        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = Level.DEBUG
        }
    }
}

dependencies {
    compileOnly(commonProject)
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
