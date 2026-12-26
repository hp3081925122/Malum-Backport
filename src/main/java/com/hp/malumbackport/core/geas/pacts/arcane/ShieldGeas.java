package com.hp.malumbackport.core.geas.pacts.arcane;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 护盾契约（Pact of the Shield）：大幅增加灵魂护盾容量并翻倍恢复速率，代价是灵魂护盾强度减半。
 */
public class ShieldGeas extends GeasEffect {

    public ShieldGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_SHIELD);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_CAP.get(), 12.0D, AttributeModifier.Operation.ADDITION);
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_RECOVERY_RATE.get(), 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, AttributeRegistry.SOUL_WARD_INTEGRITY.get(), -0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
