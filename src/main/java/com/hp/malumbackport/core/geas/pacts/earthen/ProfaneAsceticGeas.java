package com.hp.malumbackport.core.geas.pacts.earthen;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import com.sammy.malum.registry.common.item.ItemTagRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;

import java.util.function.Consumer;

/**
 * 亵渎苦修契约（Pact of the Profane Ascetic）：将暴食转化为信仰试炼并强化其时长与上限，进食腐败食物加速并回血，进食普通食物则会受因果反噬，且禁用自然回血。
 */
public class ProfaneAsceticGeas extends GeasEffect {

    public ProfaneAsceticGeas() {
        super(ModGeasEffectTypes.PACT_OF_THE_PROFANE_ASCETIC);
    }

    @Override
    public void modifyGluttonyProperties(LivingEntity eater, GluttonyContext context) {
        context.duration *= 2;
        context.amplifierLimit *= 2;
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("trial_of_faith"));
        tooltipAcceptor.accept(positiveEffect("trial_of_faith_healing"));
        tooltipAcceptor.accept(positiveEffect("rotten_healing"));
        tooltipAcceptor.accept(negativeEffect("no_passive_healing"));
        tooltipAcceptor.accept(negativeEffect("no_normal_foods"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    public static boolean isProfaneAscetic(LivingEntity entity) {
        return GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_THE_PROFANE_ASCETIC);
    }

    public static void modifyEating(LivingEntityUseItemEvent.Start event) {
        if (isProfaneAscetic(event.getEntity())) {
            if (event.getItem().getFoodProperties(event.getEntity()) != null) {
                float multiplier = event.getItem().is(ItemTagRegistry.GROSS_FOODS) ? 0.66f : 2.0f;
                event.setDuration(Math.max(1, (int) (event.getDuration() * multiplier)));
            }
        }
    }

    public static void onEat(LivingEntity livingEntity, ItemStack food) {
        if (livingEntity.level().isClientSide) {
            return;
        }
        if (food.getFoodProperties(livingEntity) == null) {
            return;
        }
        if (isProfaneAscetic(livingEntity)) {
            if (food.is(ItemTagRegistry.GROSS_FOODS)) {
                livingEntity.heal(livingEntity.getMaxHealth() / 5.0f);
            } else {
                livingEntity.hurt(ModDamageTypes.create(livingEntity.level(), ModDamageTypes.KARMIC), livingEntity.getMaxHealth() / 2.0f);
            }
        }
    }
}
