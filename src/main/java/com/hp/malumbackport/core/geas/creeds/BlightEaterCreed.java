package com.hp.malumbackport.core.geas.creeds;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 噬枯信条（Creed of the Blight Eater）：隐藏信条誓约，不计入常规上限且额外提供 +1 誓约槽位上限。
 */
public class BlightEaterCreed extends GeasEffect {

    public BlightEaterCreed() {
        super(ModGeasEffectTypes.CREED_OF_THE_BLIGHT_EATER);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.GEAS_LIMIT.get(), 1.0D, AttributeModifier.Operation.ADDITION);
    }
}
