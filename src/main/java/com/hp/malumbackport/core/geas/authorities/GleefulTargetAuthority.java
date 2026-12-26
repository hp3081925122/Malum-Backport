package com.hp.malumbackport.core.geas.authorities;

import com.google.common.collect.Multimap;
import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.registry.ModAttributes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import team.lodestar.lodestone.helpers.EntityHelper;

import java.util.function.Consumer;

/**
 * 欢欣靶标权柄（Authority of the Gleeful Target）：受击获得或延长欢欣靶标状态，期间冻结其他全部非瞬时药水倒计时，代价是治疗接收降低 75%。
 */
public class GleefulTargetAuthority extends GeasEffect {

    public GleefulTargetAuthority() {
        super(ModGeasEffectTypes.AUTHORITY_OF_THE_GLEEFUL_TARGET);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("gleeful_target"));
        tooltipAcceptor.accept(positiveEffect("gleeful_target_arcane_resonance"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, Multimap<Attribute, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, ModAttributes.HEALING_MULTIPLIER.get(), -0.75D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void incomingDamageEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.getSource().is(ModTags.DamageTypes.GLEEFUL_TARGET_BLACKLIST)) {
            return;
        }
        MobEffect gleefulEffect = ModMobEffects.GLEEFUL_TARGET.get();
        MobEffectInstance gleefulTarget = target.getEffect(gleefulEffect);
        int addedAmount = (int) (100.0D * target.getAttributeValue(AttributeRegistry.ARCANE_RESONANCE.get()));
        if (addedAmount <= 0) {
            return;
        }
        if (gleefulTarget == null) {
            target.addEffect(new MobEffectInstance(gleefulEffect, addedAmount * 4, 0, true, true, true));
        } else {
            EntityHelper.extendEffect(gleefulTarget, target, addedAmount, 36000);
        }
    }

    /**
     * 供药水倒计时暂停 Mixin 调用，判断指定药水实例是否应冻结计时。
     */
    public static boolean pausePotionEffects(LivingEntity entity, MobEffectInstance instance) {
        if (instance.getEffect() == ModMobEffects.GLEEFUL_TARGET.get()) {
            return false;
        }
        MobEffectInstance gleefulTarget = entity.getEffect(ModMobEffects.GLEEFUL_TARGET.get());
        if (gleefulTarget != null) {
            return !instance.getEffect().isInstantenous();
        }
        return false;
    }
}
