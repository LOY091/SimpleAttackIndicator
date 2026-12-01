package loy091.attackindicator.mixin;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(Gui.class)
public class InGameHudMixin {

    @Redirect(
            method = "renderCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/option/GameOptions;getAttackIndicator()Lnet/minecraft/client/option/SimpleOption;"
            )
    )
    private OptionInstance<AttackIndicatorStatus> attackindicator$forceOff(Options options) {
        OptionInstance<AttackIndicatorStatus> option = options.attackIndicator();
        option.set(AttackIndicatorStatus.OFF);
        return option;
    }
}