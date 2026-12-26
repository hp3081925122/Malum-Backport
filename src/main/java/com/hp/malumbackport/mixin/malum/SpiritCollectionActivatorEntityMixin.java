package com.hp.malumbackport.mixin.malum;

import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.sammy.malum.common.entity.activator.SpiritCollectionActivatorEntity;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 挂接精魂收集激活体到达实体时的精魂收集事件。
 */
@Mixin(value = SpiritCollectionActivatorEntity.class, remap = false)
public class SpiritCollectionActivatorEntityMixin {

    @Inject(method = "collect", at = @At("TAIL"))
    private void malumBackport$onActivatorCollect(CallbackInfo ci) {
        SpiritCollectionActivatorEntity self = (SpiritCollectionActivatorEntity) (Object) this;
        if (self.owner != null && !self.level().isClientSide) {
            AttributeInstance instance = self.owner.getAttribute(AttributeRegistry.ARCANE_RESONANCE.get());
            double resonance = instance != null ? instance.getValue() : 1.0D;
            GeasEffectHandler.dispatchSpiritCollection(self.owner, resonance, 1);
        }
    }
}
