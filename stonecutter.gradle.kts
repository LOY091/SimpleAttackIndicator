import groovy.json.JsonOutput

stonecutter active "1.21.1"

stonecutter parameters {
    replacements {
        // ResourceLocation was renamed to Identifier in 1.21.11.
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
        // 26.1 split the immediate GUI renderer into an extractor.
        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
            replace("renderCrosshair", "extractCrosshair")
        }
        string(current.parsed >= "26.2") {
            // The HUD moved from Gui to its own Hud class in 26.2.
            replace("import net.minecraft.client.gui.Gui;", "import net.minecraft.client.gui.Hud;")
            replace("@Mixin(Gui.class)", "@Mixin(Hud.class)")
        }
    }
}

tasks.register("buildAll") {
    group = "build"
    description = "Builds every supported Minecraft version."
    dependsOn(stonecutter.tasks.named("build").map { it.values })
}

tasks.register("buildAndCollectAll") {
    group = "build"
    description = "Builds every supported Minecraft version and collects the release jars."
    dependsOn(stonecutter.tasks.named("buildAndCollect").map { it.values })
}

val modId = stonecutter.properties["mod.id"]
val modVersion = stonecutter.properties["mod.version"]
val minecraftVersions = stonecutter.versions.map { it.version }
val variantJars = minecraftVersions.map { "$modId-$modVersion+mc$it.jar" }
val variantFiles = variantJars.map { layout.buildDirectory.file("libs/$modVersion/$it") }
val bundleProperties = mapOf(
    "modId" to modId,
    "version" to modVersion,
    "name" to stonecutter.properties["mod.name"],
    "author" to stonecutter.properties["mod.author"],
    "license" to stonecutter.properties["mod.license"],
    "loader" to stonecutter.properties["mod.loader_compat"],
    "minecraft" to JsonOutput.toJson(minecraftVersions),
    "jars" to JsonOutput.toJson(variantJars.map { mapOf("file" to "META-INF/jars/$it") }),
)

tasks.register<Jar>("buildUniversalJar") {
    group = "build"
    description = "Packages all supported Minecraft builds in one installable Fabric JAR."
    dependsOn("buildAndCollectAll")
    archiveBaseName = modId
    archiveVersion = modVersion
    archiveClassifier = "universal"
    destinationDirectory = layout.buildDirectory.dir("libs")

    inputs.properties(bundleProperties)
    from("src/bundle/resources") { expand(bundleProperties) }
    from("LICENSE")

    variantFiles.forEach { inputs.file(it).withPathSensitivity(PathSensitivity.NAME_ONLY) }
    from(variantFiles) { into("META-INF/jars") }
}
