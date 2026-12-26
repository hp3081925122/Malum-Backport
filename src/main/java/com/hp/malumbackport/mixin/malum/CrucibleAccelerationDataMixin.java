package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.CrucibleBackportHooks;
import com.sammy.malum.common.block.curiosities.spirit_crucible.CrucibleAccelerationData;
import com.sammy.malum.common.block.curiosities.spirit_crucible.ICatalyzerAccelerationTarget;
import com.sammy.malum.common.block.curiosities.spirit_crucible.ICrucibleAccelerator;
import com.sammy.malum.common.item.augment.AbstractAugmentItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 扩展 1.20.1 精魂坩埚加速与调谐数据结构，接入二期 4 项核心增幅的重算与 NBT 持久化。
 */
@Mixin(value = CrucibleAccelerationData.class, remap = false)
public class CrucibleAccelerationDataMixin {

    @Inject(
            method = "<init>(Lcom/sammy/malum/common/block/curiosities/spirit_crucible/ICatalyzerAccelerationTarget;Ljava/util/Map;Ljava/util/Collection;)V",
            at = @At("TAIL")
    )
    private void malumBackport$onInitAcceleration(ICatalyzerAccelerationTarget target,
                                                  Map<ICrucibleAccelerator.CrucibleAcceleratorType, Integer> typeCount,
                                                  Collection<ICrucibleAccelerator> accelerators,
                                                  CallbackInfo ci) {
        CrucibleAccelerationData self = (CrucibleAccelerationData) (Object) this;
        List<AbstractAugmentItem> augments = Stream.concat(
                accelerators.stream().map(ICrucibleAccelerator::getAugmentType),
                target.getAugmentTypes().stream()
        ).filter(Optional::isPresent).map(Optional::get).toList();
        CrucibleBackportHooks.onRecalculateAcceleration(self, augments);
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void malumBackport$onSave(CompoundTag compound, CallbackInfo ci) {
        CrucibleAccelerationData self = (CrucibleAccelerationData) (Object) this;
        CrucibleBackportHooks.onSaveAcceleration(self, compound);
    }

    @Inject(method = "load", at = @At("RETURN"))
    private static void malumBackport$onLoad(Level level, ICatalyzerAccelerationTarget target,
                                             CompoundTag compound, CallbackInfoReturnable<CrucibleAccelerationData> cir) {
        CrucibleAccelerationData loaded = cir.getReturnValue();
        if (loaded != null && loaded != CrucibleAccelerationData.DEFAULT) {
            CrucibleBackportHooks.onLoadAcceleration(loaded, compound);
        }
    }
}
