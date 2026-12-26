package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.sammy.malum.common.item.food.ConcentratedGluttonyItem;
import com.sammy.malum.registry.common.MobEffectRegistry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 挂接浓缩暴食效果构造，允许誓约修改暴食时长与等级（亵渎苦行者 / 亵渎暴食者）。
 */
@Mixin(value = ConcentratedGluttonyItem.class, remap = false)
public class ConcentratedGluttonyItemMixin {

    @Inject(method = "createGluttonyEffect(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/effect/MobEffectInstance;", at = @At("RETURN"), cancellable = true)
    private static void malumBackport$modifyGluttony(Entity source, float durationScalar, CallbackInfoReturnable<MobEffectInstance> cir) {
        if (!(source instanceof LivingEntity living)) {
            return;
        }
        MobEffectInstance original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        GeasEffect.GluttonyContext ctx = new GeasEffect.GluttonyContext(original.getDuration(), original.getAmplifier(), 10);
        GeasEffectHandler.dispatchModifyGluttony(living, ctx);
        if (ctx.duration != original.getDuration() || ctx.amplifier != original.getAmplifier()) {
            int finalAmp = Math.max(0, Math.min(ctx.amplifier, ctx.amplifierLimit));
            int finalDur = Math.max(20, ctx.duration);
            cir.setReturnValue(new MobEffectInstance(MobEffectRegistry.GLUTTONY.get(), finalDur, finalAmp));
        }
    }
}
