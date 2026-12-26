package com.hp.malumbackport.core.system;

import com.sammy.malum.common.block.curiosities.spirit_crucible.CrucibleAccelerationData;
import com.sammy.malum.common.block.curiosities.spirit_crucible.SpiritCrucibleCoreBlockEntity;
import com.sammy.malum.common.item.augment.AbstractAugmentItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 1.20.1 精魂坩埚核心增幅桥接入口，供 Mixin 与二期 4 项核心增幅解耦协作。
 */
public class CrucibleBackportHooks {

    /** 供核心增幅处理器注册的运行时回调，默认空实现以便解耦初始化。 */
    public interface ICoreAugmentHandler {
        void onRecalculateAcceleration(CrucibleAccelerationData data, List<AbstractAugmentItem> augments);

        float getBonusTuningStrength(List<AbstractAugmentItem> augments, float baseInstability);

        void onCrucibleCraft(SpiritCrucibleCoreBlockEntity crucible, ItemStack impetusStack, boolean repairedThisCycle, int durabilityLost);

        void onSaveAcceleration(CrucibleAccelerationData data, CompoundTag tag);

        void onLoadAcceleration(CrucibleAccelerationData data, CompoundTag tag);

        void tickServerWorldEvents(ServerLevel level);
    }

    private static ICoreAugmentHandler handler;

    public static void setHandler(ICoreAugmentHandler coreAugmentHandler) {
        handler = coreAugmentHandler;
    }

    public static ICoreAugmentHandler getHandler() {
        return handler;
    }

    public static void onRecalculateAcceleration(CrucibleAccelerationData data, List<AbstractAugmentItem> augments) {
        if (handler != null) {
            handler.onRecalculateAcceleration(data, augments);
        }
    }

    public static float getBonusTuningStrength(List<AbstractAugmentItem> augments, float baseInstability) {
        return handler != null ? handler.getBonusTuningStrength(augments, baseInstability) : 0.0f;
    }

    public static void onCrucibleCraft(SpiritCrucibleCoreBlockEntity crucible, ItemStack impetusStack, boolean repairedThisCycle, int durabilityLost) {
        if (handler != null) {
            handler.onCrucibleCraft(crucible, impetusStack, repairedThisCycle, durabilityLost);
        }
    }

    public static void onSaveAcceleration(CrucibleAccelerationData data, CompoundTag tag) {
        if (handler != null) {
            handler.onSaveAcceleration(data, tag);
        }
    }

    public static void onLoadAcceleration(CrucibleAccelerationData data, CompoundTag tag) {
        if (handler != null) {
            handler.onLoadAcceleration(data, tag);
        }
    }
}
