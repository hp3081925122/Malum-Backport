package com.hp.malumbackport.core.geas.pacts.sacred;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.function.Consumer;

/**
 * 寄生契约（Pact of the Parasite）：收集精魂时获得伤害吸收护盾，代价是治疗接收降低 40%。
 */
public class ParasiteGeas extends GeasEffect {

    public ParasiteGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_PARASITE);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("spirits_absorption"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), -0.4D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void spiritCollectionEvent(LivingEntity collector, double arcaneResonance, int spiritCount) {
        int amplifier = Math.max(0, Mth.floor(arcaneResonance - 1.0D));
        collector.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, amplifier));
    }
}
