package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.content.item.CurioHowlingMaelstromRing;
import com.sammy.malum.common.entity.scythe.ScytheBoomerangEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 挂接回旋镰刀命中与飞行 tick，为呼啸漩涡之戒生成局部漩涡实体与持续漩涡伤害。
 */
@Mixin(ScytheBoomerangEntity.class)
public class ScytheBoomerangEntityMixin {

    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void malumBackport$onScytheHitEntity(EntityHitResult result, CallbackInfo ci) {
        ScytheBoomerangEntity self = (ScytheBoomerangEntity) (Object) this;
        if (!self.level().isClientSide) {
            CurioHowlingMaelstromRing.trySpawnMaelstrom(self, result.getEntity());
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void malumBackport$onScytheTick(CallbackInfo ci) {
        ScytheBoomerangEntity self = (ScytheBoomerangEntity) (Object) this;
        if (!self.level().isClientSide) {
            CurioHowlingMaelstromRing.tickBoomerangMaelstrom(self);
        }
    }
}
