package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.core.handlers.TouchOfDarknessHandler;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 哭泣之井排斥玩家时自动授予隐藏信条——噬枯者信条（Creed of the Blight Eater）。
 */
@Mixin(value = TouchOfDarknessHandler.class, remap = false)
public class TouchOfDarknessHandlerMixin {

    @Inject(method = "reject", at = @At("TAIL"))
    private void malumBackport$grantBlightEaterCreed(LivingEntity livingEntity, CallbackInfo ci) {
        if (livingEntity != null && !livingEntity.level().isClientSide) {
            GeasEffectHandler.addGeasEffect(livingEntity, ModGeasEffectTypes.CREED_OF_THE_BLIGHT_EATER);
        }
    }
}
