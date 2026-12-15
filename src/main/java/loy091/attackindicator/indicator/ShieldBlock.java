package loy091.attackindicator.indicator;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.11 {
/*import net.minecraft.world.item.ItemStack;
*///?}
//? if >=1.21.5 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;
*///?}

record ShieldBlock(boolean stopsHit, ShieldWarningState warning) {
    private static final ShieldBlock NONE = new ShieldBlock(false, ShieldWarningState.HIDDEN);

    static ShieldBlock predict(LocalPlayer player, LivingEntity target, WeaponCategory category, float cooldown, boolean critical) {
        if (!target.isBlocking()) return NONE;

        ShieldWarningState warning = category == WeaponCategory.AXE ? ShieldWarningState.BLANK : ShieldWarningState.HIDDEN;
        DamageSource source = attackSource(player);
        //? if >=1.21.5 {
        /*BlocksAttacks blocking = target.getUseItem().get(DataComponents.BLOCKS_ATTACKS);
        if (blocking == null) return NONE;
        *///?}
        //? if >=1.21.5 {
        /*if (bypasses(blocking, source)) return new ShieldBlock(false, warning);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2f + cooldown * cooldown * 0.8f);
        damage += player.getWeaponItem().getItem().getAttackDamageBonus(target, damage, source);
        if (critical) damage *= 1.5f;
        float blocked = blockedDamage(blocking, source, damage, incomingAngle(target, source));
        boolean stopsHit = damage > 0.0f && blocked >= damage;
        boolean canDisable = damage > 0.0f && !source.is(DamageTypeTags.IS_PROJECTILE)
                && Math.round(player.getSecondsToDisableBlocking() * blocking.disableCooldownScale() * 20.0f) > 0;
        *///?} else {
        boolean stopsHit = target.isDamageSourceBlocked(source);
        boolean canDisable = stopsHit && player.canDisableShield();
        //?}
        //? if >=1.21.9 {
        /*// 1.21.5–1.21.8 ran the disable hook even when the shield absorbed zero damage.
        canDisable = canDisable && blocked > 0.0f;
        *///?}
        if (category == WeaponCategory.AXE && target instanceof Player && canDisable) {
            warning = ShieldWarningState.READY;
        }
        return new ShieldBlock(stopsHit, warning);
    }

    //? if >=26.4 {
    /*private static float blockedDamage(BlocksAttacks blocking, DamageSource source, float damage, double angle) {
        return blocking.resolveBlockedDamage(source, damage, angle).orElse(0.0f);
    }
    *///?} elif >=1.21.5 {
    /*private static float blockedDamage(BlocksAttacks blocking, DamageSource source, float damage, double angle) {
        return blocking.resolveBlockedDamage(source, damage, angle);
    }
    *///?}

    //? if >=1.21.5 {
    /*private static double incomingAngle(LivingEntity target, DamageSource source) {
        Vec3 origin = source.getSourcePosition();
        if (origin == null) return Math.PI;
        Vec3 towardAttacker = origin.subtract(target.position()).multiply(1.0, 0.0, 1.0).normalize();
        Vec3 facing = target.calculateViewVector(0.0f, target.getYHeadRot());
        return Math.acos(towardAttacker.dot(facing));
    }
    *///?}

    //? if >=1.21.11 {
    /*static boolean stopsSpearDamage(LocalPlayer player, ItemStack spear, LivingEntity target, float damage) {
        if (damage <= 0.0f) return true;
        if (!target.isBlocking()) return false;
        BlocksAttacks blocking = target.getUseItem().get(DataComponents.BLOCKS_ATTACKS);
        if (blocking == null) return false;
        DamageSource source = spearSource(player, spear);
        return !bypasses(blocking, source) && blockedDamage(blocking, source, damage, incomingAngle(target, source)) >= damage;
    }
    *///?}

    //? if >=26.1 {
    /*private static boolean bypasses(BlocksAttacks blocking, DamageSource source) {
        return blocking.bypassedBy().map(types -> types.contains(source.typeHolder())).orElse(false);
    }
    *///?} elif >=1.21.5 {
    /*private static boolean bypasses(BlocksAttacks blocking, DamageSource source) {
        return blocking.bypassedBy().map(source::is).orElse(false);
    }
    *///?}

    //? if >=26.2 {
    /*private static DamageSource spearSource(LocalPlayer player, ItemStack spear) {
        return spear.getDamageSource(player);
    }
    *///?} elif >=1.21.11 {
    /*private static DamageSource spearSource(LocalPlayer player, ItemStack spear) {
        return spear.getDamageSource(player, () -> player.damageSources().mobAttack(player));
    }
    *///?}

    private static DamageSource attackSource(LocalPlayer player) {
        //? if >=26.2 {
        /*return player.getWeaponItem().getDamageSource(player);
        *///?} elif >=1.21.11 {
        /*return player.getWeaponItem().getDamageSource(player, () -> player.damageSources().playerAttack(player));
        *///?} elif >=1.21.2 {
        /*DamageSource source = player.getWeaponItem().getItem().getDamageSource(player);
        return source != null ? source : player.damageSources().playerAttack(player);
        *///?} else {
        return player.damageSources().playerAttack(player);
        //?}
    }
}
