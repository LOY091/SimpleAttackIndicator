package loy091.attackindicator.render;

//? if >=1.21 && <26.4 {
import net.minecraft.client.DeltaTracker;
//?}
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
//? if <1.21.4 {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//?} elif <1.21.6 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
*///?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} elif >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

import loy091.attackindicator.SimpleAttackIndicator;
import loy091.attackindicator.indicator.IndicatorLogic;
import loy091.attackindicator.indicator.IndicatorState;
import loy091.attackindicator.indicator.ShieldWarningState;
import loy091.attackindicator.indicator.WeaponCategory;

public class IndicatorHudRenderer {

    private static final int ICON_SIZE = 8;           // desired ON-SCREEN size
    private static final int TEXTURE_RESOLUTION = 16; // actual PNG width/height

    private static final int ICON_Y_OFFSET = 10;
    private static final int ICON_X_OFFSET = 0;

    private static final int BAR_WIDTH = 14;
    private static final int BAR_HEIGHT = 2;
    private static final int BAR_Y_GAP = 6;
    private static final int BAR_BG_COLOR = 0x80000000;
    private static final int BAR_FILL_COLOR = 0xFFFFFFFF;

    // Shield-warning badge (axe only) — drawn to the right of the main icon
    private static final int BADGE_SIZE = 8;
    private static final int BADGE_X_GAP = 4;
    private static final ResourceLocation SHIELD_WARNING_BLANK_TEXTURE =
            SimpleAttackIndicator.id("textures/gui/shield_warning_blank.png");
    private static final ResourceLocation SHIELD_WARNING_READY_TEXTURE =
            SimpleAttackIndicator.id("textures/gui/shield_warning_ready.png");

    public static void register() {
        //? if <1.21.4 {
        HudRenderCallback.EVENT.register(IndicatorHudRenderer::render);
        //?} elif <1.21.6 {
        /*HudLayerRegistrationCallback.EVENT.register(drawer -> drawer.attachLayerAfter(
                IdentifiedLayer.CROSSHAIR,
                SimpleAttackIndicator.id("indicator"),
                IndicatorHudRenderer::render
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
                IndicatorHudRenderer::render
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

    private static void renderFrame(GuiGraphics context) {
        Minecraft client = Minecraft.getInstance();
        //? if <1.21.4 {
        if (client.options.hideGui) return;
        //?}
        IndicatorState state = IndicatorLogic.compute(client);
        if (!state.isVisible()) return;

        String weaponName = switch (state.category()) {
            case SWORD -> "sword";
            case MACE -> "mace";
            case AXE -> "axe";
            case SPEAR -> "spear";
            case NONE -> throw new IllegalStateException("Hidden indicator");
        };

        int screenWidth = context.guiWidth();
        int screenHeight = context.guiHeight();
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        int iconX = centerX - ICON_SIZE / 2 + ICON_X_OFFSET;
        int iconY = centerY - ICON_Y_OFFSET;

        if (state.shakeIcon()) {
            long time = System.currentTimeMillis();
            iconX += (int) (Math.sin(time * 0.05) * 1.5);
            iconY += (int) (Math.cos(time * 0.07) * 1.5);
        }

        String materialPath = state.materialFolder().isEmpty() ? "" : state.materialFolder() + "/";
        int stage = state.iconStage();
        ResourceLocation texture = SimpleAttackIndicator.id(
                "textures/gui/" + materialPath + weaponName + "_stage_" + stage + ".png");
        drawScaledIcon(context, texture, iconX, iconY, ICON_SIZE);
        if (state.hitReady()) {
            String borderFolder = "";
            if (state.category() == WeaponCategory.AXE && stage > 0) {
                // The filled diamond and copper axes share a different silhouette.
                borderFolder = materialPath.equals("diamond/") || materialPath.equals("copper/") ? "diamond/" : "iron/";
            }
            ResourceLocation border = SimpleAttackIndicator.id(
                    "textures/gui/" + borderFolder + weaponName + "_ready_border.png");
            drawScaledIcon(context, border, iconX, iconY, ICON_SIZE);
        }

        drawCooldownBar(context, state, centerX, centerY);

        if (state.shieldWarning() != ShieldWarningState.HIDDEN) {
            drawShieldWarning(context, state, iconX, iconY);
        }
    }

    private static void drawShieldWarning(GuiGraphics context, IndicatorState state, int mainIconX, int mainIconY) {
        int badgeX = mainIconX + ICON_SIZE + BADGE_X_GAP;
        int badgeY = mainIconY;

        ResourceLocation badgeTexture;

        if (state.shieldWarning() == ShieldWarningState.READY) {
            badgeTexture = SHIELD_WARNING_READY_TEXTURE;
            // Bigger, faster jitter than the main icon's shake
            long time = System.currentTimeMillis();
            badgeX += (int) (Math.sin(time * 0.09) * 2.5);
            badgeY += (int) (Math.cos(time * 0.12) * 2.5);
        } else {
            badgeTexture = SHIELD_WARNING_BLANK_TEXTURE;
            // BLANK: drawn static, no shake
        }

        drawScaledIcon(context, badgeTexture, badgeX, badgeY, BADGE_SIZE);
    }

    private static void drawScaledIcon(GuiGraphics context, ResourceLocation texture, int x, int y, int size) {
        //? if <1.21.2 {
        context.blit(texture, x, y, size, size, 0, 0,
                TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION);
        //?} elif <1.21.6 {
        /*context.blit(RenderType::guiTextured, texture, x, y, 0, 0, size, size,
                TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION);
        *///?} elif >=26.4 {
        /*context.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, size, size,
                TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION);
        *///?} else {
        /*context.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, size, size,
                TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION);
        *///?}
    }

    private static void drawCooldownBar(GuiGraphics context, IndicatorState state, int centerX, int centerY) {
        int barX = centerX - BAR_WIDTH / 2;
        int barY = centerY + BAR_Y_GAP;

        context.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, BAR_BG_COLOR);

        if (state.barProgress() <= 0) return;
        // Keep the last pixel visible through the final active tick of a spear charge.
        int filledWidth = Math.max(1, (int) (BAR_WIDTH * state.barProgress()));

        context.fill(barX, barY, barX + filledWidth, barY + BAR_HEIGHT, BAR_FILL_COLOR);
    }
}
