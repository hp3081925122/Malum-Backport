package com.hp.malumbackport.core.geas.pacts.aerial;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;

import java.util.function.Consumer;

/**
 * 疾风契约（Pact of the Windswept）：持续疾跑叠加最高 50 层移速加成（最高 +50%），代价是层数越高所受击退越强。
 */
public class WindsweptGeas extends GeasEffect {

    public static final int MAX_SPRINT_STACKS = 50;
    public int sprintStacks;

    public WindsweptGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_WINDSWEPT);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        if (sprintStacks > 0) {
            addAttributeModifier(modifiers, Attributes.MOVEMENT_SPEED, 0.01D * sprintStacks, AttributeModifier.Operation.MULTIPLY_TOTAL);
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        super.addTooltipComponents(entity, tooltipAcceptor);
        tooltipAcceptor.accept(positiveEffect("movement_acceleration"));
        tooltipAcceptor.accept(negativeEffect("knockback_also_accelerates"));
    }

    public static void scaleKnockback(LivingKnockBackEvent event, LivingEntity entity) {
        GeasEffectHandler.getGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_WINDSWEPT).ifPresent(geas -> {
            if (geas instanceof WindsweptGeas windsweptGeas && windsweptGeas.sprintStacks > 0) {
                float knockbackStrength = Math.max(0, windsweptGeas.sprintStacks - MAX_SPRINT_STACKS / 5) * 0.1f;
                event.setStrength(event.getStrength() * (1.0f + knockbackStrength));
            }
        });
    }

    @Override
    public void update(LivingEntity entity) {
        if (entity.level().getGameTime() % 10L == 0) {
            int previous = sprintStacks;
            if (entity.isSprinting()) {
                if (sprintStacks < MAX_SPRINT_STACKS) {
                    sprintStacks++;
                }
            } else {
                if (sprintStacks > 0) {
                    sprintStacks = Math.max(0, sprintStacks - MAX_SPRINT_STACKS / 10);
                }
            }
            if (previous != sprintStacks) {
                setDirty();
            }
        }
    }
}
