package com.hp.malumbackport.core.geas.oaths.staff;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.function.Consumer;

/**
 * 锐目誓言（Oath of the Overkeen Eye）：赋予法杖魔弹追踪能力，代价是法杖充能恢复速率减半。
 */
public class OverkeenEyeGeas extends GeasEffect {

    public OverkeenEyeGeas() {
        super(ModGeasEffectTypes.OATH_OF_THE_OVERKEEN_EYE);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("staff_homing"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.CHARGE_RECOVERY_RATE.get(), -0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
