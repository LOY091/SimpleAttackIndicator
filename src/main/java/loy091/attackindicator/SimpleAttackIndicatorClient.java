package loy091.attackindicator;

import net.fabricmc.api.ClientModInitializer;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import loy091.attackindicator.config.AttackIndicatorConfig;
import loy091.attackindicator.render.IndicatorHudRenderer;

public class SimpleAttackIndicatorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoConfig.register(AttackIndicatorConfig.class, GsonConfigSerializer::new);

        SimpleAttackIndicator.LOGGER.info("[AttackIndicator] Client initialized.");

        IndicatorHudRenderer.register();
    }
}
