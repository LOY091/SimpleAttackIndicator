package loy091.attackindicator.indicator;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//? if >=1.21.11 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.AttackRange;
*///?}
//? if <1.21.9 {
import net.minecraft.world.effect.MobEffects;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if <26.3 {
import net.minecraft.world.item.AxeItem;
//?}
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.MaceItem;
//?}
//? if <1.21.5 {
import net.minecraft.world.item.SwordItem;
//?} else {
/*import net.minecraft.tags.ItemTags;
*///?}
import net.minecraft.world.phys.EntityHitResult;
import loy091.attackindicator.config.AttackIndicatorConfig;

public class IndicatorLogic {

    // Keep a RANDOM icon stable while the player holds the same category.
    private static WeaponCategory lastCategory = WeaponCategory.NONE;
    private static final Map<WeaponCategory, WeaponMaterial> randomMaterialCache = new EnumMap<>(WeaponCategory.class);
    private static final Random RANDOM = new Random();

    public static boolean showGlint(LocalPlayer player) {
        AttackIndicatorConfig config = AutoConfig.getConfigHolder(AttackIndicatorConfig.class).getConfig();
        if (config.enchantmentGlint == AttackIndicatorConfig.GlintMode.ALWAYS) return true;
        if (config.enchantmentGlint == AttackIndicatorConfig.GlintMode.NEVER) return false;
        //? if >=1.21.11 {
        /*if (player.isUsingItem() && SpearIndicator.isChargingSpear(player.getUseItem())) {
            return player.getUseItem().isEnchanted();
        }
        *///?}
        return player.getMainHandItem().isEnchanted();
    }

    public static IndicatorState compute(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || !player.isAlive() || player.isSpectator() || client.getCameraEntity() != player) {
            lastCategory = WeaponCategory.NONE;
            return IndicatorState.HIDDEN;
        }

        ItemStack heldStack = player.getMainHandItem();
        WeaponCategory category = classifyHeldItem(heldStack);
        //? if >=1.21.11 {
        /*if (player.isUsingItem() && SpearIndicator.isChargingSpear(player.getUseItem())) {
            lastCategory = WeaponCategory.SPEAR;
            return SpearIndicator.charge(player, player.getUseItem());
        }
        *///?}

        boolean justSwitchedIntoCategory = category != lastCategory;
        lastCategory = category;

        if (category == WeaponCategory.NONE) {
            return IndicatorState.HIDDEN;
        }

        //? if >=1.21.11 {
        /*if (category == WeaponCategory.SPEAR) {
            return SpearIndicator.jab(client, player, heldStack);
        }
        *///?}
        WeaponMaterial material = resolveMaterial(category, heldStack, justSwitchedIntoCategory);
        String materialFolder = material == null ? "" : material.textureFolder();

        // Player.attack samples the strength at half a tick, regardless of render time.
        float cooldown = player.getAttackStrengthScale(0.5f);
        boolean maceSmashReady = false;
        //? if >=1.21 {
        maceSmashReady = category == WeaponCategory.MACE && !player.onGround() && MaceItem.canSmashAttack(player);
        //?}
        LivingEntity target = getAttackTarget(client, player, heldStack);
        if (target == null) {
            return new IndicatorState(category, cooldown, cooldown, false, maceSmashReady,
                    ShieldWarningState.HIDDEN, materialFolder);
        }

        boolean critical = cooldown > 0.9f && isCriticalHitPossible(player);
        boolean specialReady = switch (category) {
            case SWORD, AXE -> critical;
            case MACE -> maceSmashReady;
            default -> false;
        };
        ShieldBlock shield = ShieldBlock.predict(player, target, category, cooldown, critical);
        boolean hitReady = !shield.stopsHit() && (cooldown >= 1.0f || specialReady);
        boolean shakeIcon = maceSmashReady || (hitReady && specialReady);
        return new IndicatorState(category, cooldown, cooldown, hitReady, shakeIcon,
                shield.warning(), materialFolder);
    }

    /**
     * Mace intentionally returns null — it has no material tiers in vanilla, so it
     * always renders its one fixed icon regardless of config mode.
     */
    private static WeaponMaterial resolveMaterial(WeaponCategory category, ItemStack stack, boolean justSwitched) {
        if (category == WeaponCategory.MACE) {
            return null;
        }

        AttackIndicatorConfig config = AutoConfig.getConfigHolder(AttackIndicatorConfig.class).getConfig();
        IconMaterialMode mode = category == WeaponCategory.SWORD ? config.swordIconMode : config.axeIconMode;

        return switch (mode) {
            case AUTO -> {
                WeaponMaterial detected = WeaponMaterial.fromItem(stack.getItem());
                // Fallback for modded weapons that don't follow vanilla naming (wooden_/iron_/etc.)
                yield detected != null ? detected : WeaponMaterial.IRON;
            }
            case MANUAL -> category == WeaponCategory.SWORD ? config.manualSwordMaterial : config.manualAxeMaterial;
            case RANDOM -> {
                if (justSwitched || !randomMaterialCache.containsKey(category)) {
                    WeaponMaterial[] values = WeaponMaterial.values();
                    WeaponMaterial rolled = values[RANDOM.nextInt(values.length)];
                    randomMaterialCache.put(category, rolled);
                    yield rolled;
                }
                yield randomMaterialCache.get(category);
            }
        };
    }

    private static WeaponCategory classifyHeldItem(ItemStack stack) {
        //? if >=1.21.11 {
        /*if (stack.is(ItemTags.SPEARS)) return WeaponCategory.SPEAR;
        *///?}
        //? if <1.21.5 {
        if (stack.getItem() instanceof SwordItem) return WeaponCategory.SWORD;
        //?} else {
        /*if (stack.is(ItemTags.SWORDS)) return WeaponCategory.SWORD;
        *///?}
        //? if >=1.21 {
        if (stack.getItem() instanceof MaceItem) return WeaponCategory.MACE;
        //?}
        //? if <26.3 {
        if (stack.getItem() instanceof AxeItem) return WeaponCategory.AXE;
        //?} else {
        /*if (stack.is(ItemTags.AXES)) return WeaponCategory.AXE;
        *///?}
        return WeaponCategory.NONE;
    }

    private static boolean isCriticalHitPossible(LocalPlayer player) {
        return player.fallDistance > 0.0f
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.isSprinting()
                //? if >=1.21.9 {
                /*&& !player.isMobilityRestricted()
                *///?} else {
                && !player.hasEffect(MobEffects.BLINDNESS)
                //?}
                && !player.isPassenger();
    }

    //? if >=26.1 {
    /*static AttackRange spearRange(LocalPlayer player, ItemStack stack) {
        return player.getAttackRangeWith(stack);
    }
    *///?} elif >=1.21.11 {
    /*static AttackRange spearRange(LocalPlayer player, ItemStack stack) {
        return player.entityAttackRange();
    }
    *///?}

    private static LivingEntity getAttackTarget(Minecraft client, LocalPlayer player, ItemStack stack) {
        // The game's pick already clips against blocks and uses the reachable part of the hitbox.
        if (!(client.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target)) {
            return null;
        }
        if (client.missTime > 0 || player.isHandsBusy() || player.isUsingItem()
                || !stack.isItemEnabled(player.level().enabledFeatures())) {
            return null;
        }
        if (!target.isAlive() || !target.isAttackable() || target.isSpectator()
                || (target.isInvulnerable() && !player.isCreative())) {
            return null;
        }
        if (target instanceof Player other && (other.isCreative() || !player.canHarmPlayer(other))) {
            return null;
        }

        //? if >=1.21.11 {
        /*AttackRange range = stack.get(DataComponents.ATTACK_RANGE);
        if (player.cannotAttackWithItem(stack, 0) || (range != null && !range.isInRange(player, hit.getLocation()))) {
            return null;
        }
        *///?}
        return target;
    }
}
