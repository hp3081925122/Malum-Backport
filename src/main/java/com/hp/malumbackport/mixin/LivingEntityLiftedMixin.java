package com.hp.malumbackport.mixin;

import com.hp.malumbackport.content.effect.LiftedEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * 在 LivingEntity.travel 中接入升浮效果（LiftedEffect）的下落速度上限控制。
 */
@Mixin(LivingEntity.class)
public class LivingEntityLiftedMixin {

    @ModifyArg(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V"
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/LivingEntity;handleRelativeFrictionAndCalculateMovement(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"
                    )
            ),
            index = 1
    )
    private double malumBackport$applyLiftedFallClamp(double y) {
        LivingEntity self = (LivingEntity) (Object) this;
        return LiftedEffect.modifyVelocity(self, y);
    }
}
