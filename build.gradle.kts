plugins {
    `kotlin-dsl`
    `maven-publish`
}

group = "net.valhelsia"
version = providers.gradleProperty("plugin_version").getOrElse("1.0.0")

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    gradlePluginPortal()
    maven {
        name = "Fabric"
        url = uri("https://maven.fabricmc.net")
    }
    maven {
        name = "NeoForged"
        url = uri("https://maven.neoforged.net/releases")
    }
    mavenCentral()
}

dependencies {
    implementation(libs.moddev.plugin)
    implementation(libs.fabric.loom.plugin)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.mod.publish.plugin)

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/ValhelsiaTeam/Valhelsia-Gradle")
            credentials {
                username = providers.gradleProperty("gpr.user")
                    .orElse(providers.environmentVariable("GITHUB_ACTOR"))
                    .orNull
                password = providers.gradleProperty("gpr.key")
                    .orElse(providers.environmentVariable("GITHUB_TOKEN"))
                    .orNull
            }
        }
    }
}
