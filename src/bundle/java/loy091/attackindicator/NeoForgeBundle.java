package loy091.attackindicator;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod(value = "attackindicator", dist = Dist.CLIENT)
public final class NeoForgeBundle {
    public NeoForgeBundle(ModContainer container) {
        String version = ModList.get().getModContainerById("minecraft").orElseThrow()
                .getModInfo().getVersion().toString();
        String entryPoint = "loy091.attackindicator.mc" + version.replace('.', '_') + ".NeoForgeClient";
        try {
            Class.forName(entryPoint).getConstructor(ModContainer.class).newInstance(container);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot initialize SimpleAttackIndicator for Minecraft " + version, error);
        }
    }
}
