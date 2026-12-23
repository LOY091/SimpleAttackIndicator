package loy091.attackindicator.render;

//? if >=1.21 && <26.4 {
import net.minecraft.client.DeltaTracker;
//?}
import net.minecraft.client.gui.GuiGraphics;
//? if <1.21.4 {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//?} elif <1.21.6 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
*///?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
*///?}
import loy091.attackindicator.SimpleAttackIndicator;
import static loy091.attackindicator.render.IndicatorHudRenderer.renderFrame;

public class FabricHud {
    public static void register() {
        //? if <1.21.4 {
        HudRenderCallback.EVENT.register(FabricHud::render);
        //?} elif <1.21.6 {
        /*HudLayerRegistrationCallback.EVENT.register(drawer -> drawer.attachLayerAfter(
                IdentifiedLayer.CROSSHAIR,
                SimpleAttackIndicator.id("indicator"),
                FabricHud::render
        ));
        *///?} elif >=26.4 {
        /*HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                SimpleAttackIndicator.id("indicator"),
                IndicatorHudRenderer::renderFrame
        );
        *///?} else {
        /*HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                SimpleAttackIndicator.id("indicator"),
                FabricHud::render
        );
        *///?}
    }

    //? if <1.21 {
    /*private static void render(GuiGraphics context, float tickDelta) {
        renderFrame(context);
    }
    *///?} elif <26.4 {
    private static void render(GuiGraphics context, DeltaTracker tickCounter) {
        renderFrame(context);
    }
    //?}

}
