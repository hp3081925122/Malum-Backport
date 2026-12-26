package com.hp.malumbackport.core.geas.pacts.earthen;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/**
 * 知足契约（Pact of Contentedness）：饱食度 >= 14 时护甲与韧性提高 20%，饱食度 <= 6 时护甲与韧性降低 50%。
 */
public class ContentednessGeas extends GeasEffect {

    private int foodLevel = 20;

    public ContentednessGeas() {
        super(ModGeasEffectTypes.PACT_OF_CONTENTEDNESS);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("high_hunger_more_armor"));
        tooltipAcceptor.accept(negativeEffect("low_hunger_less_armor"));
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        double multiplier = foodLevel >= 10 ? 0.2D : -0.5D;
        if (foodLevel > 6 && foodLevel < 14) {
            multiplier = 0.0D;
        }
        addAttributeModifier(modifiers, Attributes.ARMOR, multiplier, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(modifiers, Attributes.ARMOR_TOUGHNESS, multiplier, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void update(LivingEntity entity) {
        if (entity instanceof Player player) {
            int oldFoodLevel = foodLevel;
            foodLevel = player.getFoodData().getFoodLevel();
            if (oldFoodLevel != foodLevel) {
                setDirty();
            }
        }
    }
}
