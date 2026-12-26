package com.hp.malumbackport.core.geas.oaths.staff;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 重负心智誓言（Oath of the Overburdened Mind）：法杖充能上限翻倍，代价是法杖蓄力耗时延长 25%。
 */
public class OverburdenedMindGeas extends GeasEffect {

    public OverburdenedMindGeas() {
        super(ModGeasEffectTypes.OATH_OF_THE_OVERBURDENED_MIND);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, AttributeRegistry.RESERVE_STAFF_CHARGES.get(), 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, ModAttributes.CHARGE_CAPACITY.get(), 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, ModAttributes.CHARGE_DURATION.get(), 0.25D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
