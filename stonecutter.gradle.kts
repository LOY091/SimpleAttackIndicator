import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlin.math.cos
import kotlin.math.pow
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
val neoVersions = stonecutter.versions.filter { it.parsed >= "1.20.5" }.map { it.version }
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
    description = "Packages all supported Fabric and NeoForge builds in one JAR."
    dependsOn(neoVersions.map { ":$it:neoBundleClasses" }, ":generateGlint")
    neoVersions.forEach { mc ->
        from(zipTree(layout.buildDirectory.file("neoBundle/$modId-$modVersion+mc$mc-neo-classes.jar"))) {
            include("**/*.class")
        }
    }
    from("src/neoforge/resources") {
        expand("version" to modVersion, "minecraft" to neoVersions.joinToString("],["), "mixinConfig" to "attackindicator.neo.mixins.json")
    }
    from("src/main/resources") {
        include("assets/**")
    }
    from(layout.buildDirectory.dir("generated/glint"))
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


// Bake a moving violet highlight into strips clipped to each cooldown sprite.
tasks.register("generateGlint") {
    val sprites = file("src/main/resources/assets/attackindicator/textures/gui")
    val output = layout.buildDirectory.dir("generated/glint/assets/attackindicator/textures/glint")
    inputs.dir(sprites)
    outputs.dir(output)
    doLast {
        sprites.walkTopDown().filter { it.isFile && "_stage_" in it.name && it.extension == "png" }.forEach { file ->
            val icon = ImageIO.read(file)
            val strip = BufferedImage(16, 256, BufferedImage.TYPE_INT_ARGB)
            for (frame in 0 until 16) for (y in 0 until 16) for (x in 0 until 16) {
                val opacity = icon.getRGB(x, y) ushr 24
                if (opacity == 0) continue
                val phase = (x + y * 0.65 - frame) * Math.PI / 8
                val shine = (0.5 + 0.5 * cos(phase)).pow(5)
                val alpha = (opacity * (0.19 + 0.54 * shine)).toInt()
                val color = if (shine > 0.65) 0xE1ACFF else 0x9851FF
                strip.setRGB(x, frame * 16 + y, (alpha shl 24) or color)
            }
            val target = output.get().asFile.resolve(file.relativeTo(sprites))
            target.parentFile.mkdirs()
            ImageIO.write(strip, "png", target)
        }
    }
}

tasks.register("buildNeoForgeAll") {
    group = "build"
    dependsOn(neoVersions.map { ":$it:neoForgeJar" })
}
