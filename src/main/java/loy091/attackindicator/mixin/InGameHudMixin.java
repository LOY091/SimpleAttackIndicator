package loy091.attackindicator.mixin;

import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Redirect(
            method = "renderCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/option/GameOptions;getAttackIndicator()Lnet/minecraft/client/option/SimpleOption;"
            )
    )
    private SimpleOption<AttackIndicator> attackindicator$forceOff(GameOptions options) {
        SimpleOption<AttackIndicator> option = options.getAttackIndicator();
        option.setValue(AttackIndicator.OFF);
        return option;
    }
}