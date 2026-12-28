package net.valhelsia.gradle

import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.MavenArtifactRepository

internal fun MavenArtifactRepository.githubPackagesCredentials(project: Project) {
    credentials {
        username = project.providers.gradleProperty("gpr.user")
            .orElse(project.providers.environmentVariable("GITHUB_ACTOR"))
            .orNull
        password = project.providers.gradleProperty("gpr.key")
            .orElse(project.providers.environmentVariable("GITHUB_TOKEN"))
            .orNull
    }
}

internal fun RepositoryHandler.addValhelsiaRepositories(project: Project) {
    mavenLocal()
    mavenCentral()
    addValhelsiaGitHubPackage(project, name = "ValhelsiaGitHubPackages", repo = "ValhelsiaTeam/Valhelsia-Core")
    maven {
        name = "CurseMaven"
        url = project.uri("https://www.cursemaven.com")
        content {
            includeGroup("curse.maven")
        }
    }
}

internal fun RepositoryHandler.addValhelsiaGitHubPackage(
    project: Project,
    name: String,
    repo: String,
) {
    maven {
        this.name = name
        url = project.uri("https://maven.pkg.github.com/$repo")
        githubPackagesCredentials(project)
        content {
            includeGroup("net.valhelsia")
        }
    }
}

internal fun RepositoryHandler.addJeiRepositories(project: Project) {
    maven {
        name = "JaredsMaven"
        url = project.uri("https://maven.blamejared.com/")
    }
    maven {
        name = "ModMaven"
        url = project.uri("https://modmaven.dev")
    }
}
