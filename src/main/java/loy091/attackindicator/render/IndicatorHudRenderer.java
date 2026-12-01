package loy091.attackindicator.render;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import loy091.attackindicator.SimpleAttackIndicator;
import loy091.attackindicator.indicator.IndicatorClientState;
import loy091.attackindicator.indicator.IndicatorState;
import loy091.attackindicator.indicator.ShieldWarningState;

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
    private static final int BAR_SPECIAL_COLOR = 0xFFFFD700;

    // Shield-warning badge (axe only) — drawn to the right of the main icon
    private static final int BADGE_SIZE = 8;
    private static final int BADGE_X_GAP = 4; // horizontal gap from main icon's right edge
    private static final Identifier SHIELD_WARNING_BLANK_TEXTURE =
            SimpleAttackIndicator.id("textures/gui/shield_warning_blank.png");
    private static final Identifier SHIELD_WARNING_READY_TEXTURE =
            SimpleAttackIndicator.id("textures/gui/shield_warning_ready.png");

    public static void register() {
        HudRenderCallback.EVENT.register(IndicatorHudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        IndicatorState state = IndicatorClientState.get();
        if (!state.isVisible()) return;

        Identifier texture = pickTexture(state);
        if (texture == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        int iconX = centerX - ICON_SIZE / 2 + ICON_X_OFFSET;
        int iconY = centerY - ICON_Y_OFFSET;

        if (state.specialReady()) {
            long time = System.currentTimeMillis();
            iconX += (int) (Math.sin(time * 0.05) * 1.5);
            iconY += (int) (Math.cos(time * 0.07) * 1.5);
        }

        drawScaledIcon(context, texture, iconX, iconY, ICON_SIZE);

        drawCooldownBar(context, state, centerX, centerY);

        if (state.shieldWarning() != ShieldWarningState.HIDDEN) {
            drawShieldWarning(context, state, iconX, iconY);
        }
    }

    private static void drawShieldWarning(DrawContext context, IndicatorState state, int mainIconX, int mainIconY) {
        int badgeX = mainIconX + ICON_SIZE + BADGE_X_GAP;
        int badgeY = mainIconY;

        Identifier badgeTexture;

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

    private static void drawScaledIcon(DrawContext context, Identifier texture, int x, int y, int size) {
        float scale = (float) size / (float) TEXTURE_RESOLUTION;

        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0);
        context.getMatrices().scale(scale, scale, 1f);

        // Drawn at (0,0) in LOCAL space since translate() already moved us to (x,y);
        // width/height here match the FULL texture resolution, so nothing gets cropped.
        context.drawTexture(texture, 0, 0, 0, 0, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION, TEXTURE_RESOLUTION);

        context.getMatrices().pop();
    }

    private static void drawCooldownBar(DrawContext context, IndicatorState state, int centerX, int centerY) {
        int barX = centerX - BAR_WIDTH / 2;
        int barY = centerY + BAR_Y_GAP;

        context.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, BAR_BG_COLOR);

        int filledWidth = Math.round(BAR_WIDTH * Math.min(1.0f, Math.max(0.0f, state.fillProgress())));
        if (filledWidth <= 0) return;

        int color = state.specialReady() ? BAR_SPECIAL_COLOR : BAR_FILL_COLOR;
        context.fill(barX, barY, barX + filledWidth, barY + BAR_HEIGHT, color);
    }

    private static Identifier pickTexture(IndicatorState state) {
        String weaponName = switch (state.category()) {
            case SWORD -> "sword";
            case MACE -> "mace";
            case AXE -> "axe";
            case NONE -> null;
        };
        if (weaponName == null) return null;

        int stage = fillProgressToStage(state.fillProgress());

        // Mace has no material folder (material is null); sword/axe live under textures/gui/{material}/
        String materialFolder = state.material() != null ? state.material().textureFolder() + "/" : "";

        return SimpleAttackIndicator.id("textures/gui/" + materialFolder + weaponName + "_stage_" + stage + ".png");
    }

    private static int fillProgressToStage(float progress) {
        if (progress >= 1.0f) return 3;
        if (progress >= 0.66f) return 2;
        if (progress >= 0.33f) return 1;
        return 0;
    }
}