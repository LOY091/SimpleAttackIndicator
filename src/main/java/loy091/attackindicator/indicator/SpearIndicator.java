package loy091.attackindicator.indicator;

//? if >=1.21.11 {
/*import java.util.Collection;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

final class SpearIndicator {
    static boolean isChargingSpear(ItemStack stack) {
        return stack.is(ItemTags.SPEARS) && stack.has(DataComponents.KINETIC_WEAPON);
    }

    static IndicatorState jab(Minecraft client, LocalPlayer player, ItemStack spear) {
        float progress = jabCooldown(player, spear);
        if (progress < 1.0f || client.missTime > 0 || player.isHandsBusy() || player.isUsingItem()
                || !spear.isItemEnabled(player.level().enabledFeatures()) || !spear.has(DataComponents.PIERCING_WEAPON)) {
            return state(spear, progress, progress, false, false);
        }

        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        for (EntityHitResult hit : findHits(player, spear)) {
            LivingEntity target = damageTarget(hit.getEntity());
            if (target != null && !ShieldBlock.stopsSpearDamage(player, spear, target, damage)) {
                return state(spear, progress, progress, true, false);
            }
        }
        return state(spear, progress, progress, false, false);
    }

    private static float jabCooldown(LocalPlayer player, ItemStack spear) {
        if (!player.cannotAttackWithItem(spear, 0)) return 1.0f;
        float minimumCharge = spear.getOrDefault(DataComponents.MINIMUM_ATTACK_CHARGE, 1.0f);
        return Math.min(Math.nextDown(1.0f), player.getAttackStrengthScale(0.0f) / minimumCharge);
    }

    static IndicatorState charge(LocalPlayer player, ItemStack spear) {
        KineticWeapon charge = spear.get(DataComponents.KINETIC_WEAPON);
        float cooldown = jabCooldown(player, spear);
        int elapsed = player.getTicksUsingItem();
        int delay = charge.delayTicks();
        if (elapsed < delay) {
            return state(spear, (float) elapsed / delay, cooldown, false, false);
        }

        KineticWeapon.Condition damageCondition = charge.damageConditions().orElse(null);
        int activeTicks = elapsed - delay;
        if (damageCondition == null || activeTicks > damageCondition.maxDurationTicks()) {
            return state(spear, 0.0f, cooldown, false, false);
        }

        // The last tick of the damage window is inclusive.
        float progress = 1.0f - activeTicks / (damageCondition.maxDurationTicks() + 1.0f);
        Vec3 look = player.getLookAngle();
        double speed = look.dot(KineticWeapon.getMotion(player));
        for (EntityHitResult hit : findHits(player, spear)) {
            LivingEntity target = damageTarget(hit.getEntity());
            if (target == null) {
                continue;
            }
            double relativeSpeed = Math.max(0.0, speed - look.dot(KineticWeapon.getMotion(target)));
            if (damageCondition.test(activeTicks, speed, relativeSpeed, 1.0)) {
                float damage = (float) player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
                        + Mth.floor(relativeSpeed * charge.damageMultiplier());
                if (!ShieldBlock.stopsSpearDamage(player, spear, target, damage)) {
                    return state(spear, progress, cooldown, true, true);
                }
            }
        }
        return state(spear, progress, cooldown, false, false);
    }

    private static Collection<EntityHitResult> findHits(LocalPlayer player, ItemStack spear) {
        return ProjectileUtil.getHitEntitiesAlong(player, IndicatorLogic.spearRange(player, spear),
                target -> PiercingWeapon.canHitEntity(player, target), ClipContext.Block.COLLIDER)
                .map(block -> List.of(), hits -> hits);
    }

    private static LivingEntity damageTarget(Entity entity) {
        if (entity instanceof EnderDragonPart part) {
            entity = part.parentMob;
        }
        if (entity instanceof LivingEntity target && !(target instanceof Player player && player.isCreative())) {
            return target;
        }
        return null;
    }

    private static IndicatorState state(ItemStack spear, float barProgress, float cooldown, boolean ready, boolean shake) {
        WeaponMaterial material = WeaponMaterial.fromItem(spear.getItem());
        String folder = (material == null ? WeaponMaterial.IRON : material).textureFolder();
        return new IndicatorState(WeaponCategory.SPEAR, barProgress, cooldown, ready, shake, ShieldWarningState.HIDDEN, folder);
    }
}
*///?}
