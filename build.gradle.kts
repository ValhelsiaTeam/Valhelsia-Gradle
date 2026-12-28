plugins {
    `kotlin-dsl`
    `maven-publish`
}

val moddevVersion = "2.0.150"
val fabricLoomVersion = "1.19-SNAPSHOT"
val kotlinVersion = "2.3.0"
val modPublishVersion = "2.2.1"

group = "net.valhelsia"
version = providers.gradleProperty("plugin_version").getOrElse("1.0.0")

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    gradlePluginPortal()
    maven("https://maven.neoforged.net/releases")
    maven("https://maven.fabricmc.net/")
    mavenCentral()
}

dependencies {
    implementation(pluginMarker("net.neoforged.moddev", moddevVersion))
    implementation(pluginMarker("net.fabricmc.fabric-loom", fabricLoomVersion))
    implementation(pluginMarker("org.jetbrains.kotlin.jvm", kotlinVersion))
    implementation(pluginMarker("me.modmuss50.mod-publish-plugin", modPublishVersion))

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

fun pluginMarker(id: String, version: String): String = "$id:$id.gradle.plugin:$version"
