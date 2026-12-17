plugins {
    id("java")
    id("net.neoforged.moddev.legacyforge") version "2.0.147"
    id("me.modmuss50.mod-publish-plugin") version "2.2.0"
}

// Enables [forge."1.20.1"] property lookup.
stonecutter {
    val (version, loader) = current.project.split('-', limit = 2)
    properties.tags(version, loader)
}

repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net/")
}

// The game's own Java, not the toolchain's.
val javaVersion = property("java_version").toString().toInt()

base.archivesName = "${property("mod_id")}-forge-mc${property("minecraft_version")}"
version = property("mod_version").toString()

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
    withSourcesJar()
}

legacyForge {
    version = "${property("minecraft_version")}-${property("forge_version")}"

    runs {
        create("client") {
            client()
            gameDirectory.set(file("run"))
        }
    }
    mods {
        create(property("mod_id").toString()) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

mixin {
    add(sourceSets.main.get(), "disableinsecurechattoast.refmap.json")
    config("disableinsecurechattoast.mixins.json")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
    dependsOn("stonecutterGenerate")
}

val modExpansions = mapOf(
    "version" to project.version.toString(),
    "supported_minecraft_version" to property("supported_minecraft_version").toString(),
    "forge_version" to property("forge_version").toString(),
    "mod_id" to property("mod_id").toString(),
    "mod_name" to property("mod_name").toString(),
    "java_version" to javaVersion.toString()
)

tasks.processResources {
    exclude("META-INF/neoforge.mods.toml", "fabric.mod.json")

    inputs.properties(modExpansions)
    filesMatching("META-INF/mods.toml") { expand(modExpansions) }
    filesMatching("disableinsecurechattoast.mixins.json") {
        filter {
            it.replace("\"minVersion\": \"0.8.5\",", "\"minVersion\": \"0.8.5\", \"refmap\": \"disableinsecurechattoast.refmap.json\",")
        }
    }
    dependsOn("stonecutterGenerate")
}

tasks.named("createMinecraftArtifacts") {
    dependsOn(tasks.named("stonecutterGenerate"))
}

tasks.jar {
    manifest.attributes["MixinConfigs"] = "disableinsecurechattoast.mixins.json"
    from(rootProject.file("LICENSE"))
}

val reobfJar = tasks.named<Jar>("reobfJar")

tasks.register<Copy>("collectJars") {
    group = "build"
    from(reobfJar.map { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
    dependsOn("build", rootProject.tasks.named("cleanCollectedJars"))
}

publishMods {
    val modrinthToken = System.getenv("MODRINTH_TOKEN") ?: ""
    val curseforgeToken = System.getenv("CURSEFORGE_TOKEN") ?: ""
    val githubToken = System.getenv("GITHUB_TOKEN") ?: ""

    file = reobfJar.get().archiveFile
    dryRun = modrinthToken.isEmpty() || curseforgeToken.isEmpty() || githubToken.isEmpty()
    displayName = "${property("display_name")} ${project.version}"
    version = project.version.toString()
    changelog = rootProject.file("RELEASE_NOTE.md").readText()
    type = STABLE
    modLoaders.add("forge")

    val targets = property("supported_versions").toString().split(",")
    modrinth {
        projectId = "i090SePT"
        accessToken = modrinthToken
        targets.forEach(minecraftVersions::add)
    }
    curseforge {
        projectId = "648547"
        accessToken = curseforgeToken
        targets.forEach(minecraftVersions::add)
        client.set(true)
    }
    github {
        accessToken = githubToken
        parent(rootProject.tasks.named("publishGithub"))
    }
}
