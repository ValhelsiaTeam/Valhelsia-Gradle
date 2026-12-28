import net.valhelsia.gradle.SharedDependencies
import net.valhelsia.gradle.modProperties

plugins {
    id("net.valhelsia.base")
    id("net.neoforged.moddev")
}

val props = modProperties

neoForge {
    neoFormVersion = props.neoFormVersion

    val atFile = file("src/main/resources/META-INF/accesstransformer.cfg")
    if (atFile.exists()) {
        accessTransformers {
            publish(atFile)
        }
    }
}

dependencies {
    compileOnly(SharedDependencies.ERROR_PRONE_ANNOTATIONS)
    compileOnly(SharedDependencies.MIXIN)
    compileOnly(SharedDependencies.MIXIN_EXTRAS_COMMON)
    annotationProcessor(SharedDependencies.MIXIN_EXTRAS_COMMON)

    props.valhelsiaCoreVersion?.let { coreVersion ->
        val coreDep = "net.valhelsia:valhelsia_core-common:$coreVersion"
        implementation(coreDep)
        "accessTransformers"(coreDep)
    }
}

sourceSets.named("main") {
    resources.srcDir("src/generated/resources")
}

// Expose :common's raw Java sources and resources so :fabric and :neoforge can compile them directly.
configurations {
    create("commonJava") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
    create("commonResources") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
}

val mainSourceSet = sourceSets.getByName("main")

artifacts {
    add("commonJava", mainSourceSet.java.sourceDirectories.singleFile)
    mainSourceSet.resources.sourceDirectories.forEach { dir ->
        add("commonResources", dir)
    }
}

tasks.named<ProcessResources>("processResources") {
    exclude(".cache/**")
}

tasks.named<Jar>("sourcesJar") {
    exclude(".cache/**")
}
