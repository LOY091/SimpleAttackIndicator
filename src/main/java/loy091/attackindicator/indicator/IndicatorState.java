package loy091.attackindicator.indicator;

/**
 * The attack indicator sampled for one HUD frame.
 *
 * @param category      which weapon's rules apply (or NONE to hide the icon entirely)
 * @param barProgress   attack cooldown progress or the spear charge timer, from 0 to 1
 * @param iconStage     the weapon texture stage, from 0 to 3
 * @param specialReady  whether to highlight an available critical hit, smash, or spear strike
 * @param shieldWarning axe-only: whether/how to draw the shield-disable warning badge
 * @param materialFolder the material-tier texture folder, or empty for a fixed icon
 */
public record IndicatorState(
        WeaponCategory category,
        float barProgress,
        int iconStage,
        boolean specialReady,
        ShieldWarningState shieldWarning,
        String materialFolder
) {
    public static final IndicatorState HIDDEN =
            new IndicatorState(WeaponCategory.NONE, 0f, 0, false, ShieldWarningState.HIDDEN, "");

    public boolean isVisible() {
        return category != WeaponCategory.NONE;
    }
}
