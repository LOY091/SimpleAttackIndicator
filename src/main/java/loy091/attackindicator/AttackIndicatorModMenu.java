package loy091.attackindicator;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
//? if >=1.21.11 {
/*import me.shedaniel.autoconfig.AutoConfigClient;
*///?} else {
import me.shedaniel.autoconfig.AutoConfig;
//?}

import loy091.attackindicator.config.AttackIndicatorConfig;

public class AttackIndicatorModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        //? if >=1.21.11 {
        /*return parent -> AutoConfigClient.getConfigScreen(AttackIndicatorConfig.class, parent).get();
        *///?} else {
        return parent -> AutoConfig.getConfigScreen(AttackIndicatorConfig.class, parent).get();
        //?}
    }
}