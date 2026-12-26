package com.hp.malumbackport.mixin;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 欢欣靶标权柄（Gleeful Target Authority）生效期间暂停实体身上其他药水效果的持续计时与周期生效。
 */
@Mixin(MobEffectInstance.class)
public class MobEffectInstanceMixin {

    @Shadow
    @Final
    private MobEffect effect;

    @Shadow
    private int duration;

    @Unique
    private boolean malumBackport$pausedByGleefulTarget;

    @Inject(method = "tick", at = @At("HEAD"))
    private void malumBackport$checkGleefulPause(LivingEntity entity, Runnable onExpiration, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null) {
            this.malumBackport$pausedByGleefulTarget = GeasEffectHandler.shouldPausePotionEffect(entity, this.effect);
        } else {
            this.malumBackport$pausedByGleefulTarget = false;
        }
    }

    @Inject(method = "tickDownDuration", at = @At("HEAD"), cancellable = true)
    private void malumBackport$pauseDurationTick(CallbackInfoReturnable<Integer> cir) {
        if (this.malumBackport$pausedByGleefulTarget) {
            cir.setReturnValue(this.duration);
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/effect/MobEffect;isDurationEffectTick(II)Z"
            )
    )
    private boolean malumBackport$pauseEffectTick(MobEffect instance, int duration, int amplifier) {
        if (this.malumBackport$pausedByGleefulTarget) {
            return false;
        }
        return instance.isDurationEffectTick(duration, amplifier);
    }
}
