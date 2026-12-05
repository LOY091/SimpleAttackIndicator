package loy091.attackindicator.indicator;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import net.minecraft.world.phys.HitResult;
import loy091.attackindicator.config.AttackIndicatorConfig;

public class IndicatorLogic {

    // Tracks which weapon category was held last tick, so RANDOM mode knows when
    // the player has just switched INTO a category (vs. still holding the same one).
    private static WeaponCategory lastCategory = WeaponCategory.NONE;
    private static final Map<WeaponCategory, WeaponMaterial> randomMaterialCache = new EnumMap<>(WeaponCategory.class);
    private static final Random RANDOM = new Random();

    public static IndicatorState compute(LocalPlayer player) {
        ItemStack heldStack = player.getMainHandItem();
        WeaponCategory category = classifyHeldItem(heldStack);

        boolean justSwitchedIntoCategory = category != lastCategory;
        lastCategory = category;

        if (category == WeaponCategory.NONE) {
            return IndicatorState.HIDDEN;
        }

        WeaponMaterial material = resolveMaterial(category, heldStack, justSwitchedIntoCategory);

        LivingEntity target = getValidTargetInRange(player);
        if (target == null) {
            return new IndicatorState(category, 0f, false, ShieldWarningState.HIDDEN, material);
        }

        float cooldown = player.getAttackStrengthScale(0.5f);

        boolean specialReady = switch (category) {
            case SWORD, AXE -> cooldown >= 0.9f && isCriticalHitPossible(player);
            case MACE -> isMaceSmashPossible(player); // cooldown-independent — matches vanilla mace behavior
            case NONE -> false;
        };

        float displayedFill = specialReady ? 1.0f : cooldown;

        ShieldWarningState shieldWarning = category == WeaponCategory.AXE
                ? computeShieldWarning(target, cooldown)
                : ShieldWarningState.HIDDEN;

        return new IndicatorState(category, displayedFill, specialReady, shieldWarning, material);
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

    private static ShieldWarningState computeShieldWarning(LivingEntity target, float cooldown) {
        if (!target.isBlocking()) {
            return ShieldWarningState.HIDDEN;
        }
        return cooldown >= 1.0f ? ShieldWarningState.READY : ShieldWarningState.BLANK;
    }

    private static WeaponCategory classifyHeldItem(ItemStack stack) {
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
                && !player.hasEffect(MobEffects.BLINDNESS)
                && player.getVehicle() == null;
    }

    private static boolean isMaceSmashPossible(LocalPlayer player) {
        return player.fallDistance > 1.5f
                && !player.onGround()
                && !player.onClimbable()
                && !player.isFallFlying()
                && player.getVehicle() == null;
    }

    private static LivingEntity getValidTargetInRange(LocalPlayer player) {
        Minecraft client = Minecraft.getInstance();
        HitResult target = client.hitResult;

        if (!(target instanceof EntityHitResult entityHit)) return null;
        if (!(entityHit.getEntity() instanceof LivingEntity living) || !living.isAlive()) return null;

        double reach = getEntityInteractionReach(player);
        double distance = player.getEyePosition().distanceTo(living.position());

        return distance <= reach ? living : null;
    }

    private static double getEntityInteractionReach(LocalPlayer player) {
        //? if >=1.20.5 {
        return player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        //?} else {
        /*return 3.0;
        *///?}
    }
}