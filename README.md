# Valhelsia-Gradle

Shared Gradle convention plugins for Valhelsia multiloader (Fabric + NeoForge) and single-loader Minecraft mods.

> **Starting a new mod?** Use the **[Valhelsia Mod Template](https://github.com/ValhelsiaTeam/Valhelsia-Mod-Template)** — it comes pre-configured with `Valhelsia-Gradle`, the standard module layout (`common`, `fabric`, `neoforge`, `datagen`), and starter metadata files.

---

## Bundled Tooling

`Valhelsia-Gradle` manages upstream Gradle plugin versions in one place (see [`gradle/libs.versions.toml`](gradle/libs.versions.toml)), so individual mod repositories don't need to declare or keep them in sync:

- **NeoForge ModDev** (`net.neoforged.moddev`)
- **Fabric Loom** (`net.fabricmc.fabric-loom`)
- **Kotlin JVM** (`org.jetbrains.kotlin.jvm`)
- **Mod Publish Plugin** (`me.modmuss50.mod-publish-plugin`)

---

## Available Plugins

| Plugin ID | Applied To | What It Configures |
| :--- | :--- | :--- |
| `net.valhelsia.root` | Root project | `idea` plugin, aggregate `publishAll` (GitHub Packages) and `publishModsAll` (CurseForge + Modrinth) tasks based on present subprojects. |
| `net.valhelsia.base` | Internal / custom modules | `java-library`, `maven-publish`, `idea`, Java 25 toolchain & UTF-8 release, sources JAR, Valhelsia/CurseMaven repos, GitHub Packages Maven publishing, and the `valhelsia { }` extension. Applied automatically by `common`, `fabric`, `neoforge`, and `datagen`. |
| `net.valhelsia.common` | `:common` | NeoForm (`neo_form_version`), auto-published `src/main/resources/META-INF/accesstransformer.cfg` (if present), Mixin / MixinExtras / ErrorProne deps, optional `valhelsia_core-common` (+ AT) & JEI common API, outgoing `commonJava`/`commonResources` configs, `src/generated/resources`, `.cache/**` exclusions. |
| `net.valhelsia.fabric` | `:fabric` | Fabric Loom, auto-detected `src/main/resources/${mod_id}.accesswidener`, `:common` wiring (when `:common` exists), `fabric.mod.json` property expansion, excludes `META-INF/accesstransformer.cfg`, `data/${mod_id}/neoforge/**`, and `.cache/**`, optional `valhelsia_core-fabric` & JEI, CurseForge/Modrinth publishing. |
| `net.valhelsia.neoforge` | `:neoforge` | NeoForge ModDev, auto-detected AT from `:common`, `client`/`server`/`gameTestServer` runs, `:common` wiring (when `:common` exists — works for NeoForge-only mods too), `META-INF/neoforge.mods.toml` expansion, JUnit 5 + NeoForge `testframework`, optional `valhelsia_core-neoforge` & JEI, CurseForge/Modrinth publishing. |
| `net.valhelsia.datagen` | `:datagen` | Kotlin JVM + NeoForge ModDev `clientData` run, DataForge repository & `interfaceInjectionData`/`accessTransformers`, optional `valhelsia_core-neoforge`. Outputs to `:common/src/generated/resources` (or `:neoforge/src/generated/resources` when `:common` is absent). Maven publishing is disabled by default. |

---

## Setup Guide

### 1. Configure Credentials

Because `Valhelsia-Gradle`, `Valhelsia-Core`, and `DataForge` are hosted on GitHub Packages, add your GitHub credentials to your user-level `~/.gradle/gradle.properties`:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_GITHUB_PAT_WITH_READ_PACKAGES
```

*(In CI, the environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN` are picked up automatically as fallbacks.)*

For CurseForge and Modrinth publishing, provide tokens either in `~/.gradle/gradle.properties` or via environment variables:

| Platform | Gradle Property | Environment Variable |
| :--- | :--- | :--- |
| GitHub Packages | `gpr.user` / `gpr.key` | `GITHUB_ACTOR` / `GITHUB_TOKEN` |
| CurseForge | `curseforge.token` | `CURSEFORGE_TOKEN` |
| Modrinth | `modrinth.token` | `MODRINTH_TOKEN` |

### 2. Configure `settings.gradle`

```groovy
pluginManagement {
    repositories {
        maven {
            name = "ValhelsiaGradle"
            url = uri("https://maven.pkg.github.com/ValhelsiaTeam/Valhelsia-Gradle")
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
            content {
                includeGroupAndSubgroups("net.valhelsia")
            }
        }
        maven { url = uri("https://maven.fabricmc.net/") }
        maven { url = uri("https://maven.neoforged.net/releases") }
        gradlePluginPortal()
    }

    def valhelsiaGradleVersion = providers.gradleProperty("valhelsia_gradle_version").get()
    plugins {
        id("net.valhelsia.root") version valhelsiaGradleVersion
        id("net.valhelsia.common") version valhelsiaGradleVersion
        id("net.valhelsia.fabric") version valhelsiaGradleVersion
        id("net.valhelsia.neoforge") version valhelsiaGradleVersion
        id("net.valhelsia.datagen") version valhelsiaGradleVersion
    }
}

rootProject.name = "My-Mod"

include("common")
include("fabric")
include("neoforge")
include("datagen")
```

> **NeoForge-only mods:** Simply omit `include("common")` and `include("fabric")` (and their plugin declarations). Both `net.valhelsia.neoforge` and `net.valhelsia.datagen` automatically detect the absence of `:common`.

### 3. Apply Plugins in Each `build.gradle`

For a standard mod, every `build.gradle` shrinks to a single plugin block:

```groovy
// build.gradle (root)
plugins {
    id("net.valhelsia.root")
}

// common/build.gradle
plugins {
    id("net.valhelsia.common")
}

// fabric/build.gradle
plugins {
    id("net.valhelsia.fabric")
}

// neoforge/build.gradle
plugins {
    id("net.valhelsia.neoforge")
}

// datagen/build.gradle
plugins {
    id("net.valhelsia.datagen")
}
```

You can still add any mod-specific `dependencies { }`, `repositories { }`, `loom { }`, `neoForge { }`, or `publishMods { }` blocks below `plugins { }`.

### 4. Configure `gradle.properties`

#### Required Mod & Environment Properties

| Property | Used By | Description |
| :--- | :--- | :--- |
| `valhelsia_gradle_version` | `settings.gradle` | Version of `Valhelsia-Gradle` to apply (e.g. `1.2.1`). |
| `mod_id` | All | Mod ID (used for archive names, Loom/NeoForge mod definitions, access widener path, and metadata expansion). |
| `mod_name` | `fabric`, `neoforge` | Human-readable mod name (used in metadata and CurseForge/Modrinth display names). |
| `mod_version` | All | Mod version (combined with `minecraft_version` as `${minecraft_version}-${mod_version}`). |
| `mod_group_id` | All | Maven group ID (e.g. `net.valhelsia`). |
| `mod_license` | `fabric`, `neoforge` | License string expanded into mod metadata. |
| `mod_authors` | `fabric`, `neoforge` | Optional authors string (defaults to `""`). |
| `mod_description` | `fabric`, `neoforge` | Optional description string (defaults to `""`). |
| `minecraft_version` | All | Target Minecraft version (e.g. `26.4.1`). |
| `minecraft_version_range` | `neoforge` | Version range for `neoforge.mods.toml` (e.g. `[26.4.1,)`). |

#### Loader Properties

| Property | Used By | Description |
| :--- | :--- | :--- |
| `neo_form_version` | `common` | NeoForm version for compiling Minecraft in `:common`. |
| `neo_version` | `neoforge`, `datagen` | NeoForge version. |
| `neo_version_range` | `neoforge` | NeoForge version range for `neoforge.mods.toml`. |
| `loader_version_range` | `neoforge` | FML loader version range for `neoforge.mods.toml`. |
| `fabric_loader_version` | `fabric` | Fabric Loader version. |
| `fabric_api_version` | `fabric` | Fabric API version. |

#### Optional Dependencies & Publishing Properties

Leave any of these unset or blank to disable the corresponding integration:

| Property | Used By | Description |
| :--- | :--- | :--- |
| `valhelsia_core_version` | `common`, `fabric`, `neoforge`, `datagen` | Automatically wires `valhelsia_core` (+ AT in `:common`), exposes stripped `valhelsia_core_version` to `fabric.mod.json`, and marks `valhelsia-core` as required on CurseForge/Modrinth. |
| `valhelsia_core_version_range` | `neoforge` | Range for `neoforge.mods.toml`. Defaults to `[<stripped_version>,)` when `valhelsia_core_version` is set. |
| `jei_version` | `common`, `fabric`, `neoforge` | Automatically adds JEI Maven repos, `compileOnly` common API, and `runtimeOnly` loader JAR. |
| `dataforge_version` | `datagen` | Automatically adds `net.valhelsia:dataforge` with `interfaceInjectionData` and `accessTransformers`. |
| `java_version` | All | Overrides Java/Kotlin toolchain version (defaults to `25`). |
| `github_repo` | `base` | Target `owner/repo` for GitHub Packages Maven publishing. Defaults to `ValhelsiaTeam/${rootProject.name}`. |
| `curseforge_project_id` | `fabric`, `neoforge` | Enables CurseForge publishing when set. |
| `modrinth_project_id` | `fabric`, `neoforge` | Enables Modrinth publishing when set. |
| `release_type` | `fabric`, `neoforge` | `STABLE` (default), `BETA`, or `ALPHA`. |
| `changelog` | `fabric`, `neoforge` | Release changelog text (defaults to `""`). |
| `dryRun` | `fabric`, `neoforge` | Set to `true` (or pass `-PdryRun=true`) to test mod publishing without uploading. |

---

## `valhelsia { ... }` DSL Reference

Every module applying `net.valhelsia.base`, `.common`, `.fabric`, `.neoforge`, or `.datagen` gets a `valhelsia` extension for customizing behavior beyond `gradle.properties`.

### Top-Level Options (`valhelsia { ... }`)

| Property | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `javaVersion` | `Property<Int>` | `java_version` property or `25` | Java toolchain, `--release`, and Kotlin JVM toolchain version. |
| `publishToMaven` | `Property<Boolean>` | `true` (`false` in `datagen`) | Whether to register the `mavenJava` publication and GitHub Packages repository. |
| `githubRepo` | `Property<String>` | `github_repo` property or `ValhelsiaTeam/${rootProject.name}` | Target `owner/repo` for GitHub Packages Maven publishing. |
| `extraResourceProperties` | `MapProperty<String, Any>` | `{}` | Extra key/value pairs merged into `fabric.mod.json` / `META-INF/neoforge.mods.toml` token expansion. |
| `modPublishing { ... }` | `ModPublishingExtension` | *(see below)* | Configuration block for CurseForge and Modrinth publishing (`fabric` and `neoforge`). |

### Mod Publishing Options (`valhelsia { modPublishing { ... } }`)

| Property / Method | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `enabled` | `Property<Boolean>` | `true` | Master toggle to disable CurseForge/Modrinth publishing for a subproject even if project IDs are set. |
| `curseforgeProjectId` | `Property<String>` | `curseforge_project_id` property | CurseForge project ID. Leave unset to skip CurseForge. |
| `modrinthProjectId` | `Property<String>` | `modrinth_project_id` property | Modrinth project ID. Leave unset to skip Modrinth. |
| `releaseType` | `Property<String>` | `release_type` property or `"STABLE"` | Release channel: `"STABLE"`, `"BETA"`, or `"ALPHA"`. |
| `changelog` | `Property<String>` | `changelog` property or `""` | Inline changelog text for the release. |
| `changelogFile` | `RegularFileProperty` | *(unset)* | File to read the changelog from (takes precedence over `changelog` when set). |
| `dryRun` | `Property<Boolean>` | `dryRun` property or `false` | Performs a dry run without uploading files. |
| `autoRequireValhelsiaCore` | `Property<Boolean>` | `true` | Automatically marks `valhelsia-core` as required when `valhelsia_core_version` is set (skipped when `mod_id == "valhelsia_core"`). |
| `autoRequireFabricApi` | `Property<Boolean>` | `true` | Automatically marks `fabric-api` as required on Fabric. |
| `additionalMinecraftVersions` | `ListProperty<String>` | `[]` | Extra Minecraft versions to tag in addition to `minecraft_version`. |
| `requires(cfSlug, mrSlug = cfSlug)` | Method | — | Adds a required dependency to both CurseForge and Modrinth. Pass 1 argument if both platforms use the same slug, or 2 if they differ. |
| `optional(cfSlug, mrSlug = cfSlug)` | Method | — | Adds an optional dependency to both CurseForge and Modrinth. |
| `incompatible(cfSlug, mrSlug = cfSlug)` | Method | — | Adds an incompatible mod to both CurseForge and Modrinth. |
| `curseforgeRequired` / `curseforgeOptional` / `curseforgeIncompatible` | `ListProperty<String>` | `[]` | CurseForge-only dependency slug lists. |
| `modrinthRequired` / `modrinthOptional` / `modrinthIncompatible` | `ListProperty<String>` | `[]` | Modrinth-only dependency slug lists. |

### Example Customization

```groovy
// fabric/build.gradle or neoforge/build.gradle
plugins {
    id("net.valhelsia.fabric")
}

valhelsia {
    // Pass extra tokens into fabric.mod.json / neoforge.mods.toml
    extraResourceProperties.put("custom_dep_version", "1.2.3")

    modPublishing {
        releaseType = "BETA"
        changelogFile = rootProject.file("CHANGELOG.md")
        additionalMinecraftVersions.addAll("26.4.2")

        // Same slug on CurseForge & Modrinth:
        optional("valhelsia-furniture")

        // Different slugs on CurseForge vs Modrinth:
        optional("jei", "jei")
        incompatible("some-cf-slug", "some-mr-slug")
    }
}
```

---

## Common Commands

```powershell
# Build all modules
.\gradlew.bat build

# Publish common, fabric, and neoforge artifacts to GitHub Packages
.\gradlew.bat publishAll

# Dry-run CurseForge + Modrinth publishing for fabric and neoforge
.\gradlew.bat publishModsAll -PdryRun=true

# Publish to CurseForge + Modrinth for real
.\gradlew.bat publishModsAll
```

---

## Developing `Valhelsia-Gradle` Locally

To test unreleased plugin changes against a mod without publishing first, pass `--include-build` from the mod directory:

```powershell
.\gradlew.bat build --include-build ../Valhelsia-Gradle
```

To release a new version of `Valhelsia-Gradle`:
1. Bump `plugin_version` in [`gradle.properties`](gradle.properties).
2. Run `.\gradlew.bat publish`.
3. Update `valhelsia_gradle_version` in consuming mod repositories.
