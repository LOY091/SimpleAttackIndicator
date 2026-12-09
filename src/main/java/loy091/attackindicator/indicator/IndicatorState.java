package loy091.attackindicator.indicator;

/**
 * The attack strength and crosshair target sampled for one HUD frame.
 *
 * @param category      which weapon's rules apply (or NONE to hide the icon entirely)
 * @param cooldown      the strength vanilla would use for an attack now, from 0 to 1
 * @param hasTarget     whether the current crosshair pick is a valid melee target
 * @param specialReady  true when a critical (sword/axe) or smash (mace) is currently possible
 * @param shieldWarning axe-only: whether/how to draw the shield-disable warning badge
 * @param material      which material-tier texture folder to use (null for MACE, which has
 *                      no material variants and always uses its single fixed icon)
 */
public record IndicatorState(
        WeaponCategory category,
        float cooldown,
        boolean hasTarget,
        boolean specialReady,
        ShieldWarningState shieldWarning,
        WeaponMaterial material
) {
    public static final IndicatorState HIDDEN =
            new IndicatorState(WeaponCategory.NONE, 0f, false, false, ShieldWarningState.HIDDEN, null);

    public boolean isVisible() {
        return category != WeaponCategory.NONE;
    }
}
