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
 * 急切之拳誓言（Oath of the Overeager Fist）：法杖蓄力耗时减半，但蓄力完毕会立即自动释放而无法保持蓄力。
 */
public class OvereagerFistGeas extends GeasEffect {

    public OvereagerFistGeas() {
        super(ModGeasEffectTypes.OATH_OF_THE_OVEREAGER_FIST);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        super.addTooltipComponents(entity, tooltipAcceptor);
        tooltipAcceptor.accept(negativeEffect("staff_autofire"));
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.CHARGE_DURATION.get(), -0.5D, AttributeModifier.Operation.MULTIPLY_BASE);
    }
}
