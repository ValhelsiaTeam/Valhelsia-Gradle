plugins {
    idea
}

tasks.register("publishAll") {
    group = "publishing"
    description = "Publishes common, fabric, and neoforge artifacts to GitHub Packages."
    listOf("common", "fabric", "neoforge")
        .filter { childProjects.containsKey(it) }
        .forEach { dependsOn(":$it:publish") }
}

tasks.register("publishModsAll") {
    group = "publishing"
    description = "Publishes fabric and neoforge mod files to CurseForge and Modrinth."
    listOf("fabric", "neoforge")
        .filter { childProjects.containsKey(it) }
        .forEach { dependsOn(":$it:publishMods") }
}
