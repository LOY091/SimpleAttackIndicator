package loy091.attackindicator.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

import loy091.attackindicator.indicator.IconMaterialMode;
import loy091.attackindicator.indicator.WeaponMaterial;

@Config(name = "attackindicator") // <-- Changed from "SimpleAttackIndicator"
public class AttackIndicatorConfig implements ConfigData {

    public enum GlintMode { AUTO, ALWAYS, NEVER }

    @ConfigEntry.Category("configurations")
    @ConfigEntry.Gui.Tooltip
    public GlintMode enchantmentGlint = GlintMode.AUTO;

    @ConfigEntry.Category("configurations")
    @ConfigEntry.Gui.Tooltip
    public IconMaterialMode swordIconMode = IconMaterialMode.AUTO;

    @ConfigEntry.Category("configurations")
    @ConfigEntry.Gui.Tooltip
    public WeaponMaterial manualSwordMaterial = WeaponMaterial.DIAMOND;

    @ConfigEntry.Category("configurations")
    @ConfigEntry.Gui.Tooltip
    public IconMaterialMode axeIconMode = IconMaterialMode.AUTO;

    @ConfigEntry.Category("configurations")
    @ConfigEntry.Gui.Tooltip
    public WeaponMaterial manualAxeMaterial = WeaponMaterial.DIAMOND;
}