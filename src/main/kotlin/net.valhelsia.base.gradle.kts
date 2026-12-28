import net.valhelsia.gradle.ValhelsiaExtension
import net.valhelsia.gradle.addValhelsiaRepositories
import net.valhelsia.gradle.githubPackagesCredentials
import net.valhelsia.gradle.modProperties

plugins {
    `java-library`
    `maven-publish`
    idea
}

val valhelsia = extensions.create<ValhelsiaExtension>("valhelsia", project)
val props = modProperties

group = props.groupId
version = props.fullVersion

base {
    archivesName.set("${props.id}-${project.name}")
}

java {
    toolchain.languageVersion.set(valhelsia.javaVersion.map(JavaLanguageVersion::of))
    withSourcesJar()
}

repositories {
    addValhelsiaRepositories(project)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(valhelsia.javaVersion)
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

afterEvaluate {
    if (!valhelsia.publishToMaven.get()) return@afterEvaluate

    publishing {
        publications {
            register<MavenPublication>("mavenJava") {
                artifactId = "${props.id}-${project.name}"
                from(components["java"])
            }
        }
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/${valhelsia.githubRepo.get()}")
                githubPackagesCredentials(project)
            }
        }
    }
}
