package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.sammy.malum.core.handlers.SpiritHarvestHandler;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 挂接 1.20.1 精魂收集与精魂掉落数量结算，派发誓约回调。
 */
@Mixin(value = SpiritHarvestHandler.class, remap = false)
public class SpiritHarvestHandlerMixin {

    @Inject(method = "pickupSpirit", at = @At("HEAD"))
    private static void malumBackport$onPickupSpirit(LivingEntity collector, ItemStack stack, CallbackInfo ci) {
        if (collector != null && !collector.level().isClientSide && !stack.isEmpty()) {
            AttributeInstance instance = collector.getAttribute(AttributeRegistry.ARCANE_RESONANCE.get());
            double resonance = instance != null ? instance.getValue() : 1.0D;
            GeasEffectHandler.dispatchSpiritCollection(collector, resonance, stack.getCount());
        }
    }

    @Inject(method = "applySpiritLootBonuses", at = @At("RETURN"))
    private static void malumBackport$modifySpiritSpoils(List<ItemStack> spirits, LivingEntity attacker, ItemStack weapon, CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> result = cir.getReturnValue();
        if (result == null || result.isEmpty() || attacker == null) {
            return;
        }
        int extra = GeasEffectHandler.dispatchModifySpiritSpoils(attacker, null, 0);
        if (extra > 0) {
            for (int i = 0; i < extra; i++) {
                int idx = attacker.getRandom().nextInt(result.size());
                result.get(idx).grow(1);
            }
        }
    }
}
