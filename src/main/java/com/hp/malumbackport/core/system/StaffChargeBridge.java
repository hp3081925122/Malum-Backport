package com.hp.malumbackport.core.system;

import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.core.handlers.ReserveStaffChargeHandler;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

/**
 * 桥接 1.20.1 Malum 的法杖充能系统与 1.8.2 新增的充能上限、蓄力耗时、恢复速率属性。
 */
public class StaffChargeBridge {

    /**
     * 获取实体的综合法杖备用充能上限：合并 1.20.1 原有 RESERVE_STAFF_CHARGES 与 1.8.2 新增 CHARGE_CAPACITY。
     */
    public static int getTotalChargeCapacity(LivingEntity entity) {
        double base = 0.0D;
        AttributeInstance malumAttr = entity.getAttribute(AttributeRegistry.RESERVE_STAFF_CHARGES.get());
        if (malumAttr != null) {
            base += malumAttr.getValue();
        }
        AttributeInstance backportAttr = entity.getAttribute(ModAttributes.CHARGE_CAPACITY.get());
        if (backportAttr != null) {
            base += backportAttr.getValue();
        }
        return Math.max(0, Mth.floor(base));
    }

    /**
     * 计算法杖充能每 tick 的恢复步进值（由 CHARGE_RECOVERY_RATE 控制，默认 1.0）。
     */
    public static float getChargeRecoveryStep(LivingEntity entity) {
        AttributeInstance attr = entity.getAttribute(ModAttributes.CHARGE_RECOVERY_RATE.get());
        double rate = attr != null ? attr.getValue() : 1.0D;
        return (float) Math.max(0.05D, rate);
    }

    /**
     * 计算应用 CHARGE_DURATION 属性修正后的法杖实际蓄力时长（最低 2 tick，避免除零）。
     */
    public static float getEffectiveChargeDuration(LivingEntity entity, float baseChargeDuration) {
        AttributeInstance attr = entity.getAttribute(ModAttributes.CHARGE_DURATION.get());
        double delta = attr != null ? attr.getValue() : 0.0D;
        return Math.max(2.0f, (float) (baseChargeDuration + delta));
    }

    /**
     * 消耗玩家的全部当前备用法杖充能（用于解缚混沌满蓄力齐射），返回消耗层数。
     */
    public static int consumeAllStaffCharges(Player player) {
        if (player == null) {
            return 0;
        }
        ReserveStaffChargeHandler handler = MalumPlayerDataCapability.getCapability(player).reserveStaffChargeHandler;
        int charges = handler.chargeCount;
        if (charges > 0) {
            handler.chargeCount = 0;
            MalumPlayerDataCapability.syncTrackingAndSelf(player);
        }
        return charges;
    }

    /**
     * 缩减玩家当前的法杖充能恢复冷却（用于解缚混沌火焰联动）。
     */
    public static void reduceChargeCooldown(Player player, float progressBonus) {
        if (player == null || player.level().isClientSide) {
            return;
        }
        int capacity = getTotalChargeCapacity(player);
        if (capacity <= 0) {
            return;
        }
        ReserveStaffChargeHandler handler = MalumPlayerDataCapability.getCapability(player).reserveStaffChargeHandler;
        if (handler.chargeCount >= capacity) {
            return;
        }
        handler.chargeProgress += progressBonus;
        boolean changed = false;
        while (handler.chargeProgress >= 600.0f && handler.chargeCount < capacity) {
            handler.chargeProgress -= 600.0f;
            handler.chargeCount++;
            changed = true;
        }
        if (handler.chargeCount >= capacity) {
            handler.chargeProgress = 0.0f;
        }
        if (changed) {
            MalumPlayerDataCapability.syncTrackingAndSelf(player);
        }
    }

    public static boolean hasOverkeenEye(LivingEntity entity) {
        return GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.OATH_OF_THE_OVERKEEN_EYE);
    }

    public static boolean hasOvereagerFist(LivingEntity entity) {
        return GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.OATH_OF_THE_OVEREAGER_FIST);
    }
}
