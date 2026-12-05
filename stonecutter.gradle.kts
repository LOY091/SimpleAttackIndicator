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