package com.hp.malumbackport.content.effect;

import com.hp.malumbackport.registry.ModMobEffects;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import team.lodestar.lodestone.helpers.ColorHelper;

/**
 * 浮升（Lifted）状态效果：限制下落速度并在落地时大幅减免摔落距离并消耗自身。
 */
public class LiftedEffect extends MobEffect {

    public LiftedEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(SpiritTypeRegistry.AERIAL_SPIRIT.getPrimaryColor()));
    }

    /**
     * 限制实体下落 Y 轴速度。
     */
    public static double modifyVelocity(LivingEntity entity, double original) {
        MobEffectInstance effectInstance = entity.getEffect(ModMobEffects.LIFTED.get());
        if (effectInstance != null) {
            int amplifier = effectInstance.getAmplifier();
            float limit = 0.2f / (amplifier + 1);
            return Math.max(original, -limit);
        }
        return original;
    }

    /**
     * 实体落地时按等级缩减摔落距离并移除浮升状态。
     */
    public static void onEntityFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance effectInstance = entity.getEffect(ModMobEffects.LIFTED.get());
        if (effectInstance != null) {
            event.setDistance(event.getDistance() / (10.0f + effectInstance.getAmplifier() * 2.0f));
            entity.removeEffect(ModMobEffects.LIFTED.get());
        }
    }
}
