package com.hp.malumbackport.core.geas.oaths.deliverance;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.MalignantCritEvent;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/**
 * 无辨巨口誓言（Oath of the Undiscerned Maw）：触发恶毒暴击时按暴击倍率汲取生命并消耗玩家目标饥饿度，但连续触发超过 3 次后会递减自身治疗接收倍率。
 */
public class UndiscernedMawGeas extends GeasEffect {

    private int timer;
    private int streak;

    public UndiscernedMawGeas() {
        super(ModGeasEffectTypes.OATH_OF_THE_UNDISCERNED_MAW);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("malignant_crit_leech"));
        tooltipAcceptor.accept(negativeEffect("malignant_crit_healing_overexertion"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void update(LivingEntity entity) {
        if (streak > 0) {
            timer++;
            if (timer > 1200) {
                streak = 0;
                timer = 0;
                setDirty();
            }
        }
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        if (streak > 3) {
            addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), -0.05D * (streak - 3), AttributeModifier.Operation.MULTIPLY_TOTAL);
        }
    }

    @Override
    public void finalizedMalignantCritEvent(MalignantCritEvent.Post event, LivingEntity attacker) {
        float amount = event.getNewDamage() / Math.max(event.getOriginalDamage(), 0.01f);
        if (event.getLivingEntity() instanceof Player player) {
            player.causeFoodExhaustion(0.5f * amount);
        }
        attacker.heal(amount);
        streak++;
        timer /= 2;
        if (streak > 3) {
            setDirty();
        }
    }
}
