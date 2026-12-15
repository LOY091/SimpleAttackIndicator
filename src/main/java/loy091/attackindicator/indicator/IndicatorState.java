package loy091.attackindicator.indicator;

/**
 * The attack indicator sampled for one HUD frame.
 *
 * @param category      which weapon's rules apply (or NONE to hide the icon entirely)
 * @param barProgress   attack cooldown progress or the spear charge timer, from 0 to 1
 * @param cooldownProgress attack cooldown progress for the icon, from 0 to 1
 * @param hitReady      whether a ready attack has a hittable target
 * @param shakeIcon     whether to show a ready mace smash or a special hit on a target
 * @param shieldWarning axe-only: whether/how to draw the shield-disable warning badge
 * @param materialFolder the material-tier texture folder, or empty for a fixed icon
 */
public record IndicatorState(
        WeaponCategory category,
        float barProgress,
        float cooldownProgress,
        boolean hitReady,
        boolean shakeIcon,
        ShieldWarningState shieldWarning,
        String materialFolder
) {
    public static final IndicatorState HIDDEN =
            new IndicatorState(WeaponCategory.NONE, 0f, 0f, false, false, ShieldWarningState.HIDDEN, "");

    public int iconStage() {
        return (int) (3 * cooldownProgress);
    }

    public boolean isVisible() {
        return category != WeaponCategory.NONE;
    }
}
