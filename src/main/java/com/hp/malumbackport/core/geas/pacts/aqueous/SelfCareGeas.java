package com.hp.malumbackport.core.geas.pacts.aqueous;

import com.hp.malumbackport.core.system.GeasEffect;
import com.hp.malumbackport.core.system.GeasEffectHandler;
import com.hp.malumbackport.registry.ModGeasEffectTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import team.lodestar.lodestone.helpers.EntityHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 自爱契约（Pact of Self-Care）：进食获得额外饱和度并缩短所有负面状态时长，代价是饥饿速度显著加快。
 */
public class SelfCareGeas extends GeasEffect {

    public SelfCareGeas() {
        super(ModGeasEffectTypes.PACT_OF_SELF_CARE);
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor) {
        tooltipAcceptor.accept(positiveEffect("more_saturation"));
        tooltipAcceptor.accept(positiveEffect("food_effect_cleanse"));
        tooltipAcceptor.accept(negativeEffect("faster_starving"));
        super.addTooltipComponents(entity, tooltipAcceptor);
    }

    public static void onEat(LivingEntity livingEntity, ItemStack food) {
        if (livingEntity.level().isClientSide) {
            return;
        }
        if (food.getFoodProperties(livingEntity) == null) {
            return;
        }
        if (livingEntity instanceof Player player) {
            if (GeasEffectHandler.hasGeasEffect(player, ModGeasEffectTypes.PACT_OF_SELF_CARE)) {
                FoodData foodData = player.getFoodData();
                float targetSaturation = Math.min(foodData.getFoodLevel(), foodData.getSaturationLevel() + 1.5f);
                foodData.setSaturation(targetSaturation);
                List<MobEffectInstance> activeEffects = new ArrayList<>(livingEntity.getActiveEffectsMap().values());
                for (MobEffectInstance instance : activeEffects) {
                    if (instance.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                        EntityHelper.shortenEffect(instance, livingEntity, 80);
                    }
                }
            }
        }
    }

    /**
     * 供 FoodData Mixin 调用：返回饥饿消耗加速倍数。
     */
    public static int accelerateHunger(Player player) {
        return accelerateHunger(player, player.getFoodData().getFoodLevel());
    }

    public static int accelerateHunger(LivingEntity entity, int foodLevel) {
        if (GeasEffectHandler.hasGeasEffect(entity, ModGeasEffectTypes.PACT_OF_SELF_CARE)) {
            if (foodLevel == 0) {
                return 3;
            }
            if (foodLevel < 3) {
                return 1;
            }
            return entity.getHealth() < entity.getMaxHealth() / 4.0f ? 2 : 1;
        }
        return 0;
    }
}
