package loy091.attackindicator.neo.mixin;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

// The crosshair moved from Gui to Hud in 26.2.
@Pseudo
@Mixin(targets = {"net.minecraft.client.gui.Gui", "net.minecraft.client.gui.Hud"}, remap = false)
public class InGameHudMixin {

    @Redirect(
            method = {"renderCrosshair", "extractCrosshair"},
            require = 0,
            slice = @Slice(from = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;attackIndicator()Lnet/minecraft/client/OptionInstance;"
            )),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;",
                    ordinal = 0
            )
    )
    private Object attackindicator$hideVanillaCrosshairIndicator(OptionInstance<?> option) {
        return AttackIndicatorStatus.OFF;
    }
}