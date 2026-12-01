package loy091.attackindicator.indicator;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.MaceItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import me.shedaniel.autoconfig.AutoConfig;

import loy091.attackindicator.config.AttackIndicatorConfig;

public class IndicatorLogic {

    // Tracks which weapon category was held last tick, so RANDOM mode knows when
    // the player has just switched INTO a category (vs. still holding the same one).
    private static WeaponCategory lastCategory = WeaponCategory.NONE;
    private static final Map<WeaponCategory, WeaponMaterial> randomMaterialCache = new EnumMap<>(WeaponCategory.class);
    private static final Random RANDOM = new Random();

    public static IndicatorState compute(ClientPlayerEntity player) {
        ItemStack heldStack = player.getMainHandStack();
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

        float cooldown = player.getAttackCooldownProgress(0.5f);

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
        if (stack.getItem() instanceof SwordItem) return WeaponCategory.SWORD;
        if (stack.getItem() instanceof MaceItem) return WeaponCategory.MACE;
        if (stack.getItem() instanceof AxeItem) return WeaponCategory.AXE;
        return WeaponCategory.NONE;
    }

    private static boolean isCriticalHitPossible(ClientPlayerEntity player) {
        return player.fallDistance > 0.0f
                && !player.isOnGround()
                && !player.isClimbing()
                && !player.isTouchingWater()
                && !player.isSprinting()
                && !player.hasStatusEffect(StatusEffects.BLINDNESS)
                && player.getVehicle() == null;
    }

    private static boolean isMaceSmashPossible(ClientPlayerEntity player) {
        return player.fallDistance > 1.5f
                && !player.isOnGround()
                && !player.isClimbing()
                && !player.isFallFlying()
                && player.getVehicle() == null;
    }

    private static LivingEntity getValidTargetInRange(ClientPlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        HitResult target = client.crosshairTarget;

        if (!(target instanceof EntityHitResult entityHit)) return null;
        if (!(entityHit.getEntity() instanceof LivingEntity living) || !living.isAlive()) return null;

        double reach = player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
        double distance = player.getEyePos().distanceTo(living.getPos());

        return distance <= reach ? living : null;
    }
}