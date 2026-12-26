package com.hp.malumbackport.core.geas.pacts.sacred;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/**
 * 抗争契约（Pact of Defiance）：提高治疗收益与低血量自然回血速率，代价是最大生命值降低 20%。
 */
public class DefianceGeas extends GeasEffect {

    public DefianceGeas() {
        super(ModGeasEffectTypes.PACT_OF_DEFIANCE);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("faster_natural_healing"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), 0.4D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, Attributes.MAX_HEALTH, -0.2D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    /**
     * 供 FoodData Mixin 调用：返回自然回血计时器的额外加速步进。
     */
    public static int accelerateNaturalHealing(Player player) {
        return accelerateNaturalHealing((LivingEntity) player);
    }

    public static int accelerateNaturalHealing(LivingEntity entity) {
        if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_DEFIANCE)) {
            return entity.getHealth() < entity.getMaxHealth() / 4.0f ? 2 : 1;
        }
        return 0;
    }
}
