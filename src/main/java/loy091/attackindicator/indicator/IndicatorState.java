package loy091.attackindicator.indicator;

/**
 * A single snapshot of what the HUD icon should currently display, recalculated
 * fresh every client tick. Deliberately holds no logic — IndicatorLogic computes
 * this, the HUD renderer only reads it to decide what to draw.
 *
 * @param category      which weapon's rules apply (or NONE to hide the icon entirely)
 * @param fillProgress  0.0 (blank outline) to 1.0 (full solid shape) — drives the fill animation
 * @param specialReady  true when a critical (sword/axe) or smash (mace) is currently possible
 * @param shieldWarning axe-only: whether/how to draw the shield-disable warning badge
 * @param material      which material-tier texture folder to use (null for MACE, which has
 *                      no material variants and always uses its single fixed icon)
 */
public record IndicatorState(
        WeaponCategory category,
        float fillProgress,
        boolean specialReady,
        ShieldWarningState shieldWarning,
        WeaponMaterial material
) {
    public static final IndicatorState HIDDEN =
            new IndicatorState(WeaponCategory.NONE, 0f, false, ShieldWarningState.HIDDEN, null);

    public boolean isVisible() {
        return category != WeaponCategory.NONE;
    }
}