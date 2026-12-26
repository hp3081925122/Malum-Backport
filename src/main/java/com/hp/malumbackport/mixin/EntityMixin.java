package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.geas.pacts.infernal.CombustionGeas;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 实体灭火时触发自燃契约反噬惩罚。
 */
@Mixin(Entity.class)
public class EntityMixin {

    @Inject(method = "clearFire", at = @At("HEAD"))
    private void malumBackport$onClearFire(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof LivingEntity living && self.getRemainingFireTicks() > 0 && !self.level().isClientSide) {
            CombustionGeas.onExtinguish(living);
        }
    }
}
