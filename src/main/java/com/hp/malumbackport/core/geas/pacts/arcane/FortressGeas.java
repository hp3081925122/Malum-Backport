package com.hp.malumbackport.core.geas.pacts.arcane;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 堡垒契约（Pact of the Fortress）：提高灵魂护盾容量与护盾强度，代价是灵魂护盾恢复速率减半。
 */
public class FortressGeas extends GeasEffect {

    public FortressGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_FORTRESS);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_CAP.get(), 6.0D, AttributeModifier.Operation.ADDITION);
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_INTEGRITY.get(), 0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_RECOVERY_RATE.get(), -0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
