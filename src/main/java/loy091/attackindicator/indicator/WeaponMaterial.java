package loy091.attackindicator.indicator;

import java.util.Locale;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public enum WeaponMaterial {
    WOOD, STONE, IRON, GOLD, DIAMOND, NETHERITE, COPPER;

    /**
     * Derives material tier from a vanilla weapon's registry id (e.g. "minecraft:golden_sword" -> GOLD).
     * Uses id-prefix matching rather than reading internal tool-material APIs, since those
     * have shifted across MC versions and this way stays stable regardless.
     * Returns null if the item doesn't follow vanilla naming (e.g. some modded weapons) —
     * callers should have a fallback for that case.
     */
    public static WeaponMaterial fromItem(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        String path = id.getPath();

        if (path.startsWith("wooden_")) return WOOD;
        if (path.startsWith("stone_")) return STONE;
        if (path.startsWith("copper_")) return COPPER;
        if (path.startsWith("iron_")) return IRON;
        if (path.startsWith("golden_")) return GOLD;
        if (path.startsWith("diamond_")) return DIAMOND;
        if (path.startsWith("netherite_")) return NETHERITE;

        return null;
    }

    /** Lowercase enum name doubles as the texture subfolder, e.g. textures/gui/diamond/ */
    public String textureFolder() {
        return name().toLowerCase(Locale.ROOT);
    }
}
