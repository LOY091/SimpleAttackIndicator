package loy091.attackindicator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import loy091.attackindicator.config.AttackIndicatorConfig;
import loy091.attackindicator.indicator.IndicatorClientState;
import loy091.attackindicator.indicator.IndicatorLogic;
import loy091.attackindicator.render.IndicatorHudRenderer;

public class SimpleAttackIndicatorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoConfig.register(AttackIndicatorConfig.class, GsonConfigSerializer::new);

        SimpleAttackIndicator.LOGGER.info("[AttackIndicator] Client initialized.");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                IndicatorClientState.set(IndicatorLogic.compute(client.player));
            }
        });

        IndicatorHudRenderer.register();
    }
}